package net.stepak2321.creategeneratortweaks.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.stepak2321.creategeneratortweaks.AnalogRedstoneCDG;
import net.stepak2321.creategeneratortweaks.util.ExpertGoggles;

import java.lang.reflect.Field;

@EventBusSubscriber(modid = AnalogRedstoneCDG.MODID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.GAME)
public final class ExpertGogglesGammaClient {
    // Vanilla slider max is 1.0, but we want a fullbright-like effect.
    private static final double TARGET_GAMMA = 16.0D;

    private static boolean applied;
    private static Double previousGamma;

    private ExpertGogglesGammaClient() {
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc == null || mc.options == null) {
            return;
        }

        OptionInstance<Double> gamma;
        try {
            gamma = mc.options.gamma();
        } catch (Throwable ignored) {
            return;
        }

        boolean wearing = mc.player != null && ExpertGoggles.isWearing(mc.player);

        if (!wearing) {
            if (applied && previousGamma != null) {
                setOptionValueUnchecked(gamma, previousGamma);
            }
            applied = false;
            previousGamma = null;
            return;
        }

        double current = safeGet(gamma);
        if (!applied) {
            previousGamma = current;
            applied = true;
        }

        if (Double.compare(current, TARGET_GAMMA) != 0) {
            setOptionValueUnchecked(gamma, TARGET_GAMMA);
        }
    }

    private static double safeGet(OptionInstance<Double> gamma) {
        try {
            Double v = gamma.get();
            return v == null ? 0.0D : v;
        } catch (Throwable ignored) {
            return 0.0D;
        }
    }

    /**
     * Tries normal set() first; if that clamps, force-set the underlying stored value via reflection.
     */
    private static void setOptionValueUnchecked(OptionInstance<Double> option, double value) {
        Double before = null;
        try {
            before = option.get();
        } catch (Throwable ignored) {
        }

        try {
            option.set(value);
        } catch (Throwable ignored) {
        }

        try {
            Double after = option.get();
            if (after != null && Double.compare(after, value) == 0) {
                return;
            }
        } catch (Throwable ignored) {
        }

        // If OptionInstance#set clamps to [0,1], bypass it.
        forceReplaceStoredValue(option, before, value);
    }

    private static void forceReplaceStoredValue(Object optionInstance, Object expectedOld, Object newValue) {
        if (optionInstance == null) {
            return;
        }

        try {
            Field[] fields = optionInstance.getClass().getDeclaredFields();
            for (Field f : fields) {
                f.setAccessible(true);
                Object v = f.get(optionInstance);
                if (expectedOld != null && expectedOld.equals(v)) {
                    f.set(optionInstance, newValue);
                    return;
                }
            }

            // Fallback: if we couldn't match, replace first Double field.
            for (Field f : fields) {
                f.setAccessible(true);
                Object v = f.get(optionInstance);
                if (v instanceof Double || f.getType() == Double.class) {
                    f.set(optionInstance, newValue);
                    return;
                }
            }
        } catch (Throwable ignored) {
        }
    }
}