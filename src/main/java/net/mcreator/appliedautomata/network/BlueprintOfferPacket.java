package net.mcreator.appliedautomata.network;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/**
 * Server -> Client: "this station's schematic is {@code totalBytes} long and has this fingerprint (SHA-256)".
 * A client that already has a file with that fingerprint uses its copy; otherwise it answers with a
 * {@link BlueprintRequestPacket} and the file follows as {@link BlueprintDataPacket} pieces.
 * {@code totalBytes == 0} means "this station has no schematic".
 */
public record BlueprintOfferPacket(BlockPos stationPos, int revision, int totalBytes, byte[] hash) {

    public static final int HASH_BYTES = 32;

    public void encode(FriendlyByteBuf buf) {
        buf.writeBlockPos(this.stationPos);
        buf.writeInt(this.revision);
        buf.writeVarInt(this.totalBytes);
        buf.writeByteArray(this.hash);
    }

    public static BlueprintOfferPacket decode(FriendlyByteBuf buf) {
        return new BlueprintOfferPacket(buf.readBlockPos(), buf.readInt(), buf.readVarInt(), buf.readByteArray(HASH_BYTES));
    }

    public static void handle(final BlueprintOfferPacket packet, final Supplier<NetworkEvent.Context> context) {
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> net.mcreator.appliedautomata.client.ClientPacketHandlers.blueprintOffer(packet));
    }
}
