package net.mcreator.appliedautomata.init;

import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.BlockItem;

import net.mcreator.appliedautomata.item.ArchitectsWandItem;
import net.mcreator.appliedautomata.AppliedautomataMod;

/**
 * The mod's items: the Drone Station's block item and the Architect's Wand. The guide book is Patchouli's own book
 * item with this mod's book id (see {@link net.mcreator.appliedautomata.guide.GuideBookRecipe}).
 */
public class AppliedautomataModItems {
	public static final DeferredRegister<Item> REGISTRY = DeferredRegister.create(ForgeRegistries.ITEMS, AppliedautomataMod.MODID);
	public static final RegistryObject<Item> DRONE_STATION = REGISTRY.register("drone_station", () -> new BlockItem(AppliedautomataModBlocks.DRONE_STATION.get(), new Item.Properties()));
	public static final RegistryObject<Item> ARCHITECTS_WAND = REGISTRY.register("architects_wand", () -> new ArchitectsWandItem(new Item.Properties()));
}
