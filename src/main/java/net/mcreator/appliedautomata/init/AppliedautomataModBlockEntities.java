package net.mcreator.appliedautomata.init;

import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;

import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.core.registries.BuiltInRegistries;

import net.mcreator.appliedautomata.block.entity.DroneStationBlockEntity;
import net.mcreator.appliedautomata.AppliedautomataMod;

/** The mod's block entity types: just the Drone Station's. */
public class AppliedautomataModBlockEntities {
	public static final DeferredRegister<BlockEntityType<?>> REGISTRY = DeferredRegister.create(BuiltInRegistries.BLOCK_ENTITY_TYPE, AppliedautomataMod.MODID);
	@SuppressWarnings("DataFlowIssue")
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<DroneStationBlockEntity>> DRONE_STATION = REGISTRY.register("drone_station",
			() -> BlockEntityType.Builder.of(DroneStationBlockEntity::new, AppliedautomataModBlocks.DRONE_STATION.get()).build(null));
	// The station has no inventory, so (unlike the MCreator-generated code) no item capability is registered for it.
}
