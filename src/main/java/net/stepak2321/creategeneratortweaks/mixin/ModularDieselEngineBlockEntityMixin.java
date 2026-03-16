package net.stepak2321.creategeneratortweaks.mixin;

import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.stepak2321.creategeneratortweaks.config.GeneratorTweaksClientConfig;
import net.stepak2321.creategeneratortweaks.config.GeneratorTweaksServerConfig;
import net.stepak2321.creategeneratortweaks.config.GeneratorTweaksServerConfig.CdgStressMode;
import net.stepak2321.creategeneratortweaks.config.SyncedServerConfig;
import net.stepak2321.creategeneratortweaks.util.ExpertGoggles;
import net.stepak2321.creategeneratortweaks.util.RedstoneSignal;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(
        targets = {"com.jesz.createdieselgenerators.content.diesel_engine.modular.ModularDieselEngineBlockEntity"}
)
public abstract class ModularDieselEngineBlockEntityMixin {
    @Redirect(
            method = {"getGeneratedSpeed", "calculateAddedStressCapacity", "tick", "tickClient"},
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/jesz/createdieselgenerators/content/diesel_engine/modular/ModularDieselEngineBlockEntity;enabled()Z"
            )
    )
    private boolean redirectEnabled(@Coerce Object self) {
        if (!SyncedServerConfig.analogRedstoneForCdgEngines()) {
            Boolean enabled = RedstoneSignal.tryInvokeBoolean(self, "enabled");
            return enabled == null ? true : enabled;
        }
        return RedstoneSignal.tryIsEngineEnabledWithAnalogRedstone(self);
    }

    @Redirect(
            method = {"tickClient"},
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/jesz/createdieselgenerators/content/diesel_engine/modular/ModularDieselEngineBlockEntity;getFuelSoundPitch()F"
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

        int redstonePower = RedstoneSignal.tryGetAnalogPowerForBlockEntity(self);
        float factor;
        if (redstonePower <= 0) {
            factor = RedstoneSignal.hasNeighborSignalSource(self) ? 0.0F : 1.0F;
        } else {
            factor = RedstoneSignal.factor01(redstonePower);
        }

        return base * factor;
    }

    @Inject(
            method = {"getGeneratedSpeed"},
            at = {@At("RETURN")},
            cancellable = true
    )
    private void scaleGeneratedSpeed(CallbackInfoReturnable<Float> cir) {
        if (!SyncedServerConfig.analogRedstoneForCdgEngines()) {
            return;
        }

        int redstonePower = RedstoneSignal.tryGetAnalogPowerForBlockEntity(this);
        float factor;
        if (redstonePower <= 0) {
            factor = RedstoneSignal.hasNeighborSignalSource(this) ? 0.0F : 1.0F;
        } else {
            factor = RedstoneSignal.factor01(redstonePower);
        }

        Float base = cir.getReturnValue();
        if (base != null) {
            cir.setReturnValue(base * factor);
        }
    }

    @Inject(
            method = {"calculateAddedStressCapacity"},
            at = {@At("RETURN")},
            cancellable = true
    )
    private void adjustStressCapacity(CallbackInfoReturnable<Float> cir) {
        if (!SyncedServerConfig.analogRedstoneForCdgEngines()) {
            return;
        }

        CdgStressMode stressMode = SyncedServerConfig.cdgEngineStressMode();
        if (stressMode == null || stressMode == CdgStressMode.VANILLA) {
            return;
        }

        int redstonePower = RedstoneSignal.tryGetAnalogPowerForBlockEntity(this);
        if (redstonePower <= 0) {
            if (RedstoneSignal.hasNeighborSignalSource(this)) {
                cir.setReturnValue(0.0F);
            }
            return;
        }

        float factor = RedstoneSignal.factor01(redstonePower);
        if (factor <= 0.0F) {
            cir.setReturnValue(0.0F);
            return;
        }

        Float base = cir.getReturnValue();
        if (base == null) {
            return;
        }

        if (stressMode == CdgStressMode.CONSTANT) {
            cir.setReturnValue(base / factor);
        } else if (stressMode == CdgStressMode.SCALED) {
            cir.setReturnValue(base * factor);
        }
    }

    @Inject(
            method = {"addToGoggleTooltip"},
            at = {@At("RETURN")},
            cancellable = true
    )
    private void addExtraGoggleLines(List<Component> tooltip, boolean sneaking, CallbackInfoReturnable<Boolean> cir) {
        if (!(Boolean) GeneratorTweaksClientConfig.ENABLE_ENGINE_GOGGLE_LINES.get()) {
            return;
        }

        if (!ExpertGoggles.isWearingLocalPlayer()) {
            return;
        }

        Boolean isController = RedstoneSignal.tryInvokeBoolean(this, "isController");
        if (Boolean.FALSE.equals(isController)) {
            return;
        }

        int redstonePower = RedstoneSignal.tryGetAnalogPowerForBlockEntity(this);
        MutableComponent powerLine = Component.literal(RedstoneSignal.INDENT)
                .append(Component.literal("Power: ").withStyle(ChatFormatting.DARK_GRAY))
                .append(Component.literal(redstonePower + "/15")
                        .withStyle(redstonePower == 0 ? ChatFormatting.DARK_GRAY : ChatFormatting.RED));
        tooltip.add(powerLine);

        Float burnRatePerTick = RedstoneSignal.tryInvokeFloat(this, "getFuelBurnRate"); // mB/t
        if (burnRatePerTick != null && burnRatePerTick > 0.0F) {
            float factor = 1.0F;
            if (SyncedServerConfig.analogRedstoneForCdgEngines()) {
                if (redstonePower <= 0) {
                    factor = RedstoneSignal.hasNeighborSignalSource(this) ? 0.0F : 1.0F;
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
            tooltip.add(fuelLine);
        }

        if (!Boolean.TRUE.equals(cir.getReturnValue())) {
            cir.setReturnValue(true);
        }
    }

    @Redirect(
            method = {"tick"},
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/jesz/createdieselgenerators/content/diesel_engine/modular/ModularDieselEngineBlockEntity;getFuelBurnRate()F"
            )
    )
    private float redirectFuelBurnRate(@Coerce Object self) {
        Float base = RedstoneSignal.tryInvokeFloat(self, "getFuelBurnRate");
        if (base == null || base <= 0.0F) {
            return 0.0F;
        }

        if (!SyncedServerConfig.analogRedstoneForCdgEngines()) {
            return base;
        }

        int redstonePower = RedstoneSignal.tryGetAnalogPowerForBlockEntity(self);
        if (redstonePower <= 0) {
            return RedstoneSignal.hasNeighborSignalSource(self) ? 0.0F : base;
        }

        CdgStressMode stressMode = SyncedServerConfig.cdgEngineStressMode();
        if (stressMode == CdgStressMode.CONSTANT) {
            return base;
        }

        return base * RedstoneSignal.factor01(redstonePower);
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

        int redstonePower = RedstoneSignal.tryGetAnalogPowerForBlockEntity(this);
        if (redstonePower > 0 || !RedstoneSignal.hasNeighborSignalSource(this)) {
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