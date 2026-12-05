package net.mcreator.appliedautomata.init;

import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredBlock;

import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.Block;

import net.mcreator.appliedautomata.block.DroneStationBlock;
import net.mcreator.appliedautomata.AppliedautomataMod;

/** The mod's blocks: just the Drone Station. */
public class AppliedautomataModBlocks {
	public static final DeferredRegister.Blocks REGISTRY = DeferredRegister.createBlocks(AppliedautomataMod.MODID);
	public static final DeferredBlock<Block> DRONE_STATION = REGISTRY.register("drone_station", () -> new DroneStationBlock(BlockBehaviour.Properties.of()));
}
