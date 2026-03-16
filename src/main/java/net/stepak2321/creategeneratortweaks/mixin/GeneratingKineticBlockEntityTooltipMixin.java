package net.stepak2321.creategeneratortweaks.mixin;

import net.stepak2321.creategeneratortweaks.config.GeneratorTweaksClientConfig;
import net.stepak2321.creategeneratortweaks.util.RedstoneSignal;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(
        targets = {"com.simibubi.create.content.kinetics.base.GeneratingKineticBlockEntity"}
)
public abstract class GeneratingKineticBlockEntityTooltipMixin {
    @Inject(
            method = {"addToGoggleTooltip"},
            at = {@At("TAIL")}
    )
    private void appendSpeed(List<Component> var1, boolean var2, CallbackInfoReturnable<Boolean> var3) {
        if ((Boolean)GeneratorTweaksClientConfig.ENABLE_GENERATOR_GOGGLE_SPEED_LINES.get()) {
            if (Boolean.TRUE.equals(var3.getReturnValue())) {
                Float var4 = RedstoneSignal.tryInvokeFloat(this, "getSpeed");
                Float var5 = RedstoneSignal.tryInvokeFloat(this, "getGeneratedSpeed");
                if (var4 != null || var5 != null) {
                    if (var4 != null && var5 != null && Math.abs(var4 - var5) < 0.05F) {
                        MutableComponent var8 = Component.literal("  ").append(Component.literal("Speed: ").withStyle(ChatFormatting.DARK_GRAY)).append(Component.literal(String.format("%.1f rpm", var4)).withStyle(ChatFormatting.AQUA));
                        var1.add(var8);
                    } else {
                        if (var4 != null) {
                            MutableComponent var6 = Component.literal("  ").append(Component.literal("Current Speed: ").withStyle(ChatFormatting.DARK_GRAY)).append(Component.literal(String.format("%.1f rpm", var4)).withStyle(ChatFormatting.AQUA));
                            var1.add(var6);
                        }

                        if (var5 != null) {
                            MutableComponent var7 = Component.literal("  ").append(Component.literal("Generated Speed: ").withStyle(ChatFormatting.DARK_GRAY)).append(Component.literal(String.format("%.1f rpm", var5)).withStyle(ChatFormatting.BLUE));
                            var1.add(var7);
                        }

                    }
                }
            }
        }
    }
}

