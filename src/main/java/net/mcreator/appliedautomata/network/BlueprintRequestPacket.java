package net.mcreator.appliedautomata.network;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** Client -> Server: "I don't have the schematic you just offered, please send it." Only honoured once per offer. */
public record BlueprintRequestPacket(BlockPos stationPos, int revision) {

    public void encode(FriendlyByteBuf buf) {
        buf.writeBlockPos(this.stationPos);
        buf.writeInt(this.revision);
    }

    public static BlueprintRequestPacket decode(FriendlyByteBuf buf) {
        return new BlueprintRequestPacket(buf.readBlockPos(), buf.readInt());
    }

    public static void handle(final BlueprintRequestPacket packet, final Supplier<NetworkEvent.Context> context) {
        BlueprintTransfers.handleRequest(context.get().getSender(), packet);
    }
}
