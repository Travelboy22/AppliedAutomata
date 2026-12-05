package net.mcreator.appliedautomata.compat.kubejs;

import net.mcreator.appliedautomata.block.entity.DroneStationBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

/**
 * The {@code AppliedAutomata} binding: read-mostly helpers for scripts. Only things that are safe to call at any time
 * from the server thread are here; everything that changes a station goes through the same code as the GUI buttons.
 *
 * <pre>
 * const station = AppliedAutomata.getStation(level, pos)
 * if (station &amp;&amp; AppliedAutomata.isBuilding(station)) AppliedAutomata.stopBuild(station)
 * </pre>
 */
public final class AppliedAutomataBindings {

    private AppliedAutomataBindings() {}

    /** The Drone Station at {@code pos}, or null if there is none (or its chunk isn't loaded). */
    @Nullable
    public static DroneStationBlockEntity getStation(Level level, BlockPos pos) {
        if (level == null || pos == null || !level.isLoaded(pos)) return null;
        return level.getBlockEntity(pos) instanceof DroneStationBlockEntity station ? station : null;
    }

    public static boolean isBuilding(DroneStationBlockEntity station) { return station.isBuilding; }
    public static boolean isPaused(DroneStationBlockEntity station) { return station.isPaused(); }
    /** The loaded schematic's file name, or "" if none. */
    public static String getSchematicName(DroneStationBlockEntity station) { return station.getBlueprintName(); }
    /** Build progress from 0.0 to 1.0 (drones sent out of the total), 0 when idle. */
    public static double getProgress(DroneStationBlockEntity station) {
        int total = station.getBuildTotal();
        return total <= 0 ? 0.0 : Math.min(1.0, (double) station.getBuildLaunched() / total);
    }
    /** Name of the player who owns the station, or "" if nobody does yet. */
    public static String getOwnerName(DroneStationBlockEntity station) { return station.getStationOwnerName(); }
    /** "OK", "NO_NETWORK", "NO_POWER", "NO_CHANNEL", "LOW_POWER", "WAITING_ITEMS", "CRAFTING", "NO_CRAFTING_CPU" or "CANT_CRAFT". */
    public static String getStatus(DroneStationBlockEntity station) { return station.getStatus().name(); }

    /**
     * Stops a running build (or cancels a paused one) exactly like the Stop Build button: materials in flight go back
     * to the network and the station's crafting jobs are cancelled. Server side only. @return false if nothing to stop
     */
    public static boolean stopBuild(DroneStationBlockEntity station) {
        if (station.getLevel() == null || station.getLevel().isClientSide()) return false;
        return station.stopBuild();
    }
}
