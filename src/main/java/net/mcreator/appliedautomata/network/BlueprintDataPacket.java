package net.mcreator.appliedautomata.network;

import net.mcreator.appliedautomata.security.DroneSecurity;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/**
 * Server -> Client: one piece of a station's schematic. Sent when a player starts seeing the station's chunk and
 * whenever the schematic changes. {@code totalBytes == 0} means "this station has no schematic".
 * The schematic deliberately never rides in the block entity's own sync data: that goes out inside chunk packets,
 * which can't be split, and a big file there would disconnect players.
 */
public record BlueprintDataPacket(BlockPos stationPos, int transferId, int chunkIndex, int chunkCount, int totalBytes, byte[] data) {

    public static final int MAX_CHUNKS = (DroneSecurity.MAX_BLUEPRINT_BYTES + DroneSecurity.DOWNLOAD_CHUNK_BYTES - 1) / DroneSecurity.DOWNLOAD_CHUNK_BYTES;

    public void encode(FriendlyByteBuf buf) {
        buf.writeBlockPos(this.stationPos);
        buf.writeInt(this.transferId);
        buf.writeVarInt(this.chunkIndex);
        buf.writeVarInt(this.chunkCount);
        buf.writeVarInt(this.totalBytes);
        buf.writeByteArray(this.data);
    }

    public static BlueprintDataPacket decode(FriendlyByteBuf buf) {
        return new BlueprintDataPacket(buf.readBlockPos(), buf.readInt(), buf.readVarInt(), buf.readVarInt(), buf.readVarInt(),
            buf.readByteArray(DroneSecurity.DOWNLOAD_CHUNK_BYTES));
    }

    public static void handle(final BlueprintDataPacket packet, final Supplier<NetworkEvent.Context> context) {
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> net.mcreator.appliedautomata.client.ClientPacketHandlers.blueprintData(packet));
    }
}
