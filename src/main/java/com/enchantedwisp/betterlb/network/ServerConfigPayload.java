package com.enchantedwisp.betterlb.network;

import com.enchantedwisp.betterlb.BetterLocatorBarCommon;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record ServerConfigPayload(String json) implements CustomPacketPayload {
    public static final Type<ServerConfigPayload> TYPE =
        new Type<>(Identifier.fromNamespaceAndPath(BetterLocatorBarCommon.MOD_ID, "server_config"));
    public static final StreamCodec<RegistryFriendlyByteBuf, ServerConfigPayload> CODEC =
        StreamCodec.composite(ByteBufCodecs.STRING_UTF8, ServerConfigPayload::json, ServerConfigPayload::new);

    @Override
    public Type<ServerConfigPayload> type() {
        return TYPE;
    }
}
