package net.stepak2321.creategeneratortweaks.config;

import net.neoforged.neoforge.common.ModConfigSpec;

public final class GeneratorTweaksServerConfig {
    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.BooleanValue ENABLE_REDSTONE_ENGINE_SPEED_CONTROL_FOR_CDG;
    public static final ModConfigSpec.EnumValue<CdgStressMode> CDG_ENGINE_STRESS_MODE;

    public static final ModConfigSpec.BooleanValue ENABLE_ENGINE_OFF_PARTICLES;
    public static final ModConfigSpec.IntValue ENGINE_OFF_PARTICLE_INTERVAL_TICKS;
    public static final ModConfigSpec.IntValue ENGINE_OFF_PARTICLE_COUNT;

    private GeneratorTweaksServerConfig() {
    }

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        builder.comment("Generator Tweaks server/gameplay options").push("server");

        ENABLE_REDSTONE_ENGINE_SPEED_CONTROL_FOR_CDG = builder
                .comment("Scale Create Diesel Generators engine RPM by analog redstone signal (0-15).")
                .comment("If a redstone signal source (lever, dust, repeater, etc.) is adjacent and the power is 0, the engine is stopped.")
                .define("analogRedstoneForCdgEngines", true);

        CDG_ENGINE_STRESS_MODE = builder
                .comment("How CDG engine stress capacity (SU) behaves when analog redstone changes RPM:")
                .comment("- VANILLA: whatever the engine calculates normally (SU changes with RPM)")
                .comment("- CONSTANT: keep SU constant while RPM changes (recommended)")
                .comment("- SCALED: scale SU by redstone factor")
                .defineEnum("cdgEngineStressMode", CdgStressMode.CONSTANT);

        ENABLE_ENGINE_OFF_PARTICLES = builder
                .comment("Spawn red particles around CDG engines when stopped by redstone (power 0 with a signal source nearby).")
                .define("engineOffRedParticles", true);

        ENGINE_OFF_PARTICLE_INTERVAL_TICKS = builder
                .comment("How often to spawn red particles while stopped (in ticks). 20 ticks = 1 second.")
                .defineInRange("engineOffParticleIntervalTicks", 10, 1, 200);

        ENGINE_OFF_PARTICLE_COUNT = builder
                .comment("How many particles to spawn each interval.")
                .defineInRange("engineOffParticleCount", 6, 0, 100);

        builder.pop();
        SPEC = builder.build();
    }

    public enum CdgStressMode {
        VANILLA,
        CONSTANT,
        SCALED;
    }
}