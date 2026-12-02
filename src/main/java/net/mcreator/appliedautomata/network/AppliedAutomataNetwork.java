package net.mcreator.appliedautomata.network;

import net.mcreator.appliedautomata.AppliedautomataMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

/**
 * The mod's network channel (Forge {@link SimpleChannel}; the 1.21+ versions use NeoForge payloads instead).
 * Every message carries the same data, in the same order, as the newer payload versions.
 */
public final class AppliedAutomataNetwork {

    private AppliedAutomataNetwork() {}

    /** Bump when any message format changes, so mismatched client/server versions are refused at login. */
    private static final String PROTOCOL = "7";

    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
        new ResourceLocation(AppliedautomataMod.MODID, "main"), () -> PROTOCOL, PROTOCOL::equals, PROTOCOL::equals);

    /** Called once from the mod constructor. */
    public static void register() {
        int id = 0;

        // Client -> Server: build without a missing material
        CHANNEL.messageBuilder(SkipMaterialPacket.class, id++, NetworkDirection.PLAY_TO_SERVER)
            .encoder(SkipMaterialPacket::encode).decoder(SkipMaterialPacket::decode).consumerMainThread(SkipMaterialPacket::handle).add();

        // Client -> Server: stop build / change access / request the materials list
        CHANNEL.messageBuilder(StationActionPacket.class, id++, NetworkDirection.PLAY_TO_SERVER)
            .encoder(StationActionPacket::encode).decoder(StationActionPacket::decode).consumerMainThread(StationActionPacket::handle).add();

        // Server -> Client: materials list for the station GUI
        CHANNEL.messageBuilder(MaterialsPacket.class, id++, NetworkDirection.PLAY_TO_CLIENT)
            .encoder(MaterialsPacket::encode).decoder(MaterialsPacket::decode).consumerMainThread(MaterialsPacket::handle).add();

        // Client -> Server: a schematic upload, in pieces
        CHANNEL.messageBuilder(BlueprintUploadPacket.class, id++, NetworkDirection.PLAY_TO_SERVER)
            .encoder(BlueprintUploadPacket::encode).decoder(BlueprintUploadPacket::decode).consumerMainThread(BlueprintTransfers::handleUpload).add();

        // Server -> Client: a station's schematic fingerprint; the client asks for the file only if it doesn't have it
        CHANNEL.messageBuilder(BlueprintOfferPacket.class, id++, NetworkDirection.PLAY_TO_CLIENT)
            .encoder(BlueprintOfferPacket::encode).decoder(BlueprintOfferPacket::decode).consumerMainThread(BlueprintOfferPacket::handle).add();

        // Client -> Server: please send the schematic you offered
        CHANNEL.messageBuilder(BlueprintRequestPacket.class, id++, NetworkDirection.PLAY_TO_SERVER)
            .encoder(BlueprintRequestPacket::encode).decoder(BlueprintRequestPacket::decode).consumerMainThread(BlueprintRequestPacket::handle).add();

        // Server -> Client: a station's schematic, in pieces
        CHANNEL.messageBuilder(BlueprintDataPacket.class, id++, NetworkDirection.PLAY_TO_CLIENT)
            .encoder(BlueprintDataPacket::encode).decoder(BlueprintDataPacket::decode).consumerMainThread(BlueprintDataPacket::handle).add();

        // Client -> Server: start (or resume) a build
        CHANNEL.messageBuilder(StartBuildPacket.class, id++, NetworkDirection.PLAY_TO_SERVER)
            .encoder(StartBuildPacket::encode).decoder(StartBuildPacket::decode).consumerMainThread(StartBuildHandler::handle).add();

        // Client -> Server: show/hide the shared preview wireframe
        CHANNEL.messageBuilder(SetPreviewPacket.class, id++, NetworkDirection.PLAY_TO_SERVER)
            .encoder(SetPreviewPacket::encode).decoder(SetPreviewPacket::decode).consumerMainThread(SetPreviewPacket::handle).add();

        // Server -> Client: one tiny packet per drone launch; clients animate the flight themselves
        CHANNEL.messageBuilder(DroneLaunchPacket.class, id++, NetworkDirection.PLAY_TO_CLIENT)
            .encoder(DroneLaunchPacket::encode).decoder(DroneLaunchPacket::decode).consumerMainThread(DroneLaunchPacket::handle).add();
    }

    // ------------------------------------------------------------------ sending helpers

    public static void sendToServer(Object message) {
        CHANNEL.sendToServer(message);
    }

    public static void sendToPlayer(ServerPlayer player, Object message) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), message);
    }

    public static void sendToPlayersNear(ServerLevel level, double x, double y, double z, double radius, Object message) {
        CHANNEL.send(PacketDistributor.NEAR.with(PacketDistributor.TargetPoint.p(x, y, z, radius, level.dimension())), message);
    }
}
