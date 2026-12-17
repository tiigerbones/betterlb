package com.enchantedwisp.betterlb.network;

import com.enchantedwisp.betterlb.BetterLocatorBarCommon;
import net.minecraft.resources.Identifier;
//? if >=1.20.5 {
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
//?} else {
/*import net.minecraft.network.FriendlyByteBuf;
*///?}
//? if fabric && <1.20.5 {
/*import net.fabricmc.fabric.api.networking.v1.FabricPacket;
import net.fabricmc.fabric.api.networking.v1.PacketType;
*///?}

//? if >=1.20.5 {
public record ServerConfigPayload(String json) implements CustomPacketPayload {
    public static final Type<ServerConfigPayload> TYPE =
        new Type<>(Identifier.fromNamespaceAndPath(BetterLocatorBarCommon.MOD_ID, "server_config"));
    public static final StreamCodec<RegistryFriendlyByteBuf, ServerConfigPayload> CODEC =
        StreamCodec.composite(ByteBufCodecs.STRING_UTF8, ServerConfigPayload::json, ServerConfigPayload::new);

    @Override
    public Type<ServerConfigPayload> type() {
        return TYPE;
    }
//?} else if fabric {
/*public record ServerConfigPayload(String json) implements FabricPacket {
    public static final PacketType<ServerConfigPayload> TYPE = PacketType.create(
        Identifier.fromNamespaceAndPath(BetterLocatorBarCommon.MOD_ID, "server_config"), ServerConfigPayload::new);

    @Override
    public PacketType<ServerConfigPayload> getType() {
        return TYPE;
    }
*///?} else if forge {
/*public record ServerConfigPayload(String json) {
    public static final Identifier CHANNEL_ID = Identifier.fromNamespaceAndPath(BetterLocatorBarCommon.MOD_ID, "main");
*///?}
    //? if <1.20.5 {
    /*public ServerConfigPayload(FriendlyByteBuf buffer) {
        this(buffer.readUtf());
    }

    public void write(FriendlyByteBuf buffer) {
        buffer.writeUtf(json);
    }
    *///?}
}
