package net.mcreator.appliedautomata.ae2;

import net.mcreator.appliedautomata.AppliedautomataMod;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;

import java.util.Set;

/**
 * Applied Automata runs with any AE2 19.2.x for Minecraft 1.21.1.
 * This writes to the log which AE2 versions this build was tested with, and warns when the installed one isn't
 * among them, so a crash report makes the cause obvious. It never stops the game.
 */
@EventBusSubscriber(modid = "appliedautomata")
public final class Ae2VersionCheck {

    private Ae2VersionCheck() {}

    /** AE2 versions this release was tested with. Add to this when you test a new one. */
    public static final Set<String> TESTED_AE2_VERSIONS = Set.of("19.2.20");

    @SubscribeEvent
    public static void onCommonSetup(FMLCommonSetupEvent event) {
        ModList.get().getModContainerById("ae2").ifPresent(container -> {
            String installed = container.getModInfo().getVersion().toString();
            if (TESTED_AE2_VERSIONS.contains(installed)) {
                AppliedautomataMod.LOGGER.info("Applied Automata: running with Applied Energistics 2 {} (tested).", installed);
            } else {
                AppliedautomataMod.LOGGER.warn("Applied Automata was tested with Applied Energistics 2 {}, but this game has AE2 {}. "
                    + "It should still work; if something breaks, the AE2 version is the first thing to check.",
                    String.join(", ", TESTED_AE2_VERSIONS), installed);
            }
        });
    }
}
