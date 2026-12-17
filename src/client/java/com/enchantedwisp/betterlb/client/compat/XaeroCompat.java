package com.enchantedwisp.betterlb.client.compat;

import com.enchantedwisp.betterlb.client.core.waypoint.Waypoint;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.resources.language.I18n;
import xaero.hud.minimap.BuiltInHudModules;

import java.util.ArrayList;
import java.util.List;

/** Only loaded when Xaero is installed and selected. Never retain or mutate its waypoint objects. */
public final class XaeroCompat {
    public record Snapshot(String worldPath, String setId, int size, List<Waypoint> points) {}

    private XaeroCompat() {}

    public static Snapshot read(ClientLevel level, Snapshot previous) {
        var module = BuiltInHudModules.MINIMAP;
        var session = module == null ? null : module.getCurrentSession();
        var manager = session == null ? null : session.getWorldManager();
        var world = manager == null ? null : manager.getCurrentWorld();
        if (world == null || !level.dimension().equals(world.getDimId())) return null;
        var set = world.getCurrentWaypointSet();
        String setId = world.getCurrentWaypointSetId();
        if (set == null || setId == null) return null;

        // Detect set and sub-world changes without copying every waypoint each tick.
        String path = world.getFullPath().toString();
        int size = set.size();
        if (previous != null && path.equals(previous.worldPath()) && setId.equals(previous.setId())
                && size == previous.size()) return previous;

        String dimension = level.dimension().identifier().toString();
        List<Waypoint> points = new ArrayList<>(size);
        for (var source : set.getWaypoints()) {
            if (source == null || source.isDisabled()) continue;
            Waypoint point = new Waypoint();
            point.dimension = dimension;
            point.x = source.getX();
            point.y = source.getY();
            point.z = source.getZ();
            point.hasY = source.isYIncluded();
            String name = source.getName();
            if (name != null && !name.isBlank()) point.name = I18n.get(name);
            var color = source.getWaypointColor();
            if (color != null) point.color = 0xFF000000 | color.getHex();
            var purpose = source.getPurpose();
            if (purpose != null && purpose.isDeath()) {
                point.icon = Waypoint.SKULL;
            } else {
                String initials = source.getInitials();
                if (initials == null || initials.isBlank()) {
                    initials = point.name.isEmpty() ? "?" : point.name.substring(0, point.name.offsetByCodePoints(0, 1));
                }
                point.symbol = initials;
            }
            points.add(point);
        }
        return new Snapshot(path, setId, size, List.copyOf(points));
    }
}
