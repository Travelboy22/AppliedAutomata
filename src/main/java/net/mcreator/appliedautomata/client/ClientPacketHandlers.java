package net.mcreator.appliedautomata.client;

import net.mcreator.appliedautomata.block.entity.DroneStationBlockEntity;
import net.mcreator.appliedautomata.network.AppliedAutomataNetwork;
import net.mcreator.appliedautomata.network.BlueprintDataPacket;
import net.mcreator.appliedautomata.network.BlueprintDownloads;
import net.mcreator.appliedautomata.network.BlueprintOfferPacket;
import net.mcreator.appliedautomata.network.BlueprintRequestPacket;
import net.mcreator.appliedautomata.network.DroneLaunchPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

/**
 * Client side of the server-to-client messages. Only ever reached through DistExecutor, so a dedicated server
 * never loads this class (Forge's SimpleChannel has no per-side context player like NeoForge payloads do).
 */
public final class ClientPacketHandlers {

    private ClientPacketHandlers() {}

    public static void blueprintOffer(BlueprintOfferPacket packet) {
        Level level = Minecraft.getInstance().level;
        if (level == null) return;
        if (BlueprintDownloads.receiveOffer(level, packet)) {
            AppliedAutomataNetwork.sendToServer(new BlueprintRequestPacket(packet.stationPos(), packet.revision()));
        }
    }

    public static void blueprintData(BlueprintDataPacket packet) {
        Level level = Minecraft.getInstance().level;
        if (level != null) BlueprintDownloads.receive(level, packet);
    }

    public static void droneLaunch(DroneLaunchPacket packet) {
        Level level = Minecraft.getInstance().level;
        if (level == null) return;
        if (level.getBlockEntity(packet.stationPos()) instanceof DroneStationBlockEntity station) {
            station.addClientDrone(new DroneStationBlockEntity.ClientDrone(
                packet.targetPos(),
                Block.stateById(packet.stateId()),
                packet.startTick(),
                packet.travelTicks(),
                packet.destruction()
            ));
            station.updateClientProgress(
                packet.launched(),
                packet.total(),
                packet.nextStateId() < 0 ? null : Block.stateById(packet.nextStateId()),
                packet.nextIsDestruction()
            );
        }
    }
}
