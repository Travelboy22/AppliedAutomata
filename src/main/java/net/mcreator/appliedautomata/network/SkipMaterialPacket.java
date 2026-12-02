package net.mcreator.appliedautomata.network;

import appeng.api.stacks.AEKey;
import net.mcreator.appliedautomata.block.entity.DroneStationBlockEntity;
import net.mcreator.appliedautomata.security.DroneSecurity;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/**
 * Client -> Server: the "Skip" button on a materials row. The running build stops waiting for this
 * material: what the network has still gets used, blocks that would need more are left out.
 */
public record SkipMaterialPacket(BlockPos stationPos, AEKey key) {

    public void encode(FriendlyByteBuf buf) {
        buf.writeBlockPos(this.stationPos);
        AEKey.writeKey(buf, this.key);
    }

    public static SkipMaterialPacket decode(FriendlyByteBuf buf) {
        BlockPos pos = buf.readBlockPos();
        AEKey key = AEKey.readKey(buf);
        if (key == null) throw new IllegalArgumentException("Invalid material");
        return new SkipMaterialPacket(pos, key);
    }

    public static void handle(final SkipMaterialPacket packet, final Supplier<NetworkEvent.Context> context) {
        ServerPlayer player = context.get().getSender();
        if (player == null) return;
        DroneStationBlockEntity station = DroneSecurity.authorize(player, packet.stationPos());
        if (station == null) return;
        // Only materials the running build actually uses can be skipped (checked inside), so junk keys do nothing.
        if (!station.skipMaterial(packet.key())) return;

        player.sendSystemMessage(Component.literal("Skipping ").append(packet.key().getDisplayName())
            .append(": blocks that need more than the network has will be left out.")
            .withStyle(ChatFormatting.YELLOW));
        // Refresh the list right away so the button turns into "skipping".
        AppliedAutomataNetwork.sendToPlayer(player, new MaterialsPacket(packet.stationPos(), station.getMaterialsSnapshot()));
    }
}
