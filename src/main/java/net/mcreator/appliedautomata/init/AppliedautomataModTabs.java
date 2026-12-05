package net.mcreator.appliedautomata.init;

import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.network.chat.Component;
import net.minecraft.core.registries.Registries;

import net.mcreator.appliedautomata.AppliedautomataMod;

/** The mod's creative tab, holding the Drone Station and the Architect's Wand. */
public class AppliedautomataModTabs {
	public static final DeferredRegister<CreativeModeTab> REGISTRY = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, AppliedautomataMod.MODID);
	public static final DeferredHolder<CreativeModeTab, CreativeModeTab> APPLIED_AUTOMATICA = REGISTRY.register("applied_automatica",
			() -> CreativeModeTab.builder().title(Component.translatable("item_group.appliedautomata.applied_automatica")).icon(() -> new ItemStack(AppliedautomataModBlocks.DRONE_STATION.get())).displayItems((parameters, tabData) -> {
				tabData.accept(AppliedautomataModBlocks.DRONE_STATION.get().asItem());
				tabData.accept(AppliedautomataModItems.ARCHITECTS_WAND.get());
			}).build());
}