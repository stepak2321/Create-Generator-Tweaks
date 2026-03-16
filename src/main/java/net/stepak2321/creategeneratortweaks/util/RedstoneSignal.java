package net.stepak2321.creategeneratortweaks.util;

import java.lang.reflect.Method;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

public final class RedstoneSignal {
    public static final String INDENT = "  ";
    private static volatile Method CACHED_VALID_FS;

    private RedstoneSignal() {
    }

    public static int tryGetAnalogPowerForBlockEntity(Object var0) {
        if (!(var0 instanceof BlockEntity var1)) {
            return 0;
        } else {
            Level var2 = var1.getLevel();
            return var2 == null ? 0 : clamp0to15(var2.getBestNeighborSignal(var1.getBlockPos()));
        }
    }

    public static float factor01(int var0) {
        return (float)clamp0to15(var0) / 15.0F;
    }

    public static boolean hasNeighborSignalSource(Object var0) {
        if (!(var0 instanceof BlockEntity be)) {
            return false;
        }

        Level level = be.getLevel();
        if (level == null) {
            return false;
        }

        BlockPos pos = be.getBlockPos();
        for (Direction dir : Direction.values()) {
            if (level.getBlockState(pos.relative(dir)).isSignalSource()) {
                return true;
            }
        }

        return false;
    }

    public static boolean tryIsEngineEnabledWithAnalogRedstone(Object var0) {
        int var1 = tryGetAnalogPowerForBlockEntity(var0);
        if (var1 <= 0) {
            if (hasNeighborSignalSource(var0)) {
                return false;
            }
            Boolean enabled = tryInvokeBoolean(var0, "enabled");
            return enabled == null ? true : enabled;
        } else {
            Boolean var2 = tryInvokeValidFS(var0);
            return var2 == null ? true : var2;
        }
    }

    public static Boolean tryInvokeBoolean(Object var0, String var1) {
        if (var0 != null && var1 != null) {
            try {
                Method var2;
                try {
                    var2 = var0.getClass().getMethod(var1);
                } catch (NoSuchMethodException var5) {
                    var2 = var0.getClass().getDeclaredMethod(var1);
                    var2.setAccessible(true);
                }

                Object var3 = var2.invoke(var0);
                Boolean var10000;
                if (var3 instanceof Boolean) {
                    Boolean var4 = (Boolean)var3;
                    var10000 = var4;
                } else {
                    var10000 = null;
                }

                return var10000;
            } catch (Throwable var6) {
                return null;
            }
        } else {
            return null;
        }
    }

    public static Float tryInvokeFloat(Object var0, String var1) {
        if (var0 != null && var1 != null) {
            try {
                Method var2;
                try {
                    var2 = var0.getClass().getMethod(var1);
                } catch (NoSuchMethodException var5) {
                    var2 = var0.getClass().getDeclaredMethod(var1);
                    var2.setAccessible(true);
                }

                Object var3 = var2.invoke(var0);
                if (var3 instanceof Number) {
                    Number var4 = (Number)var3;
                    return var4.floatValue();
                } else {
                    return null;
                }
            } catch (Throwable var6) {
                return null;
            }
        } else {
            return null;
        }
    }

    private static Boolean tryInvokeValidFS(Object var0) {
        if (var0 == null) {
            return null;
        } else {
            try {
                Method var1 = CACHED_VALID_FS;
                if (var1 == null || !var1.getDeclaringClass().isAssignableFrom(var0.getClass())) {
                    var1 = var0.getClass().getMethod("validFS");
                    if (var1.getReturnType() != Boolean.TYPE) {
                        return null;
                    }

                    CACHED_VALID_FS = var1;
                }

                Object var2 = var1.invoke(var0);
                return var2 instanceof Boolean ? (Boolean)var2 : null;
            } catch (Throwable var3) {
                return null;
            }
        }
    }

    private static int clamp0to15(int var0) {
        if (var0 < 0) {
            return 0;
        } else {
            return var0 > 15 ? 15 : var0;
        }
    }
}


