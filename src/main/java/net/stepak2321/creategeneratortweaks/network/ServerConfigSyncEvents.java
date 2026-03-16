package net.stepak2321.creategeneratortweaks.network;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.minecraft.server.level.ServerPlayer;
import net.stepak2321.creategeneratortweaks.AnalogRedstoneCDG;
import net.stepak2321.creategeneratortweaks.config.GeneratorTweaksServerConfig;

@EventBusSubscriber(modid = AnalogRedstoneCDG.MODID)
public final class ServerConfigSyncEvents {
    private ServerConfigSyncEvents() {
    }

    @SubscribeEvent
    public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            PacketDistributor.sendToPlayer(player, new ServerConfigSyncPayload(
                    (Boolean) GeneratorTweaksServerConfig.ENABLE_REDSTONE_ENGINE_SPEED_CONTROL_FOR_CDG.get(),
                    (GeneratorTweaksServerConfig.CdgStressMode) GeneratorTweaksServerConfig.CDG_ENGINE_STRESS_MODE.get()
            ));
        }
    }
}