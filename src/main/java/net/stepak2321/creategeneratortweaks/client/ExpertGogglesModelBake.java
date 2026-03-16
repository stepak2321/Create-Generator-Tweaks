package net.stepak2321.creategeneratortweaks.client;

import com.simibubi.create.content.equipment.goggles.GogglesModel;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.stepak2321.creategeneratortweaks.AnalogRedstoneCDG;

import java.util.Map;

@EventBusSubscriber(modid = AnalogRedstoneCDG.MODID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public final class ExpertGogglesModelBake {
    private ExpertGogglesModelBake() {
    }

    @SubscribeEvent
    public static void onModifyBakingResult(ModelEvent.ModifyBakingResult event) {
        Map<ModelResourceLocation, BakedModel> models = event.getModels();

        ModelResourceLocation target = null;
        BakedModel original = null;

        for (Map.Entry<ModelResourceLocation, BakedModel> entry : models.entrySet()) {
            String id = String.valueOf(entry.getKey());
            if (id.contains(AnalogRedstoneCDG.MODID + ":expert_goggles") && id.contains("#inventory")) {
                target = entry.getKey();
                original = entry.getValue();
                break;
            }
        }

        if (target != null && original != null) {
            models.put(target, new GogglesModel(original));
        }
    }
}