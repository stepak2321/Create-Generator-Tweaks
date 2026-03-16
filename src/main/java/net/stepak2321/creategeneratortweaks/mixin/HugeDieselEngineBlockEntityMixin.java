package net.stepak2321.creategeneratortweaks.mixin;

import net.stepak2321.creategeneratortweaks.config.GeneratorTweaksClientConfig;
import net.stepak2321.creategeneratortweaks.config.GeneratorTweaksServerConfig;
import net.stepak2321.creategeneratortweaks.config.GeneratorTweaksServerConfig.CdgStressMode;
import net.stepak2321.creategeneratortweaks.config.SyncedServerConfig;
import net.stepak2321.creategeneratortweaks.util.RedstoneSignal;
import net.stepak2321.creategeneratortweaks.util.ExpertGoggles;
import java.lang.reflect.Method;
import java.util.List;

import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.joml.Vector3f;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(
        targets = {"com.jesz.createdieselgenerators.content.diesel_engine.huge.HugeDieselEngineBlockEntity"}
)
public abstract class HugeDieselEngineBlockEntityMixin {

    private static volatile Method CACHED_UPGRADE_GET_SPEED;
    private static volatile Method CACHED_UPGRADE_GET_CAPACITY;

    @Redirect(
            method = {"tick", "tickClient", "addToGoggleTooltip"},
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/jesz/createdieselgenerators/content/diesel_engine/huge/HugeDieselEngineBlockEntity;enabled()Z"
            )
    )
    private boolean redirectEnabled(@Coerce Object var1) {
        if (!SyncedServerConfig.analogRedstoneForCdgEngines()) {
            Boolean enabled = RedstoneSignal.tryInvokeBoolean(var1, "enabled");
            return enabled == null ? true : enabled;
        }

        int signal = getHugeEngineAnalogSignal(var1);
        if (signal <= 0) {
            if (hasHugeEngineNeighborSignalSource(var1)) {
                return false;
            }
            Boolean enabled = RedstoneSignal.tryInvokeBoolean(var1, "enabled");
            return enabled == null ? true : enabled;
        }
        Boolean validFS = RedstoneSignal.tryInvokeBoolean(var1, "validFS");
        return validFS == null ? true : validFS;
    }

    @Redirect(
            method = {"tickClient"},
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/jesz/createdieselgenerators/content/diesel_engine/huge/HugeDieselEngineBlockEntity;getFuelSoundPitch()F"
            )
    )
    private float redirectFuelSoundPitch(@Coerce Object self) {
        Float base = RedstoneSignal.tryInvokeFloat(self, "getFuelSoundPitch");
        if (base == null) {
            return 0.0F;
        }

        if (!SyncedServerConfig.analogRedstoneForCdgEngines()) {
            return base;
        }

        int signal = getHugeEngineAnalogSignal(self);
        float factor;
        if (signal <= 0) {
            factor = hasHugeEngineNeighborSignalSource(self) ? 0.0F : 1.0F;
        } else {
            factor = RedstoneSignal.factor01(signal);
        }

        return base * factor;
    }

    @Redirect(
            method = {"tick", "tickClient"},
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/jesz/createdieselgenerators/content/diesel_engine/huge/PoweredEngineShaftBlockEntity;update(Lnet/minecraft/core/BlockPos;IFF)V"
            )
    )
    private void redirectShaftUpdate(@Coerce Object shaft, BlockPos enginePos, int movementDirection, float capacity, float speed) {
        if (!SyncedServerConfig.analogRedstoneForCdgEngines()) {
            invokeShaftUpdate(shaft, enginePos, movementDirection, capacity, speed);
            return;
        }

        int signal = getHugeEngineAnalogSignal(this);
        float factor = 1.0F;
        if (signal <= 0) {
            factor = hasHugeEngineNeighborSignalSource(this) ? 0.0F : 1.0F;
        } else {
            factor = RedstoneSignal.factor01(signal);
        }

        if (factor <= 0.0F) {
            invokeShaftUpdate(shaft, enginePos, movementDirection, 0.0F, 0.0F);
            return;
        }

        float newSpeed = speed * factor;
        float newCapacity = capacity;
        CdgStressMode stressMode = SyncedServerConfig.cdgEngineStressMode();
        if (stressMode == CdgStressMode.SCALED) {
            newCapacity = capacity * factor;
        } else if (stressMode == CdgStressMode.CONSTANT) {
            newCapacity = capacity;
        }

        invokeShaftUpdate(shaft, enginePos, movementDirection, newCapacity, newSpeed);
    }
    @Inject(
            method = {"addToGoggleTooltip"},
            at = {@At("RETURN")},
            cancellable = true
    )
    private void addExtraGoggleLines(List<Component> var1, boolean var2, CallbackInfoReturnable<Boolean> var3) {
        if (!(Boolean) GeneratorTweaksClientConfig.ENABLE_ENGINE_GOGGLE_LINES.get()) {
            return;
        }

        if (!ExpertGoggles.isWearingLocalPlayer()) {
            return;
        }

        int redstonePower = getHugeEngineAnalogSignal(this);
        MutableComponent powerLine = Component.literal(RedstoneSignal.INDENT)
                .append(Component.literal("Power: ").withStyle(ChatFormatting.DARK_GRAY))
                .append(Component.literal(redstonePower + "/15")
                        .withStyle(redstonePower == 0 ? ChatFormatting.DARK_GRAY : ChatFormatting.RED));
        var1.add(powerLine);

        Float burnRatePerTick = RedstoneSignal.tryInvokeFloat(this, "getFuelBurnRate"); // mB/t
        if (burnRatePerTick != null && burnRatePerTick > 0.0F) {
            float factor = 1.0F;
            if (SyncedServerConfig.analogRedstoneForCdgEngines()) {
                if (redstonePower <= 0) {
                    factor = hasHugeEngineNeighborSignalSource(this) ? 0.0F : 1.0F;
                } else {
                    CdgStressMode stressMode = SyncedServerConfig.cdgEngineStressMode();
                    factor = stressMode == CdgStressMode.CONSTANT ? 1.0F : RedstoneSignal.factor01(redstonePower);
                }
            }

            float fuelPerSecond = burnRatePerTick * 20.0F * factor;
            float fuelPerMinute = fuelPerSecond * 60.0F;

            MutableComponent fuelLine = Component.literal(RedstoneSignal.INDENT)
                    .append(Component.literal("Fuel/s: ").withStyle(ChatFormatting.DARK_GRAY))
                    .append(Component.literal(String.format("%.2f mB", fuelPerSecond)).withStyle(ChatFormatting.AQUA))
                    .append(Component.literal(" | Fuel/min: ").withStyle(ChatFormatting.DARK_GRAY))
                    .append(Component.literal(String.format("%.2f mB", fuelPerMinute)).withStyle(ChatFormatting.AQUA));
            var1.add(fuelLine);
        }

        if (!Boolean.TRUE.equals(var3.getReturnValue())) {
            var3.setReturnValue(true);
        }
    }

    @Redirect(
            method = {"tick"},
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/jesz/createdieselgenerators/content/diesel_engine/huge/HugeDieselEngineBlockEntity;getFuelBurnRate()F"
            )
    )
    private float redirectFuelBurnRate(@Coerce Object var1) {
        Float base = RedstoneSignal.tryInvokeFloat(var1, "getFuelBurnRate");
        if (base == null || base <= 0.0F) {
            return 0.0F;
        }

        if (!SyncedServerConfig.analogRedstoneForCdgEngines()) {
            return base;
        }

        int redstonePower = getHugeEngineAnalogSignal(var1);
        if (redstonePower <= 0) {
            return hasHugeEngineNeighborSignalSource(var1) ? 0.0F : base;
        }
        CdgStressMode stressMode = SyncedServerConfig.cdgEngineStressMode();
        if (stressMode == CdgStressMode.CONSTANT) {
            return base;
        }

        return base * RedstoneSignal.factor01(redstonePower);
    }

    @Redirect(
            method = {"addToGoggleTooltip"},
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/jesz/createdieselgenerators/content/diesel_engine/EngineUpgrades;getSpeed(FLcom/jesz/createdieselgenerators/content/diesel_engine/IEngine;)F"
            )
    )
    private float redirectTooltipUpgradeSpeed(@Coerce Object upgrades, float baseSpeed, @Coerce Object engine) {
        float computed = invokeUpgradeFloat(upgrades, true, baseSpeed, engine);

        if (!SyncedServerConfig.analogRedstoneForCdgEngines()) {
            return computed;
        }

        int signal = getHugeEngineAnalogSignal(engine);
        float factor = 1.0F;
        if (signal <= 0) {
            factor = hasHugeEngineNeighborSignalSource(engine) ? 0.0F : 1.0F;
        } else {
            factor = RedstoneSignal.factor01(signal);
        }
        return computed * factor;
    }

    @Redirect(
            method = {"addToGoggleTooltip"},
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/jesz/createdieselgenerators/content/diesel_engine/EngineUpgrades;getCapacity(FLcom/jesz/createdieselgenerators/content/diesel_engine/IEngine;)F"
            )
    )
    private float redirectTooltipUpgradeCapacity(@Coerce Object upgrades, float baseCapacity, @Coerce Object engine) {
        float computed = invokeUpgradeFloat(upgrades, false, baseCapacity, engine);

        if (!SyncedServerConfig.analogRedstoneForCdgEngines()) {
            return computed;
        }

        CdgStressMode stressMode = SyncedServerConfig.cdgEngineStressMode();
        if (stressMode != CdgStressMode.CONSTANT) {
            return computed;
        }

        int signal = getHugeEngineAnalogSignal(engine);
        float factor = 1.0F;
        if (signal <= 0) {
            factor = hasHugeEngineNeighborSignalSource(engine) ? 0.0F : 1.0F;
        } else {
            factor = RedstoneSignal.factor01(signal);
        }
        return factor <= 0.0F ? 0.0F : (computed / factor);
    }

    private static float invokeUpgradeFloat(Object upgrades, boolean speed, float base, Object engine) {
        if (upgrades == null) {
            return base;
        }

        try {
            Method m = speed ? CACHED_UPGRADE_GET_SPEED : CACHED_UPGRADE_GET_CAPACITY;
            if (m == null || !m.getDeclaringClass().isAssignableFrom(upgrades.getClass())) {
                Class<?> iEngine = Class.forName("com.jesz.createdieselgenerators.content.diesel_engine.IEngine");
                m = upgrades.getClass().getMethod(speed ? "getSpeed" : "getCapacity", Float.TYPE, iEngine);
                if (speed) {
                    CACHED_UPGRADE_GET_SPEED = m;
                } else {
                    CACHED_UPGRADE_GET_CAPACITY = m;
                }
            }

            Object value = m.invoke(upgrades, base, engine);
            return value instanceof Number n ? n.floatValue() : base;
        } catch (Throwable ignored) {
            return base;
        }
    }

    private static void invokeShaftUpdate(Object shaft, BlockPos enginePos, int movementDirection, float capacity, float speed) {
        if (shaft == null) {
            return;
        }

        try {
            Method m = shaft.getClass().getMethod("update", BlockPos.class, Integer.TYPE, Float.TYPE, Float.TYPE);
            m.invoke(shaft, enginePos, movementDirection, capacity, speed);
        } catch (Throwable ignored) {
        }
    }


    private static boolean hasHugeEngineNeighborSignalSource(Object hugeEngine) {
        if (RedstoneSignal.hasNeighborSignalSource(hugeEngine)) {
            return true;
        }
        Object shaft = tryInvokeObject(hugeEngine, "getShaft");
        return RedstoneSignal.hasNeighborSignalSource(shaft);
    }

    private static int getHugeEngineAnalogSignal(Object hugeEngine) {
        int max = RedstoneSignal.tryGetAnalogPowerForBlockEntity(hugeEngine);
        Object shaft = tryInvokeObject(hugeEngine, "getShaft");
        int shaftSignal = RedstoneSignal.tryGetAnalogPowerForBlockEntity(shaft);
        return Math.max(max, shaftSignal);
    }

    private static Object tryInvokeObject(Object target, String methodName) {
        if (target == null || methodName == null) {
            return null;
        }

        try {
            Method m;
            try {
                m = target.getClass().getMethod(methodName);
            } catch (NoSuchMethodException e) {
                m = target.getClass().getDeclaredMethod(methodName);
                m.setAccessible(true);
            }
            return m.invoke(target);
        } catch (Throwable ignored) {
            return null;
        }
    }
    private static final DustParticleOptions OFF_PARTICLE = new DustParticleOptions(new Vector3f(1.0F, 0.0F, 0.0F), 1.0F);

    @Inject(
            method = {"tick"},
            at = {@At("TAIL")}
    )
    private void spawnOffParticles(CallbackInfo ci) {
        if (!SyncedServerConfig.analogRedstoneForCdgEngines()) {
            return;
        }

        BlockEntity be = (BlockEntity) (Object) this;
        Level level = be.getLevel();
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }

        if (!((Boolean) GeneratorTweaksServerConfig.ENABLE_ENGINE_OFF_PARTICLES.get())) {
            return;
        }

        int redstonePower = getHugeEngineAnalogSignal(this);
        if (redstonePower > 0 || !hasHugeEngineNeighborSignalSource(this)) {
            return;
        }

        int interval = GeneratorTweaksServerConfig.ENGINE_OFF_PARTICLE_INTERVAL_TICKS.get();
        int count = GeneratorTweaksServerConfig.ENGINE_OFF_PARTICLE_COUNT.get();
        if (interval <= 0 || count <= 0) {
            return;
        }

        if (level.getGameTime() % interval != 0) {
            return;
        }

        serverLevel.sendParticles(
                OFF_PARTICLE,
                be.getBlockPos().getX() + 0.5D,
                be.getBlockPos().getY() + 1.0D,
                be.getBlockPos().getZ() + 0.5D,
                count,
                0.3D,
                0.3D,
                0.3D,
                0.0D
        );
    }
}