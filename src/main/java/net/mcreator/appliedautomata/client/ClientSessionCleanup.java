package net.mcreator.appliedautomata.client;

import net.mcreator.appliedautomata.network.BlueprintDownloads;
import net.mcreator.appliedautomata.network.MaterialsPacket;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;

/**
 * Leaving a world or server forgets per-world client data, so a station at the same coordinates in the next world
 * never briefly shows the last world's schematic or materials list.
 */
@Mod.EventBusSubscriber(modid = "appliedautomata", value = Dist.CLIENT)
public final class ClientSessionCleanup {

    private ClientSessionCleanup() {}

    @SubscribeEvent
    public static void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        BlueprintDownloads.clearSession();
        MaterialsPacket.CLIENT_CACHE.clear();
    }
}
