package net.mcreator.appliedautomata.init;

import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.Block;

import net.mcreator.appliedautomata.block.DroneStationBlock;
import net.mcreator.appliedautomata.AppliedautomataMod;

/** The mod's blocks: just the Drone Station. */
public class AppliedautomataModBlocks {
	public static final DeferredRegister<Block> REGISTRY = DeferredRegister.create(ForgeRegistries.BLOCKS, AppliedautomataMod.MODID);
	public static final RegistryObject<Block> DRONE_STATION = REGISTRY.register("drone_station", () -> new DroneStationBlock(BlockBehaviour.Properties.of()));
}
