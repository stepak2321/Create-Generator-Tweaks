package net.stepak2321.creategeneratortweaks;

import com.simibubi.create.content.equipment.goggles.GogglesItem;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig.Type;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.stepak2321.creategeneratortweaks.config.GeneratorTweaksClientConfig;
import net.stepak2321.creategeneratortweaks.config.GeneratorTweaksServerConfig;
import net.stepak2321.creategeneratortweaks.content.ModCreativeTabs;
import net.stepak2321.creategeneratortweaks.content.ModItems;
import net.stepak2321.creategeneratortweaks.network.GeneratorTweaksNetwork;
import net.stepak2321.creategeneratortweaks.util.ExpertGoggles;

@Mod("creategeneratortweaks")
public final class AnalogRedstoneCDG {
    public static final String MODID = "creategeneratortweaks";

    public AnalogRedstoneCDG(ModContainer var1) {
        var1.registerConfig(Type.CLIENT, GeneratorTweaksClientConfig.SPEC);
        var1.registerConfig(Type.SERVER, GeneratorTweaksServerConfig.SPEC);
        var1.getEventBus().addListener(GeneratorTweaksNetwork::registerPayloadHandlers);
        var1.getEventBus().addListener(this::commonSetup);
        ModItems.register(var1.getEventBus());
        ModCreativeTabs.register(var1.getEventBus());
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            // Ensure Create treats Expert Goggles as "goggles" for overlays/rendering.
            GogglesItem.addIsWearingPredicate(ExpertGoggles::isWearing);
        });
    }
}