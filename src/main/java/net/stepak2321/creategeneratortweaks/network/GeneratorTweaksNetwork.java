package net.stepak2321.creategeneratortweaks.network;

import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

public final class GeneratorTweaksNetwork {
    private static final String VERSION = "1";

    private GeneratorTweaksNetwork() {
    }

    public static void registerPayloadHandlers(RegisterPayloadHandlersEvent event) {
        event.registrar(VERSION)
                .playToClient(ServerConfigSyncPayload.TYPE, ServerConfigSyncPayload.STREAM_CODEC, ServerConfigSyncPayload::handle);
    }
}