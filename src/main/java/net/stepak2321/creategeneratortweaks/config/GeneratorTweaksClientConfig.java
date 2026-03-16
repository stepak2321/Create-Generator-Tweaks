package net.stepak2321.creategeneratortweaks.config;

import net.neoforged.neoforge.common.ModConfigSpec;

public final class GeneratorTweaksClientConfig {
    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.BooleanValue ENABLE_ENGINE_GOGGLE_LINES;
    public static final ModConfigSpec.BooleanValue ENABLE_GENERATOR_GOGGLE_SPEED_LINES;

    private GeneratorTweaksClientConfig() {
    }

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        builder.comment("Generator Tweaks client-only options").push("client");

        ENABLE_ENGINE_GOGGLE_LINES = builder
                .comment("Add extra Engineer's Goggles tooltip lines on CDG engines (power + fuel usage).")
                .define("engineGoggleLines", true);

        ENABLE_GENERATOR_GOGGLE_SPEED_LINES = builder
                .comment("Add extra Engineer's Goggles tooltip lines on Create generators (speed).")
                .define("generatorGoggleSpeedLines", true);

        builder.pop();
        SPEC = builder.build();
    }
}