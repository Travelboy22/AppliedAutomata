package net.mcreator.appliedautomata.client.renderer;

import net.mcreator.appliedautomata.init.AppliedautomataModBlockEntities;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** Client: registers {@link DroneStationRenderer} for the Drone Station block entity. */
@EventBusSubscriber(modid = "appliedautomata", value = Dist.CLIENT)
public class ClientRendererRegistry {

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(AppliedautomataModBlockEntities.DRONE_STATION.get(), DroneStationRenderer::new);
    }
}
