package com.enchantedwisp.betterlb.client.core.tracking;

//? if >=1.21.11 {
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.animal.golem.CopperGolem;
import net.minecraft.world.entity.animal.golem.SnowGolem;
import net.minecraft.world.entity.animal.panda.Panda;
import net.minecraft.world.entity.animal.sheep.Sheep;
//?} else {
/*import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.VariantHolder;
import net.minecraft.world.entity.animal.CatVariant;
import net.minecraft.world.entity.animal.FrogVariant;
import net.minecraft.world.entity.animal.Panda;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.entity.animal.SnowGolem;
import net.minecraft.world.entity.npc.VillagerType;
*///?}
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Strider;

//? if >=1.21.11 {
import java.util.List;
//?} else {
/*import java.util.Optional;
*///?}

public final class MobVariants {
    //? if >=1.21.11 {
    private static final List<DataComponentType<?>> COMPONENTS = List.of(
        DataComponents.WOLF_VARIANT, DataComponents.CAT_VARIANT, DataComponents.FROG_VARIANT,
        DataComponents.PIG_VARIANT, DataComponents.COW_VARIANT, DataComponents.CHICKEN_VARIANT,
        DataComponents.ZOMBIE_NAUTILUS_VARIANT, DataComponents.FOX_VARIANT, DataComponents.SALMON_SIZE,
        DataComponents.PARROT_VARIANT, DataComponents.TROPICAL_FISH_PATTERN, DataComponents.MOOSHROOM_VARIANT,
        DataComponents.RABBIT_VARIANT, DataComponents.HORSE_VARIANT, DataComponents.LLAMA_VARIANT,
        DataComponents.AXOLOTL_VARIANT, DataComponents.VILLAGER_VARIANT, DataComponents.SHULKER_COLOR);
    //?}

    private MobVariants() {}

    public static String variant(Mob mob) {
        if (mob instanceof Sheep sheep) return sheep.isSheared() ? "sheared" : sheep.getColor().getSerializedName();
        if (mob instanceof SnowGolem golem) return golem.hasPumpkin() ? "pumpkin" : null;
        if (mob instanceof Strider strider) return strider.isSuffocating() ? "cold" : null;
        if (mob instanceof Panda panda) return panda.getVariant().getSerializedName();
        //? if >=1.21.11 {
        if (mob instanceof CopperGolem golem) return golem.getWeatherState().getSerializedName();
        for (DataComponentType<?> type : COMPONENTS) {
            Object value = mob.get(type);
            //? if <26.1 {
            /*// Chicken and zombie nautilus variants can be stored as a holder or a registry key.
            if (value instanceof net.minecraft.world.item.EitherHolder<?> variant) {
                value = variant.unwrap(mob.registryAccess()).orElse(null);
            }
            *///?}
            if (value instanceof Holder<?> holder) {
                String name = holder.getRegisteredName();
                return name.startsWith("minecraft:") ? name.substring("minecraft:".length()) : name;
            }
            if (value instanceof StringRepresentable named) return named.getSerializedName();
        }
        //?} else {
        /*if (!(mob instanceof VariantHolder<?> holder)) return null;
        Object value = holder.getVariant();
        // Shulkers without a dye use the base portrait.
        if (value instanceof Optional<?> optional) value = optional.orElse(null);
        if (value instanceof StringRepresentable named) return named.getSerializedName();
        if (value instanceof CatVariant cat) return variantKey(BuiltInRegistries.CAT_VARIANT.getKey(cat));
        if (value instanceof FrogVariant frog) return variantKey(BuiltInRegistries.FROG_VARIANT.getKey(frog));
        if (value instanceof VillagerType type) return variantKey(BuiltInRegistries.VILLAGER_TYPE.getKey(type));
        *///?}
        return null;
    }

    //? if <1.21.11 {
    /*private static String variantKey(Identifier id) {
        if (id == null) return null;
        return "minecraft".equals(id.getNamespace()) ? id.getPath() : id.toString();
    }
    *///?}
}
