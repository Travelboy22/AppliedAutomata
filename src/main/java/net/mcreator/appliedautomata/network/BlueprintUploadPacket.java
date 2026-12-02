package net.mcreator.appliedautomata.network;

import net.mcreator.appliedautomata.security.DroneSecurity;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;

/**
 * Client -> Server: one piece of a schematic upload. A file is sent as {@code chunkCount} pieces of
 * {@link DroneSecurity#UPLOAD_CHUNK_BYTES} (the last may be shorter), in order, all with the same {@code uploadId}.
 * The server reassembles them (see {@link BlueprintTransfers}) and only then checks and parses the file.
 */
public record BlueprintUploadPacket(BlockPos stationPos, int uploadId, int chunkIndex, int chunkCount, int totalBytes,
                                    String fileName, byte[] data) {

    public static final int MAX_NAME_LENGTH = 256;
    /** Enough pieces for the largest allowed file. */
    public static final int MAX_CHUNKS = (DroneSecurity.MAX_BLUEPRINT_BYTES + DroneSecurity.UPLOAD_CHUNK_BYTES - 1) / DroneSecurity.UPLOAD_CHUNK_BYTES;

    public void encode(FriendlyByteBuf buf) {
        buf.writeBlockPos(this.stationPos);
        buf.writeInt(this.uploadId);
        buf.writeVarInt(this.chunkIndex);
        buf.writeVarInt(this.chunkCount);
        buf.writeVarInt(this.totalBytes);
        buf.writeUtf(this.fileName, MAX_NAME_LENGTH);
        buf.writeByteArray(this.data);
    }

    /** Every length is bounded on read, so a forged packet can't make the server allocate much. */
    public static BlueprintUploadPacket decode(FriendlyByteBuf buf) {
        return new BlueprintUploadPacket(buf.readBlockPos(), buf.readInt(), buf.readVarInt(), buf.readVarInt(), buf.readVarInt(),
            buf.readUtf(MAX_NAME_LENGTH), buf.readByteArray(DroneSecurity.UPLOAD_CHUNK_BYTES));
    }
}
