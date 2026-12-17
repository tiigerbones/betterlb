package com.enchantedwisp.betterlb.client.core.waypoint.icon;

import com.enchantedwisp.betterlb.BetterLocatorBarCommon;
import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.resources.model.EquipmentClientInfo;
import net.minecraft.client.resources.model.EquipmentClientInfo.LayerType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.entity.animal.feline.Cat;
import net.minecraft.world.entity.animal.happyghast.HappyGhast;
import net.minecraft.world.entity.animal.nautilus.AbstractNautilus;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Equipment layers are shared across entities. Only the dye and collar change per marker. */
public final class HeadEquipment {
    private record Layer(Identifier texture, Optional<EquipmentClientInfo.Dyeable> dyeable) {}

    private enum Overlay {
        HELMET(LayerType.HUMANOID, "player_helmet"),
        WOLF(LayerType.WOLF_BODY, "wolf"),
        HORSE(LayerType.HORSE_BODY, "horse"),
        NAUTILUS(LayerType.NAUTILUS_BODY, "nautilus"),
        HARNESS(LayerType.HAPPY_GHAST_BODY, "happy_ghast_harness"),
        HARNESS_RIDDEN(LayerType.HAPPY_GHAST_BODY, "happy_ghast_harness_ridden");

        final LayerType type;
        final String model;

        Overlay(LayerType type, String model) {
            this.type = type;
            this.model = model;
        }
    }

    private static final Map<Identifier, Map<Overlay, List<Layer>>> ARMOR = new HashMap<>();

    private final List<Layer> layers;
    private final Integer dye;
    private final int collar;

    private HeadEquipment(List<Layer> layers, Integer dye, int collar) {
        this.layers = layers;
        this.dye = dye;
        this.collar = collar;
    }

    static void reload(ResourceManager resources, Map<String, MobHeads.Model> models) {
        ARMOR.clear();
        var files = FileToIdConverter.json("equipment");
        files.listMatchingResources(resources).forEach((file, resource) -> {
            try (var reader = resource.openAsReader()) {
                var info = EquipmentClientInfo.CODEC.parse(JsonOps.INSTANCE, JsonParser.parseReader(reader)).getOrThrow();
                Map<Overlay, List<Layer>> armor = new EnumMap<>(Overlay.class);
                for (Overlay overlay : Overlay.values()) {
                    var model = models.get(overlay.model);
                    if (model == null || info.getLayers(overlay.type).isEmpty()) continue;
                    List<Layer> layers = new ArrayList<>();
                    for (var layer : info.getLayers(overlay.type)) {
                        Identifier texture = MobHeads.bakeEquipment(model, layer.getTextureLocation(overlay.type));
                        if (texture != null) layers.add(new Layer(texture, layer.dyeable()));
                    }
                    if (!layers.isEmpty()) armor.put(overlay, List.copyOf(layers));
                }
                if (!armor.isEmpty()) ARMOR.put(files.fileToId(file), armor);
            } catch (Exception e) {
                BetterLocatorBarCommon.LOGGER.warn("Skipping portrait equipment {}: {}", file, e.getMessage());
            }
        });
    }

    public static HeadEquipment helmet(Player player) {
        return equipped(player.getItemBySlot(EquipmentSlot.HEAD), Overlay.HELMET, 0);
    }

    public static HeadEquipment pet(Mob mob, boolean collars, boolean armor) {
        int collar = 0;
        if (collars) {
            if (mob instanceof Wolf wolf) collar = collarColor(wolf.getCollarColor());
            else if (mob instanceof Cat cat) collar = collarColor(cat.getCollarColor());
        }
        if (armor && !mob.isBaby()) {
            Overlay type = switch (mob) {
                case Wolf wolf -> Overlay.WOLF;
                case AbstractHorse horse -> Overlay.HORSE;
                case AbstractNautilus nautilus -> Overlay.NAUTILUS;
                case HappyGhast ghast -> ghast.isVehicle() ? Overlay.HARNESS_RIDDEN : Overlay.HARNESS;
                default -> null;
            };
            if (type != null) return equipped(mob.getItemBySlot(EquipmentSlot.BODY), type, collar);
        }
        return collar == 0 ? null : new HeadEquipment(List.of(), null, collar);
    }

    private static int collarColor(DyeColor color) {
        //? if >=26.4 {
        return 0xFF000000 | net.minecraft.util.CommonColors.TEXTURE_TINT_COLORS.pick(color);
        //?} else {
        /*return 0xFF000000 | color.getTextureDiffuseColor();
        *///?}
    }

    private static HeadEquipment equipped(ItemStack stack, Overlay type, int collar) {
        var equipment = stack.get(DataComponents.EQUIPPABLE);
        if (equipment != null && equipment.assetId().isPresent()) {
            var armor = ARMOR.get(equipment.assetId().get().identifier());
            if (armor != null && armor.containsKey(type)) {
                var dye = stack.get(DataComponents.DYED_COLOR);
                return new HeadEquipment(armor.get(type), dye == null ? null : dye.rgb(), collar);
            }
        }
        return collar == 0 ? null : new HeadEquipment(List.of(), null, collar);
    }

    public void draw(GuiGraphicsExtractor graphics, int x, int y, int size, int alpha) {
        for (Layer layer : layers) {
            int color = 0xFFFFFF;
            if (layer.dyeable().isPresent()) {
                var fallback = layer.dyeable().get().colorWhenUndyed();
                if (dye == null && fallback.isEmpty()) continue;
                color = dye != null ? dye : fallback.get();
            }
            WaypointIcons.drawTinted(graphics, layer.texture(), x, y, size, (alpha << 24) | (color & 0xFFFFFF));
        }
        // The neck is outside the face crop. Use the spare row between the chin and elevation arrow.
        if (collar != 0) {
            int inset = Math.max(1, size / 4);
            graphics.fill(x + inset, y + size, x + size - inset, y + size + 1, (alpha << 24) | (collar & 0xFFFFFF));
        }
    }
}
