package com.enchantedwisp.betterlb.client.compat;

import com.enchantedwisp.betterlb.client.core.waypoint.Waypoint;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.resources.language.I18n;
import xaero.hud.minimap.BuiltInHudModules;
import xaero.hud.minimap.waypoint.WaypointPurpose;

import java.util.ArrayList;
import java.util.List;

/** Only loaded when Xaero is installed and selected. Never retain or mutate its waypoint objects. */
public final class XaeroCompat {
    private XaeroCompat() {}

    public static List<Waypoint> read(ClientLevel level) {
        var module = BuiltInHudModules.MINIMAP;
        var session = module == null ? null : module.getCurrentSession();
        var manager = session == null ? null : session.getWorldManager();
        var world = manager == null ? null : manager.getCurrentWorld();
        if (world == null || !level.dimension().equals(world.getDimId())) return List.of();
        var set = world.getCurrentWaypointSet();
        if (set == null) return List.of();

        String dimension = level.dimension().identifier().toString();
        List<Waypoint> points = new ArrayList<>();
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
            if (source.getPurpose() == WaypointPurpose.DEATH) {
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
        return List.copyOf(points);
    }
}
