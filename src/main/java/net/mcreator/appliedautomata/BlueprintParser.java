package net.mcreator.appliedautomata;

import net.mcreator.appliedautomata.config.StationConfig;
import net.mcreator.appliedautomata.security.DroneSecurity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;

import com.mojang.serialization.Dynamic;
import net.minecraft.SharedConstants;
import net.minecraft.nbt.NbtOps;
import net.minecraft.util.datafix.DataFixers;
import net.minecraft.util.datafix.fixes.References;

import java.io.ByteArrayInputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.io.IOException;
import java.nio.file.Path;
import org.jetbrains.annotations.Nullable;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Reads .litematic files. Untrusted input: every size is bounded before anything is allocated, and big files are
 * parsed on a background thread so neither the server tick nor the client's render thread ever stalls on one.
 */
public class BlueprintParser {

    /**
     * A parsed schematic as a dense grid: {@code cells[i]} is an index into {@code palette}, or {@link #AIR}.
     * Cell order is y-major: {@code i = (y * sizeZ + z) * sizeX + x}, so walking the cells in order goes bottom-up,
     * layer by layer. The largest allowed schematic (8M cells) takes 16 MB, whatever is in it.
     *
     * @param paletteCounts how many cells use each palette entry (for the materials list without a full scan)
     * @param blockCount    non-air cells
     */
    public record Blueprint(BlockState[] palette, short[] cells, BlockPos dimensions, int[] paletteCounts, int blockCount) {
        public static final short AIR = -1;

        public int volume() { return this.cells.length; }
        public int sizeX() { return this.dimensions.getX(); }
        public int sizeY() { return this.dimensions.getY(); }
        public int sizeZ() { return this.dimensions.getZ(); }

        /** The block in this cell, or null for air. */
        @Nullable
        public BlockState stateAt(int cell) {
            short index = this.cells[cell];
            return index < 0 ? null : this.palette[index];
        }

        public int xOf(int cell) { return cell % sizeX(); }
        public int zOf(int cell) { return (cell / sizeX()) % sizeZ(); }
        public int yOf(int cell) { return cell / (sizeX() * sizeZ()); }

        /** The cell at local (x, y, z), or -1 if that's outside the schematic. */
        public int cellOf(int x, int y, int z) {
            if (x < 0 || y < 0 || z < 0 || x >= sizeX() || y >= sizeY() || z >= sizeZ()) return -1;
            return (y * sizeZ() + z) * sizeX() + x;
        }
    }

    /** One background thread for all parsing (client and server share it in singleplayer); work queues up, never piles up threads. */
    private static final ExecutorService PARSER_THREAD = Executors.newSingleThreadExecutor(runnable -> {
        Thread thread = new Thread(runnable, "Applied Automata schematic parser");
        thread.setDaemon(true);
        return thread;
    });

