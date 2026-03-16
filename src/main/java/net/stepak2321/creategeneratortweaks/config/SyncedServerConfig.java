package net.stepak2321.creategeneratortweaks.config;

import net.neoforged.fml.loading.FMLEnvironment;

public final class SyncedServerConfig {
    private static volatile boolean synced;
    private static volatile boolean analogRedstoneForCdgEngines = true;
    private static volatile GeneratorTweaksServerConfig.CdgStressMode cdgEngineStressMode = GeneratorTweaksServerConfig.CdgStressMode.CONSTANT;

    private SyncedServerConfig() {
    }

    public static boolean isSynced() {
        return synced;
    }

    public static boolean analogRedstoneForCdgEngines() {
        if (synced && FMLEnvironment.dist.isClient()) {
            return analogRedstoneForCdgEngines;
        }

        try {
            return GeneratorTweaksServerConfig.ENABLE_REDSTONE_ENGINE_SPEED_CONTROL_FOR_CDG.get();
        } catch (RuntimeException ignored) {
            return analogRedstoneForCdgEngines;
        }
    }

    public static GeneratorTweaksServerConfig.CdgStressMode cdgEngineStressMode() {
        if (synced && FMLEnvironment.dist.isClient()) {
            return cdgEngineStressMode;
        }

        try {
            return GeneratorTweaksServerConfig.CDG_ENGINE_STRESS_MODE.get();
        } catch (RuntimeException ignored) {
            return cdgEngineStressMode;
        }
    }

    public static void applyFromServer(boolean analogEnabled, GeneratorTweaksServerConfig.CdgStressMode stressMode) {
        analogRedstoneForCdgEngines = analogEnabled;
        cdgEngineStressMode = stressMode == null ? GeneratorTweaksServerConfig.CdgStressMode.CONSTANT : stressMode;
        synced = true;
    }

    public static void reset() {
        synced = false;
        analogRedstoneForCdgEngines = true;
        cdgEngineStressMode = GeneratorTweaksServerConfig.CdgStressMode.CONSTANT;
    }
}