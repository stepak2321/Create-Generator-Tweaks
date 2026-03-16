package net.stepak2321.creategeneratortweaks.client;

import net.minecraft.world.item.Item;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.stepak2321.creategeneratortweaks.AnalogRedstoneCDG;
import net.stepak2321.creategeneratortweaks.content.ModItems;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.function.Supplier;

@EventBusSubscriber(modid = AnalogRedstoneCDG.MODID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public final class CuriosCompatClient {
    private CuriosCompatClient() {
    }

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(CuriosCompatClient::tryRegisterExpertGogglesCuriosRenderer);
    }

    private static void tryRegisterExpertGogglesCuriosRenderer() {
        // If Curios isn't installed, do nothing.
        try {
            Class<?> curiosRegistry = Class.forName("top.theillusivec4.curios.api.client.CuriosRendererRegistry");
            Item item = ModItems.EXPERT_GOGGLES.get();

            // Build the same renderer Create uses for its own goggles, but without hard-linking Curios types.
            Class<?> minecraftClass = Class.forName("net.minecraft.client.Minecraft");
            Object mc = minecraftClass.getMethod("getInstance").invoke(null);
            if (mc == null) {
                return;
            }

            Object entityModels = minecraftClass.getMethod("getEntityModels").invoke(mc);
            if (entityModels == null) {
                return;
            }

            Class<?> rendererClass = Class.forName("com.simibubi.create.compat.curios.GogglesCurioRenderer");
            Field layerField = rendererClass.getField("LAYER");
            Object layerLocation = layerField.get(null);
            if (layerLocation == null) {
                return;
            }

            Method bakeLayer = entityModels.getClass().getMethod("bakeLayer", layerLocation.getClass());
            Object modelPart = bakeLayer.invoke(entityModels, layerLocation);
            if (modelPart == null) {
                return;
            }

            Class<?> modelPartClass = Class.forName("net.minecraft.client.model.geom.ModelPart");
            Constructor<?> ctor = rendererClass.getConstructor(modelPartClass);

            Supplier<Object> supplier = () -> {
                try {
                    return ctor.newInstance(modelPart);
                } catch (Throwable ignored) {
                    return null;
                }
            };

            Method register = curiosRegistry.getMethod("register", Item.class, Supplier.class);
            register.invoke(null, item, supplier);
        } catch (Throwable ignored) {
            // Curios missing or API changed
        }
    }
}