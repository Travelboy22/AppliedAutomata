package net.mcreator.appliedautomata.network;

import net.mcreator.appliedautomata.block.entity.DroneStationBlockEntity;
import net.mcreator.appliedautomata.security.DroneSecurity;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/**
 * Client -> Server: turn a station's shared preview wireframe on or off.
 * Sends the desired value (not a toggle) so a double-click can't leave clients out of sync.
 */
public record SetPreviewPacket(BlockPos stationPos, boolean previewing) {

    public void encode(FriendlyByteBuf buf) {
        buf.writeBlockPos(this.stationPos);
        buf.writeBoolean(this.previewing);
    }

    public static SetPreviewPacket decode(FriendlyByteBuf buf) {
        return new SetPreviewPacket(buf.readBlockPos(), buf.readBoolean());
    }

    public static void handle(final SetPreviewPacket packet, final Supplier<NetworkEvent.Context> context) {
        ServerPlayer player = context.get().getSender();
        if (player == null) return;
        DroneStationBlockEntity station = DroneSecurity.authorize(player, packet.stationPos());
        if (station != null) station.setPreviewing(packet.previewing());
    }
}
