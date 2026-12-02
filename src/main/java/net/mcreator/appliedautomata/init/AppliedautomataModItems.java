package net.mcreator.appliedautomata.init;

import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredItem;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.BlockItem;

import net.mcreator.appliedautomata.item.ArchitectsWandItem;
import net.mcreator.appliedautomata.AppliedautomataMod;

public class AppliedautomataModItems {
	public static final DeferredRegister.Items REGISTRY = DeferredRegister.createItems(AppliedautomataMod.MODID);
	public static final DeferredItem<Item> DRONE_STATION = REGISTRY.register("drone_station", () -> new BlockItem(AppliedautomataModBlocks.DRONE_STATION.get(), new Item.Properties()));
	public static final DeferredItem<Item> ARCHITECTS_WAND = REGISTRY.register("architects_wand", () -> new ArchitectsWandItem(new Item.Properties()));
}
