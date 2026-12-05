package net.mcreator.appliedautomata.config;

import net.mcreator.appliedautomata.AppliedautomataMod;
import net.neoforged.fml.ModList;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * Visual settings for one player, in {@code config/appliedautomata-client.toml}. None of these change gameplay;
 * they only decide what this client draws (drones, the floating status text, the hologram's detail).
 */
public final class ClientConfig {

    private ClientConfig() {}

    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.BooleanValue SHOW_DRONES;
    public static final ModConfigSpec.IntValue MAX_VISIBLE_DRONES;
    public static final ModConfigSpec.BooleanValue SHOW_STATUS_TEXT;
    public static final ModConfigSpec.IntValue STATUS_TEXT_RANGE;
    public static final ModConfigSpec.IntValue HOLOGRAM_MAX_LINES;

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();
        b.push("visuals");
        SHOW_DRONES = b
            .comment("Draw the flying drones and the blocks they carry. Turn off to save frames on big builds. Default true.")
            .define("showDrones", true);
        MAX_VISIBLE_DRONES = b
            .comment("Most drones drawn per station at once; the oldest are dropped first. Default 1024.")
            .defineInRange("maxVisibleDrones", 1024, 16, 16_384);
        SHOW_STATUS_TEXT = b
            .comment("Show the floating status text in front of a Drone Station. Default true.")
            .define("showStatusText", true);
        STATUS_TEXT_RANGE = b
            .comment("Status text is drawn when you are within this many blocks of the station. Default 32.")
            .defineInRange("statusTextRange", 32, 4, 256);
        HOLOGRAM_MAX_LINES = b
            .comment("Line budget for the schematic hologram. Bigger builds than this get a simpler outline.",
                "Higher values show more detail but cost more frames. Default 250000.")
            .defineInRange("hologramMaxLines", 250_000, 10_000, 2_000_000);
        b.pop();
        SPEC = b.build();
    }

    /** Called once from the mod constructor (client configs are only ever loaded on a client). */
    public static void register() {
        ModList.get().getModContainerById(AppliedautomataMod.MODID)
            .ifPresent(container -> container.registerConfig(ModConfig.Type.CLIENT, SPEC));
    }

    public static boolean showDrones() { return StationConfig.get(SHOW_DRONES); }
    public static int maxVisibleDrones() { return StationConfig.get(MAX_VISIBLE_DRONES); }
    public static boolean showStatusText() { return StationConfig.get(SHOW_STATUS_TEXT); }
    public static int statusTextRange() { return StationConfig.get(STATUS_TEXT_RANGE); }
    public static int hologramMaxLines() { return StationConfig.get(HOLOGRAM_MAX_LINES); }
}
