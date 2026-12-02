package net.mcreator.appliedautomata.config;

import net.mcreator.appliedautomata.AppliedautomataMod;
import net.neoforged.fml.ModList;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * Server settings, in {@code <world>/serverconfig/appliedautomata-server.toml} (created the first time the world loads;
 * a copy in the {@code defaultconfigs} folder is used for new worlds).
 */
public final class StationConfig {

    private StationConfig() {}

    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.BooleanValue KEEP_BUILD_AREA_LOADED;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        builder.push("drone_station");
        KEEP_BUILD_AREA_LOADED = builder
            .comment("While a Drone Station is building, keep the chunks it's building in (and its own chunk) loaded,",
                "so the build carries on when nobody is nearby. The chunks are released when the build finishes,",
                "is cancelled or pauses. Set to false to only build in chunks that are already loaded: walking away",
                "then pauses the build until someone comes back and resumes it.")
            .define("keepBuildAreaLoaded", true);
        builder.pop();
        SPEC = builder.build();
    }

    /** Called once from the mod constructor. */
    public static void register() {
        ModList.get().getModContainerById(AppliedautomataMod.MODID)
            .ifPresent(container -> container.registerConfig(ModConfig.Type.SERVER, SPEC));
    }

    public static boolean keepBuildAreaLoaded() {
        try {
            return KEEP_BUILD_AREA_LOADED.get();
        } catch (RuntimeException e) { // not loaded yet
            return KEEP_BUILD_AREA_LOADED.getDefault();
        }
    }
}
