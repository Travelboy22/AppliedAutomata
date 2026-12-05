package net.mcreator.appliedautomata.client.renderer;

import net.mcreator.appliedautomata.init.AppliedautomataModBlockEntities;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.client.event.EntityRenderersEvent;

/** Client: registers {@link DroneStationRenderer} for the Drone Station block entity. */
@Mod.EventBusSubscriber(modid = "appliedautomata", value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public class ClientRendererRegistry {

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(AppliedautomataModBlockEntities.DRONE_STATION.get(), DroneStationRenderer::new);
    }
}
