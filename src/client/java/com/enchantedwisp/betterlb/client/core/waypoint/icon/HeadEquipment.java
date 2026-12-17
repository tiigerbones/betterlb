package com.enchantedwisp.betterlb.client.core.waypoint.icon;

import com.enchantedwisp.betterlb.BetterLocatorBarCommon;
//? if >=1.21.11 {
import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import net.minecraft.client.resources.model.EquipmentClientInfo;
import net.minecraft.client.resources.model.EquipmentClientInfo.LayerType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.FileToIdConverter;
//?} else {
/*import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.DyeableLeatherItem;
import net.minecraft.world.item.HorseArmorItem;
import net.minecraft.world.item.Item;
*///?}
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
//? if >=1.21.11 {
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.entity.animal.feline.Cat;
import net.minecraft.world.entity.animal.happyghast.HappyGhast;
import net.minecraft.world.entity.animal.nautilus.AbstractNautilus;
import net.minecraft.world.entity.animal.wolf.Wolf;
//?} else {
/*import net.minecraft.world.entity.animal.Cat;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.animal.horse.Horse;
*///?}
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
    private record Layer(Identifier texture, boolean dyeable, Optional<Integer> colorWhenUndyed) {}
    private record Collar(int color, int wolfHeight) {}

    //? if >=1.21.11 {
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
    //?} else {
    /*private static final Map<Item, List<Layer>> ARMOR = new HashMap<>();
    *///?}

    private final List<Layer> layers;
    private final Integer dye;
    private final Collar collar;

    private HeadEquipment(List<Layer> layers, Integer dye, Collar collar) {
        this.layers = layers;
        this.dye = dye;
        this.collar = collar;
    }

    static void reload(ResourceManager resources, Map<String, MobHeads.Model> models) {
        ARMOR.clear();
        //? if >=1.21.11 {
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
                        if (texture != null) layers.add(new Layer(texture, layer.dyeable().isPresent(),
                            layer.dyeable().flatMap(EquipmentClientInfo.Dyeable::colorWhenUndyed)));
                    }
                    if (!layers.isEmpty()) armor.put(overlay, List.copyOf(layers));
                }
                if (!armor.isEmpty()) ARMOR.put(files.fileToId(file), armor);
            } catch (Exception e) {
                BetterLocatorBarCommon.LOGGER.warn("Skipping portrait equipment {}: {}", file, e.getMessage());
            }
        });
        //?} else {
        /*// Resolve textures once per resource reload. The stack's dye can change between frames.
        for (Item item : BuiltInRegistries.ITEM) {
            try {
                if (item instanceof ArmorItem helmet && helmet.getEquipmentSlot() == EquipmentSlot.HEAD) {
                    Identifier material = Identifier.tryParse(helmet.getMaterial().getName());
                    if (material == null) continue;
                    String path = "textures/models/armor/" + material.getPath() + "_layer_1";
                    bakeArmor(item, models.get("player_helmet"), material.withPath(path + ".png"),
                        material.withPath(path + "_overlay.png"));
                } else if (item instanceof HorseArmorItem armor) {
                    bakeArmor(item, models.get("horse"), armor.getTexture(), null);
                }
            } catch (RuntimeException e) {
                BetterLocatorBarCommon.LOGGER.warn("Skipping portrait equipment {}: {}", BuiltInRegistries.ITEM.getKey(item), e.getMessage());
            }
        }
        *///?}
    }

    //? if <1.21.11 {
    /*private static void bakeArmor(Item item, MobHeads.Model model, Identifier base, Identifier overlay) {
        if (model == null || base == null) return;
        Identifier texture = MobHeads.bakeEquipment(model, base);
        if (texture == null) return;
        boolean dyeable = item instanceof DyeableLeatherItem;
        Layer main = new Layer(texture, dyeable, Optional.empty());
        Identifier detail = dyeable && overlay != null ? MobHeads.bakeEquipment(model, overlay) : null;
        ARMOR.put(item, detail == null ? List.of(main) : List.of(main, new Layer(detail, false, Optional.empty())));
    }
    *///?}

    public static HeadEquipment helmet(Player player) {
        //? if >=1.21.11 {
        return equipped(player.getItemBySlot(EquipmentSlot.HEAD), Overlay.HELMET, null);
        //?} else {
        /*ItemStack stack = player.getItemBySlot(EquipmentSlot.HEAD);
        return stack.getItem() instanceof ArmorItem ? equipped(stack) : null;
        *///?}
    }

    public static HeadEquipment pet(Mob mob, boolean collars, boolean armor) {
        Collar collar = null;
        if (collars) {
            if (mob instanceof Wolf wolf) {
                //? if >=26.1 {
                int height = wolf.isBaby() ? 7 : 8;
                //?} else {
                /*// Pups use the adult portrait on older versions.
                int height = 8;
                *///?}
                collar = new Collar(collarColor(wolf.getCollarColor()), height);
            } else if (mob instanceof Cat cat) {
                collar = new Collar(collarColor(cat.getCollarColor()), 0);
            }
        }
        //? if >=1.21.11 {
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
        //?} else {
        /*if (armor && mob instanceof Horse horse && !horse.isBaby()) return equipped(horse.getArmor());
        *///?}
        return collar == null ? null : new HeadEquipment(List.of(), null, collar);
    }

    private static int collarColor(DyeColor color) {
        //? if >=26.4 {
        return 0xFF000000 | net.minecraft.util.CommonColors.TEXTURE_TINT_COLORS.pick(color);
        //?} else if >=1.21.11 {
        /*return 0xFF000000 | color.getTextureDiffuseColor();
        *///?} else {
        /*float[] rgb = color.getTextureDiffuseColors();
        return 0xFF000000 | (Math.round(rgb[0] * 255) << 16) | (Math.round(rgb[1] * 255) << 8)
            | Math.round(rgb[2] * 255);
        *///?}
    }

    //? if >=1.21.11 {
    private static HeadEquipment equipped(ItemStack stack, Overlay type, Collar collar) {
        var equipment = stack.get(DataComponents.EQUIPPABLE);
        if (equipment != null && equipment.assetId().isPresent()) {
            var armor = ARMOR.get(equipment.assetId().get().identifier());
            if (armor != null && armor.containsKey(type)) {
                var dye = stack.get(DataComponents.DYED_COLOR);
                return new HeadEquipment(armor.get(type), dye == null ? null : dye.rgb(), collar);
            }
        }
        return collar == null ? null : new HeadEquipment(List.of(), null, collar);
    }
    //?} else {
    /*private static HeadEquipment equipped(ItemStack stack) {
        if (stack.isEmpty()) return null;
        List<Layer> layers = ARMOR.get(stack.getItem());
        if (layers == null) return null;
        Integer dye = stack.getItem() instanceof DyeableLeatherItem leather ? leather.getColor(stack) : null;
        return new HeadEquipment(layers, dye, null);
    }
    *///?}

    public void draw(GuiGraphicsExtractor graphics, int x, int y, int size, int alpha) {
        for (Layer layer : layers) {
            int color = 0xFFFFFF;
            if (layer.dyeable()) {
                var fallback = layer.colorWhenUndyed();
                if (dye == null && fallback.isEmpty()) continue;
                color = dye != null ? dye : fallback.get();
            }
            WaypointIcons.drawTinted(graphics, layer.texture(), x, y, size, (alpha << 24) | (color & 0xFFFFFF));
        }
        if (collar == null) return;
        int color = (alpha << 24) | (collar.color() & 0xFFFFFF);
        int chin = y + size;
        if (collar.wolfHeight() > 0) {
            // Adult and pup faces are six texels wide, with two rows of ears above the cheeks.
            float scale = size / (float) collar.wolfHeight();
            int margin = Math.round((size - 6 * scale) / 2);
            int left = x + margin - 1;
            int right = x + size - margin;
            int top = y + Math.round(2 * scale);
            graphics.fill(left, top, left + 1, chin, color);
            graphics.fill(right, top, right + 1, chin, color);
            graphics.fill(left, chin, right + 1, chin + 1, color);
        } else {
            int inset = Math.max(1, size / 4);
            graphics.fill(x + inset, chin, x + size - inset, chin + 1, color);
        }
    }
}
