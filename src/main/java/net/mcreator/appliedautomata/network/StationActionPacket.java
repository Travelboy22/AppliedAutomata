package net.mcreator.appliedautomata.network;

import net.mcreator.appliedautomata.block.entity.DroneStationBlockEntity;
import net.mcreator.appliedautomata.security.DroneSecurity;
import net.mcreator.appliedautomata.security.StationAccess;
import net.mcreator.appliedautomata.security.StationSessions;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** Client -> Server: simple station buttons that carry no data beyond which station. */
public record StationActionPacket(BlockPos stationPos, Action action) {

    public enum Action {
        /** Stop the running build; in-flight materials return to the network. */
        STOP_BUILD,
        /** Owner/operator only: Private -> Shared -> Private. */
        CYCLE_ACCESS,
        /** Ask for the materials list (answered with a {@link MaterialsPacket}). */
        REQUEST_MATERIALS;

        private static final Action[] VALUES = values();
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeBlockPos(this.stationPos);
        buf.writeVarInt(this.action.ordinal());
    }

    public static StationActionPacket decode(FriendlyByteBuf buf) {
        BlockPos pos = buf.readBlockPos();
        int ordinal = buf.readVarInt();
        if (ordinal < 0 || ordinal >= Action.VALUES.length) throw new IllegalArgumentException("Invalid station action");
        return new StationActionPacket(pos, Action.VALUES[ordinal]);
    }

    public static void handle(final StationActionPacket packet, final Supplier<NetworkEvent.Context> context) {
        ServerPlayer player = context.get().getSender();
        if (player == null) return;

        if (packet.action() == Action.CYCLE_ACCESS) {
            // Managing access is owner/op only, so it doesn't go through the normal "can use" gate.
            if (!DroneSecurity.canUseStation(player, packet.stationPos())) return;
            if (!StationSessions.has(player, packet.stationPos())) return;
            if (!(player.level().getBlockEntity(packet.stationPos()) instanceof DroneStationBlockEntity station)) return;
            if (!StationAccess.canManage(player, station)) {
                player.sendSystemMessage(Component.literal("Only the station's owner can change who may use it.").withStyle(ChatFormatting.RED));
                return;
            }
            if (station.getStationOwnerId() == null) station.claimOwnership(player);
            station.setAccessMode(station.getAccessMode().next());
            return;
        }

        // The materials list is polled every second while the GUI is open: don't spam denial messages.
        boolean quiet = packet.action() == Action.REQUEST_MATERIALS;
        DroneStationBlockEntity station = DroneSecurity.authorize(player, packet.stationPos(), quiet);
        if (station == null) return;
        switch (packet.action()) {
            case STOP_BUILD -> {
                boolean wasPaused = station.isPaused();
                if (station.stopBuild()) {
                    player.sendSystemMessage(Component.literal(wasPaused
                            ? "Paused build cancelled."
                            : "Build stopped. Materials in flight were returned to the network.")
                        .withStyle(ChatFormatting.YELLOW));
                }
            }
            case REQUEST_MATERIALS -> {
                // While the schematic is still being read (right after a world loads) there is no list yet:
                // don't answer, so the screen keeps showing "Loading..." and asks again shortly.
                station.getBlueprint(); // starts or collects the background read
                if (station.isBuilding || !station.isBlueprintLoading())
                    AppliedAutomataNetwork.sendToPlayer(player, new MaterialsPacket(packet.stationPos(), station.getMaterialsSnapshot()));
            }
            default -> {}
        }
    }
}
