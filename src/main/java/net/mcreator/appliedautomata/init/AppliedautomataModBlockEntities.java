package net.mcreator.appliedautomata.init;

import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import net.minecraft.world.level.block.entity.BlockEntityType;

import net.mcreator.appliedautomata.block.entity.DroneStationBlockEntity;
import net.mcreator.appliedautomata.AppliedautomataMod;

/** The mod's block entity types: just the Drone Station's. */
public class AppliedautomataModBlockEntities {
	public static final DeferredRegister<BlockEntityType<?>> REGISTRY = DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, AppliedautomataMod.MODID);
	@SuppressWarnings("DataFlowIssue")
	public static final RegistryObject<BlockEntityType<DroneStationBlockEntity>> DRONE_STATION = REGISTRY.register("drone_station",
			() -> BlockEntityType.Builder.of(DroneStationBlockEntity::new, AppliedautomataModBlocks.DRONE_STATION.get()).build(null));
	// The station has no inventory, so (unlike the MCreator-generated code) no item capability is attached to it.
}
