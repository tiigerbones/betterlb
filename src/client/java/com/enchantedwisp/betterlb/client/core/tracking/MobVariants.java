package com.enchantedwisp.betterlb.client.core.tracking;

import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.golem.CopperGolem;
import net.minecraft.world.entity.animal.golem.SnowGolem;
import net.minecraft.world.entity.animal.panda.Panda;
import net.minecraft.world.entity.animal.sheep.Sheep;
import net.minecraft.world.entity.monster.Strider;

import java.util.List;

public final class MobVariants {
    private static final List<DataComponentType<?>> COMPONENTS = List.of(
        DataComponents.WOLF_VARIANT, DataComponents.CAT_VARIANT, DataComponents.FROG_VARIANT,
        DataComponents.PIG_VARIANT, DataComponents.COW_VARIANT, DataComponents.CHICKEN_VARIANT,
        DataComponents.ZOMBIE_NAUTILUS_VARIANT, DataComponents.FOX_VARIANT, DataComponents.SALMON_SIZE,
        DataComponents.PARROT_VARIANT, DataComponents.TROPICAL_FISH_PATTERN, DataComponents.MOOSHROOM_VARIANT,
        DataComponents.RABBIT_VARIANT, DataComponents.HORSE_VARIANT, DataComponents.LLAMA_VARIANT,
        DataComponents.AXOLOTL_VARIANT, DataComponents.VILLAGER_VARIANT, DataComponents.SHULKER_COLOR);

    private MobVariants() {}

    public static String variant(Mob mob) {
        if (mob instanceof Sheep sheep) return sheep.isSheared() ? "sheared" : sheep.getColor().getSerializedName();
        if (mob instanceof SnowGolem golem) return golem.hasPumpkin() ? "pumpkin" : null;
        if (mob instanceof Strider strider) return strider.isSuffocating() ? "cold" : null;
        if (mob instanceof CopperGolem golem) return golem.getWeatherState().getSerializedName();
        if (mob instanceof Panda panda) return panda.getVariant().getSerializedName();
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
        return null;
    }
}
