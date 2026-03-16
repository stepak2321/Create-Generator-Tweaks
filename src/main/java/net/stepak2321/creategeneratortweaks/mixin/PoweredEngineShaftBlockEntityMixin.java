package net.stepak2321.creategeneratortweaks.mixin;

import org.spongepowered.asm.mixin.Mixin;

@Mixin(targets = "com.jesz.createdieselgenerators.content.diesel_engine.huge.PoweredEngineShaftBlockEntity", remap = false)
public abstract class PoweredEngineShaftBlockEntityMixin {
    // Kept intentionally empty.
    // Huge engine analog redstone scaling is handled in HugeDieselEngineBlockEntityMixin by redirecting shaft.update(...).
}