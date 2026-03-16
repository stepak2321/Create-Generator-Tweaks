package net.stepak2321.creategeneratortweaks.network;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.stepak2321.creategeneratortweaks.AnalogRedstoneCDG;
import net.stepak2321.creategeneratortweaks.config.SyncedServerConfig;

@EventBusSubscriber(modid = AnalogRedstoneCDG.MODID, value = Dist.CLIENT)
public final class ClientConfigSyncEvents {
    private ClientConfigSyncEvents() {
    }

    @SubscribeEvent
    public static void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        SyncedServerConfig.reset();
    }
}