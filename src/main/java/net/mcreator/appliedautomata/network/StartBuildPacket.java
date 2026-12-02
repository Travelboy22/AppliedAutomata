package net.mcreator.appliedautomata.network;

import net.mcreator.appliedautomata.build.ObstacleMode;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;

/**
 * Client -> Server: start a build, or resume a paused one (a resumed build keeps its own settings).
 *
 * @param obstacles  what to do about blocks in the way
 * @param opOverride build from nothing (no ME network or items). The server only honours it for
 *                   creative-mode players and operators.
 */
public record StartBuildPacket(BlockPos stationPos, ObstacleMode obstacles, boolean opOverride) {

    public void encode(FriendlyByteBuf buf) {
        buf.writeBlockPos(this.stationPos);
        buf.writeVarInt(this.obstacles.ordinal());
        buf.writeBoolean(this.opOverride);
    }

    public static StartBuildPacket decode(FriendlyByteBuf buf) {
        return new StartBuildPacket(buf.readBlockPos(), ObstacleMode.byOrdinal(buf.readVarInt()), buf.readBoolean());
    }
}