    /** Parses on the background thread. The future fails with the IOException's message if the file is rejected. */
    public static CompletableFuture<Blueprint> parseAsync(byte[] data) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                return parseLitematic(data);
            } catch (IOException e) {
                throw new CompletionException(e);
            }
        }, PARSER_THREAD);
    }

    /** The human-readable reason a parse future failed. */
    public static String failureMessage(Throwable error) {
        Throwable cause = error;
        while ((cause instanceof CompletionException || cause instanceof java.util.concurrent.ExecutionException) && cause.getCause() != null) {
            cause = cause.getCause();
        }
        String message = cause.getMessage();
        return message == null || message.isEmpty() ? cause.getClass().getSimpleName() : message;
    }

    public static Blueprint parseLitematic(Path filePath) throws IOException {
        CompoundTag root = readCompressedLimited(java.nio.file.Files.newInputStream(filePath));
        return parseFromRoot(root);
    }

    /**
     * Parses untrusted bytes. Every failure (oversized, corrupt, malicious) surfaces as an IOException
     * so callers never see a runtime exception.
     */
    public static Blueprint parseLitematic(byte[] data) throws IOException {
        if (data.length > DroneSecurity.MAX_BLUEPRINT_BYTES) throw new IOException("Schematic file too large");
        try (ByteArrayInputStream bais = new ByteArrayInputStream(data)) {
            // The accounter caps decompressed NBT memory, so a tiny "zip bomb" file can't exhaust the heap.
            CompoundTag root = readCompressedLimited(bais);
            return parseFromRoot(root);
        } catch (IOException e) {
            throw e;
        } catch (RuntimeException e) {
            throw new IOException("Invalid schematic: " + e.getMessage(), e);
        }
    }

    /** Gzipped NBT with a memory cap (1.20.1 has no NbtIo.readCompressed overload that takes an accounter). */
    private static CompoundTag readCompressedLimited(java.io.InputStream in) throws IOException {
        try (java.io.DataInputStream data = new java.io.DataInputStream(new java.io.BufferedInputStream(new java.util.zip.GZIPInputStream(in)))) {
            return NbtIo.read(data, new NbtAccounter(DroneSecurity.MAX_BLUEPRINT_NBT_BYTES));
        }
    }

    /** Most regions a schematic may have (Litematica selections with many boxes). */
    private static final int MAX_REGIONS = 256;
    /** Most palette entries across all regions together (each region has its own palette). */
    private static final int MAX_TOTAL_PALETTE_ENTRIES = 65_536;

    /** One Litematica region: where its min corner sits in schematic space, and its size (always positive here). */
    private record Region(String name, CompoundTag tag, long minX, long minY, long minZ, int sizeX, int sizeY, int sizeZ) {
        long volume() { return (long) this.sizeX * this.sizeY * this.sizeZ; }
    }

    /**
     * Litematica schematics are made of one or more regions (one per selection box), each with its own position,
     * size (negative sizes extend backwards from the position) and palette. All of them are merged into one grid
     * covering their combined bounding box. Where regions overlap, a later region's blocks win over earlier ones,
     * but its air never erases them.
     */
    private static Blueprint parseFromRoot(CompoundTag root) throws IOException {
        CompoundTag regionsTag = root.getCompound("Regions");
        if (regionsTag.getAllKeys().size() > MAX_REGIONS) throw new IOException("Schematic has too many regions (max " + MAX_REGIONS + ")");
        int maxDim = StationConfig.maxSchematicSize(); // config value, never above DroneSecurity.MAX_BLUEPRINT_DIMENSION

        List<Region> regions = new ArrayList<>();
        long minX = Long.MAX_VALUE, minY = Long.MAX_VALUE, minZ = Long.MAX_VALUE;
        long maxX = Long.MIN_VALUE, maxY = Long.MIN_VALUE, maxZ = Long.MIN_VALUE;
        for (String name : regionsTag.getAllKeys()) {
            if (!regionsTag.contains(name, Tag.TAG_COMPOUND)) continue;
            CompoundTag region = regionsTag.getCompound(name);
            CompoundTag posTag = region.getCompound("Position");
            CompoundTag sizeTag = region.getCompound("Size");
            // As longs: Math.abs(Integer.MIN_VALUE) is negative, and positions + sizes may overflow an int.
            long px = posTag.getInt("x"), py = posTag.getInt("y"), pz = posTag.getInt("z");
            long sx = sizeTag.getInt("x"), sy = sizeTag.getInt("y"), sz = sizeTag.getInt("z");
            if (sx == 0 || sy == 0 || sz == 0) continue; // empty region
            long ax = Math.abs(sx), ay = Math.abs(sy), az = Math.abs(sz);
            if (ax > maxDim || ay > maxDim || az > maxDim) {
                throw new IOException("Schematic too large: " + ax + "x" + ay + "x" + az + " (max " + maxDim + " per side)");
            }
            Region r = new Region(name, region, sx < 0 ? px + sx + 1 : px, sy < 0 ? py + sy + 1 : py, sz < 0 ? pz + sz + 1 : pz,
                (int) ax, (int) ay, (int) az);
            regions.add(r);
            minX = Math.min(minX, r.minX()); maxX = Math.max(maxX, r.minX() + r.sizeX() - 1);
            minY = Math.min(minY, r.minY()); maxY = Math.max(maxY, r.minY() + r.sizeY() - 1);
            minZ = Math.min(minZ, r.minZ()); maxZ = Math.max(maxZ, r.minZ() + r.sizeZ() - 1);
        }
        if (regions.isEmpty()) throw new IOException("The schematic is empty");

        long ex = maxX - minX + 1, ey = maxY - minY + 1, ez = maxZ - minZ + 1;
        if (ex > maxDim || ey > maxDim || ez > maxDim) {
            throw new IOException("Schematic too large: " + ex + "x" + ey + "x" + ez + " (max " + maxDim + " per side)");
        }
        long maxVolume = StationConfig.maxSchematicVolume();
        if (ex * ey * ez > maxVolume) {
            throw new IOException("Schematic volume too large: " + (ex * ey * ez) + " blocks (max " + maxVolume + ")");
        }
        int sizeX = (int) ex, sizeY = (int) ey, sizeZ = (int) ez;
        BlockPos dimensions = new BlockPos(sizeX, sizeY, sizeZ);

        // Schematics saved by an older Minecraft get their block names and states upgraded, like old worlds do.
        int dataVersion = root.contains("MinecraftDataVersion") ? root.getInt("MinecraftDataVersion") : -1;
        int currentVersion = SharedConstants.getCurrentVersion().getDataVersion().getVersion();
        int upgradeFrom = dataVersion > 0 && dataVersion < currentVersion ? dataVersion : -1;

        List<BlockState> palette = new ArrayList<>();
        Map<BlockState, Short> paletteIndex = new HashMap<>();
        Map<CompoundTag, BlockState> stateCache = new HashMap<>(); // the same entry often repeats across regions
        int totalEntries = 0;

        int volume = (int) (ex * ey * ez);
        short[] cells = new short[volume];
        Arrays.fill(cells, Blueprint.AIR);

        for (Region region : regions) {
            ListTag paletteTag = region.tag().getList("BlockStatePalette", Tag.TAG_COMPOUND);
            if (paletteTag.isEmpty()) continue;
            if (paletteTag.size() > DroneSecurity.MAX_PALETTE_SIZE) throw new IOException("Schematic palette too large");
            totalEntries += paletteTag.size();
            if (totalEntries > MAX_TOTAL_PALETTE_ENTRIES) throw new IOException("Schematic palette too large");

            // This region's palette, mapped into the merged one (AIR for air).
            short[] toMerged = new short[paletteTag.size()];
            for (int i = 0; i < paletteTag.size(); i++) {
                CompoundTag stateTag = paletteTag.getCompound(i);
                BlockState state = stateCache.computeIfAbsent(stateTag, t -> readState(t, upgradeFrom, currentVersion));
                if (state.isAir()) { toMerged[i] = Blueprint.AIR; continue; }
                Short index = paletteIndex.get(state);
                if (index == null) {
                    if (palette.size() >= DroneSecurity.MAX_PALETTE_SIZE) throw new IOException("Schematic palette too large");
                    index = (short) palette.size();
                    palette.add(state);
                    paletteIndex.put(state, index);
                }
                toMerged[i] = index;
            }

            unpack(region, region.tag().getLongArray("BlockStates"), toMerged, cells,
                (int) (region.minX() - minX), (int) (region.minY() - minY), (int) (region.minZ() - minZ), sizeX, sizeZ);
        }

        BlockState[] paletteArray = palette.toArray(new BlockState[0]);
        int[] paletteCounts = new int[paletteArray.length];
        int blockCount = 0;
        for (short cell : cells) {
            if (cell >= 0) {
                paletteCounts[cell]++;
                blockCount++;
            }
        }
        return new Blueprint(paletteArray, cells, dimensions, paletteCounts, blockCount);
    }

    /**
     * Copies one region's packed blocks into the merged grid. Litematica packs each region y-major (y, then z, then x)
     * at a fixed number of bits per block, and entries may straddle two longs.
     */
    private static void unpack(Region region, long[] packed, short[] toMerged, short[] cells,
                               int offX, int offY, int offZ, int sizeX, int sizeZ) {
        int paletteSize = toMerged.length;
        int bitsPerEntry = Math.max(2, Integer.SIZE - Integer.numberOfLeadingZeros(paletteSize - 1));
        long mask = (1L << bitsPerEntry) - 1;
        int rx = region.sizeX(), rz = region.sizeZ();
        long regionVolume = region.volume();
        for (long i = 0; i < regionVolume; i++) {
            long startOffset = i * bitsPerEntry;
            int startArrIndex = (int) (startOffset >> 6);
            int endArrIndex = (int) ((startOffset + bitsPerEntry - 1) >> 6);
            int startBitOffset = (int) (startOffset & 0x3F);
            if (startArrIndex >= packed.length) break; // the rest of the region isn't stored

            long index;
            if (startArrIndex == endArrIndex) {
                index = (packed[startArrIndex] >>> startBitOffset) & mask;
            } else if (endArrIndex < packed.length) {
                index = ((packed[startArrIndex] >>> startBitOffset) | (packed[endArrIndex] << (64 - startBitOffset))) & mask;
            } else {
                break;
            }
            if (index >= paletteSize) continue;
            short merged = toMerged[(int) index];
            if (merged < 0) continue; // air never erases another region's block

            int lx = (int) (i % rx), lz = (int) ((i / rx) % rz), ly = (int) (i / ((long) rx * rz));
            cells[((ly + offY) * sizeZ + (lz + offZ)) * sizeX + (lx + offX)] = merged;
        }
    }

    /** One palette entry to a block state; unknown blocks become air, unknown properties keep their default. */
    private static BlockState readState(CompoundTag stateTag, int upgradeFrom, int currentVersion) {
        CompoundTag tag = stateTag;
        if (upgradeFrom > 0) {
            try {
                tag = (CompoundTag) DataFixers.getDataFixer()
                    .update(References.BLOCK_STATE, new Dynamic<>(NbtOps.INSTANCE, stateTag.copy()), upgradeFrom, currentVersion)
                    .getValue();
            } catch (RuntimeException e) {
                tag = stateTag; // couldn't upgrade this one: read it as it is
            }
        }
        String name = tag.contains("Name") ? tag.getString("Name") : "minecraft:air";
        ResourceLocation id = ResourceLocation.tryParse(name);
        if (id == null) return Blocks.AIR.defaultBlockState();
        Block block = BuiltInRegistries.BLOCK.getOptional(id).orElse(Blocks.AIR);

        BlockState state = block.defaultBlockState();
        CompoundTag properties = tag.contains("Properties", Tag.TAG_COMPOUND) ? tag.getCompound("Properties") : null;
        if (properties != null) {
            for (String key : properties.getAllKeys()) {
                state = applyProperty(state, key, properties.getString(key));
            }
        }
        return state;
    }

    private static BlockState applyProperty(BlockState state, String key, String value) {
        Property<?> property = state.getBlock().getStateDefinition().getProperty(key);
        if (property != null) {
            return applyPropertyValue(state, property, value);
        }
        return state;
    }

    private static <T extends Comparable<T>> BlockState applyPropertyValue(BlockState state, Property<T> property, String value) {
        return property.getValue(value).map(v -> state.setValue(property, v)).orElse(state);
    }
}
