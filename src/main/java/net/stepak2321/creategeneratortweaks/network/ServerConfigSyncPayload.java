package net.stepak2321.creategeneratortweaks.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.stepak2321.creategeneratortweaks.AnalogRedstoneCDG;
import net.stepak2321.creategeneratortweaks.config.GeneratorTweaksServerConfig;
import net.stepak2321.creategeneratortweaks.config.SyncedServerConfig;

public record ServerConfigSyncPayload(boolean analogRedstoneForCdgEngines,
                                    GeneratorTweaksServerConfig.CdgStressMode cdgEngineStressMode) implements CustomPacketPayload {
    public static final Type<ServerConfigSyncPayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(AnalogRedstoneCDG.MODID, "server_config_sync"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ServerConfigSyncPayload> STREAM_CODEC = new StreamCodec<>() {
        @Override
        public ServerConfigSyncPayload decode(RegistryFriendlyByteBuf buf) {
            boolean analog = buf.readBoolean();
            GeneratorTweaksServerConfig.CdgStressMode mode = buf.readEnum(GeneratorTweaksServerConfig.CdgStressMode.class);
            return new ServerConfigSyncPayload(analog, mode);
        }

        @Override
        public void encode(RegistryFriendlyByteBuf buf, ServerConfigSyncPayload payload) {
            buf.writeBoolean(payload.analogRedstoneForCdgEngines());
            buf.writeEnum(payload.cdgEngineStressMode());
        }
    };

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(ServerConfigSyncPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> SyncedServerConfig.applyFromServer(payload.analogRedstoneForCdgEngines(), payload.cdgEngineStressMode()));
    }
}