package com.enchantedwisp.betterlb.network;

//? if <1.21.11 {
/*import com.enchantedwisp.betterlb.BetterLocatorBarCommon;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.Identifier;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
*///?}
//? if fabric && <1.21.11 {
/*import net.fabricmc.fabric.api.networking.v1.FabricPacket;
import net.fabricmc.fabric.api.networking.v1.PacketType;

public record PlayerMarkersPayload(Identifier dimension, List<Entry> entries) implements FabricPacket {
    public static final PacketType<PlayerMarkersPayload> TYPE = PacketType.create(
        Identifier.fromNamespaceAndPath(BetterLocatorBarCommon.MOD_ID, "player_markers"), PlayerMarkersPayload::new);

    @Override
    public PacketType<PlayerMarkersPayload> getType() {
        return TYPE;
    }
*///?} else if forge {
/*public record PlayerMarkersPayload(Identifier dimension, List<Entry> entries) {
    public static final Identifier CHANNEL_ID = Identifier.fromNamespaceAndPath(BetterLocatorBarCommon.MOD_ID, "player_markers");
*///?}
    //? if <1.21.11 {
    /*// A full replacement snapshot. Bearing is Minecraft yaw in hundredths of a degree.
    public record Entry(UUID id, short bearing, float distance, byte elevation) {}

    static final int MAX_ENTRIES = 32768; // 23 bytes per entry, below the play packet limit.

    public PlayerMarkersPayload(FriendlyByteBuf buffer) {
        this(buffer.readResourceLocation(), readEntries(buffer));
    }

    private static List<Entry> readEntries(FriendlyByteBuf buffer) {
        int count = buffer.readVarInt();
        if (count < 0 || count > MAX_ENTRIES || count > buffer.readableBytes() / 23) {
            throw new IllegalArgumentException("Invalid player marker count");
        }
        List<Entry> entries = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            var entry = new Entry(buffer.readUUID(), buffer.readShort(), buffer.readFloat(), buffer.readByte());
            if (Float.isFinite(entry.distance()) && entry.distance() >= 0) entries.add(entry);
        }
        return entries;
    }

    public void write(FriendlyByteBuf buffer) {
        buffer.writeResourceLocation(dimension);
        buffer.writeVarInt(entries.size());
        for (var entry : entries) {
            buffer.writeUUID(entry.id());
            buffer.writeShort(entry.bearing());
            buffer.writeFloat(entry.distance());
            buffer.writeByte(entry.elevation());
        }
    }
}
*///?}
