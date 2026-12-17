package com.enchantedwisp.betterlb.client.datagen;

import com.enchantedwisp.betterlb.BetterLocatorBarCommon;
import com.enchantedwisp.betterlb.api.icon.MobIconProvider;
//? if >=1.21.11 {
import com.google.gson.JsonArray;
//?}
import com.google.gson.JsonObject;
import net.minecraft.SharedConstants;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.server.packs.PackType;

import java.nio.file.Path;
import java.util.concurrent.CompletableFuture;

/** Standalone example pack. Real providers use their registered entity IDs here. */
public final class ExampleMobIcons extends MobIconProvider {
    private final Path root;

    public ExampleMobIcons(PackOutput output) {
        super(output, BetterLocatorBarCommon.MOD_ID);
        root = output.getOutputFolder();
    }

    @Override
    protected void addIcons() {
        var pig = entry("example_pig")
            //? if >=1.21.11 {
            .textures(pigTexture("temperate"))
            .size(64, 64)
            //?} else {
            /*.textures("minecraft:textures/entity/pig/pig.png")
            .size(64, 32)
            *///?}
            .offset(0, 12, -6)
            .cube(0, 0, -4, -4, -8, 8, 8, 8)
            .cube(16, 16, -2, 0, -9, 4, 3, 1);
        //? if >=1.21.11 {
        pig.variant("warm", pigTexture("warm"))
            .variant("cold", pigTexture("cold"));
        //?}
        //? if >=26.1 {
        pig.baby(baby -> baby.textures(pigTexture("temperate_baby"))
            .size(32, 32)
            .layer(6, 21, 7, 6, 0, 0).styleLastLayer(8, 6, 0, 1)
            .layer(7, 28, 3, 2, 2, 3).styleLastLayer(4, 2, 0, 1));
        //?}

        entry("example_creeper")
            .textures("minecraft:textures/entity/creeper/creeper.png")
            .size(64, 32)
            .cube(0, 0, -4, -8, -4, 8, 8, 8);
    }

    //? if >=1.21.11 {
    private static String pigTexture(String variant) {
        //? if >=26.1 {
        return "minecraft:textures/entity/pig/pig_" + variant + ".png";
        //?} else {
        /*return "minecraft:textures/entity/pig/" + variant + "_pig.png";
        *///?}
    }
    //?}

    @Override
    public CompletableFuture<?> run(CachedOutput cache) {
        JsonObject pack = new JsonObject();
        pack.addProperty("description", "Better Locator Bar portrait examples");
        //? if >=1.21.11 {
        var version = SharedConstants.getCurrentVersion().packVersion(PackType.CLIENT_RESOURCES);
        JsonArray format = new JsonArray();
        format.add(version.major());
        format.add(version.minor());
        pack.add("min_format", format);
        pack.add("max_format", format);
        //?} else {
        /*pack.addProperty("pack_format", SharedConstants.getCurrentVersion().getPackVersion(PackType.CLIENT_RESOURCES));
        *///?}
        JsonObject metadata = new JsonObject();
        metadata.add("pack", pack);

        JsonObject labels = new JsonObject();
        labels.addProperty("entity.betterlb.example_pig", "Example Pig");
        labels.addProperty("entity.betterlb.example_creeper", "Example Creeper");
        return CompletableFuture.allOf(super.run(cache),
            DataProvider.saveStable(cache, metadata, root.resolve("pack.mcmeta")),
            DataProvider.saveStable(cache, labels, root.resolve("assets/betterlb/lang/en_us.json")));
    }
}
