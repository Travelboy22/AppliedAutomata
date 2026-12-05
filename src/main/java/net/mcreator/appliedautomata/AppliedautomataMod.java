package net.mcreator.appliedautomata;

import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.LogManager;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.eventbus.api.IEventBus;

import net.mcreator.appliedautomata.init.AppliedautomataModTabs;
import net.mcreator.appliedautomata.init.AppliedautomataModItems;
import net.mcreator.appliedautomata.init.AppliedautomataModBlocks;
import net.mcreator.appliedautomata.init.AppliedautomataModBlockEntities;

@Mod("appliedautomata")
public class AppliedautomataMod {
	public static final Logger LOGGER = LogManager.getLogger(AppliedautomataMod.class);
	public static final String MODID = "appliedautomata";

	public AppliedautomataMod() {
		IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
		net.mcreator.appliedautomata.config.StationConfig.register();
		net.mcreator.appliedautomata.network.AppliedAutomataNetwork.register();
		net.mcreator.appliedautomata.build.StationChunkLoader.register();
		net.mcreator.appliedautomata.config.ClientConfig.register();
		AppliedautomataModBlocks.REGISTRY.register(modEventBus);
		AppliedautomataModBlockEntities.REGISTRY.register(modEventBus);
		AppliedautomataModItems.REGISTRY.register(modEventBus);
		net.mcreator.appliedautomata.guide.GuideBookRecipe.register(modEventBus);
		AppliedautomataModTabs.REGISTRY.register(modEventBus);
	}
}
