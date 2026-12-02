package net.mcreator.appliedautomata.build;

import net.mcreator.appliedautomata.AppliedautomataMod;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraftforge.common.world.ForgeChunkManager;

/**
 * Chunk tickets for building stations (owned by the station's position). A build that was running when the server
 * stopped comes back paused, so every ticket left in the save is dropped when the world loads.
 * (Forge 1.20.1: {@link ForgeChunkManager}; NeoForge versions use a TicketController.)
 */
public final class StationChunkLoader {

    private StationChunkLoader() {}

    /** Called once from the mod constructor. */
    public static void register() {
        ForgeChunkManager.setForcedChunkLoadingCallback(AppliedautomataMod.MODID,
            (level, tickets) -> new java.util.ArrayList<>(tickets.getBlockTickets().keySet()).forEach(tickets::removeAllTickets));
    }

    /** Adds or removes the station's ticket on one chunk. Adding loads the chunk right away if it isn't loaded. */
    public static void force(ServerLevel level, BlockPos station, int chunkX, int chunkZ, boolean add) {
        try {
            ForgeChunkManager.forceChunk(level, AppliedautomataMod.MODID, station, chunkX, chunkZ, add, false);
        } catch (RuntimeException e) {
            AppliedautomataMod.LOGGER.warn("Applied Automata: couldn't {} chunk [{}, {}] for the Drone Station at {}",
                add ? "load" : "release", chunkX, chunkZ, station.toShortString(), e);
        }
    }
}
