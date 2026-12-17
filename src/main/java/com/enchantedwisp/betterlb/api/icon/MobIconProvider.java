package com.enchantedwisp.betterlb.api.icon;

import com.enchantedwisp.betterlb.BetterLocatorBarCommon;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityType;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

public abstract class MobIconProvider implements DataProvider {
    private final PackOutput output;
    private final String modId;
    private final Map<String, MobIcon> entries = new LinkedHashMap<>();

    protected MobIconProvider(PackOutput output, String modId) {
        this.output = output;
        if (modId.isEmpty() || modId.equals(".") || modId.equals("..") || Identifier.tryBuild(modId, "mob_icons.json") == null) {
            throw new IllegalArgumentException("Invalid portrait namespace " + modId);
        }
        this.modId = modId;
    }

    /** Declares the icons; called once per datagen run. Use {@link #entry} for each entity. */
    protected abstract void addIcons();

    /**
     * Returns the entry for an entity, creating it on first use.
     *
     * @param entityId a full id ("mymod:fox"), or a path ("fox") in this provider's namespace
     */
    protected MobIcon entry(String entityId) {
        Identifier key = entityId.contains(":") ? Identifier.tryParse(entityId) : Identifier.tryBuild(modId, entityId);
        if (key == null) throw new IllegalArgumentException("Invalid portrait entity ID " + entityId);
        String id = "minecraft".equals(key.getNamespace()) ? key.getPath() : key.toString();
        return entries.computeIfAbsent(id, MobIcon::new);
    }

    /** Returns the entry for a registered entity type. */
    protected MobIcon entry(EntityType<?> type) {
        return entry(EntityType.getKey(type).toString());
    }

    @Override
    public CompletableFuture<?> run(CachedOutput cache) {
        entries.clear();
        addIcons();
        Path assets = output.getOutputFolder(PackOutput.Target.RESOURCE_PACK).resolve(modId);
        JsonObject root = new JsonObject();
        JsonArray heads = new JsonArray();
        entries.values().forEach(entry -> heads.add(entry.toEntryJson()));
        root.add("heads", heads);
        return DataProvider.saveStable(cache, root, assets.resolve(BetterLocatorBarCommon.MOD_ID).resolve("mob_icons.json"));
    }

    @Override
    public String getName() {
        return "Better Locator Bar mob icons for " + modId;
    }
}
