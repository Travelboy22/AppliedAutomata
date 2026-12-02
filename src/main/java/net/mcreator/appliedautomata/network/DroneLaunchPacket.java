package net.mcreator.appliedautomata.network;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/**
 * Server -> Client: a drone just left a station. Clients animate the whole flight locally
 * from (startTick, travelTicks), so nothing else is ever sent for that drone.
 * It also carries build progress (launched/total) and the next queued block for the status display.
 *
 * @param nextStateId block state id of the next queued block, or -1 if this was the last drone
 */
public record DroneLaunchPacket(BlockPos stationPos, BlockPos targetPos, int stateId, long startTick, int travelTicks, boolean destruction,
                                int launched, int total, int nextStateId, boolean nextIsDestruction) {

    public void encode(FriendlyByteBuf buf) {
        buf.writeBlockPos(this.stationPos);
        buf.writeBlockPos(this.targetPos);
        buf.writeVarInt(this.stateId);
        buf.writeVarLong(this.startTick);
        buf.writeVarInt(this.travelTicks);
        buf.writeBoolean(this.destruction);
        buf.writeVarInt(this.launched);
        buf.writeVarInt(this.total);
        buf.writeVarInt(this.nextStateId + 1); // shift so -1 encodes as a 1-byte varint
        buf.writeBoolean(this.nextIsDestruction);
    }

    public static DroneLaunchPacket decode(FriendlyByteBuf buf) {
        return new DroneLaunchPacket(buf.readBlockPos(), buf.readBlockPos(), buf.readVarInt(), buf.readVarLong(), buf.readVarInt(), buf.readBoolean(),
            buf.readVarInt(), buf.readVarInt(), buf.readVarInt() - 1, buf.readBoolean());
    }

    public static void handle(final DroneLaunchPacket packet, final Supplier<NetworkEvent.Context> context) {
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> net.mcreator.appliedautomata.client.ClientPacketHandlers.droneLaunch(packet));
    }
}
