package net.mcreator.appliedautomata.ae2;

import appeng.api.AECapabilities;
import net.mcreator.appliedautomata.init.AppliedautomataModBlockEntities;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/** Lets ME cables find and connect to the Drone Station. */
@EventBusSubscriber(modid = "appliedautomata")
public final class Ae2CapabilityRegistration {

    private Ae2CapabilityRegistration() {}

    @SubscribeEvent
    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(AECapabilities.IN_WORLD_GRID_NODE_HOST,
            AppliedautomataModBlockEntities.DRONE_STATION.get(), (station, context) -> station);
    }
}
