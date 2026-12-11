// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.content;

import com.shatteredpixel.shatteredpixeldungeon.levels.*;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.routes.RouteGame;
import java.util.LinkedHashMap;
import java.util.Map;

/** Region-specific introductions and native-document policy, including alternate boss floors. */
public final class RegionIntroAPI {
    private static final Map<Class<? extends Level>, String> regions = new LinkedHashMap<>();
    static {
        register("frozen_sewers", FrozenSewerLevel.class, FrozenSewerBossLevel.class);
        register("rat_city", RatCityTownLevel.class, RatCityLevel.class);
        register("gehenna", GehennaLevel.class, GehennaBossLevel.class);
        register("dinosaur_caves", DinosaurCavesLevel.class, DinosaurBossLevel.class, ResinCaveLevel.class);
        register("gnome_mines", GnomeRegularLevel.class, GnomeMinesLevel.class);
        register("server_room", ServerRoomLevel.class, ServerBossLevel.class);
        register("wish_forge", ForgeLevel.class);
        register("shadow_zone", ShadowZoneLevel.class);
        register("barber_catacombs", CatacombLevel.class);
        register("mirror", MirrorLevel.class);
        register("void", VoidLevel.class);
        register("paradise", ParadiseLevel.class);
        register("settling_tanks", SettlingTanksLevel.class);
        register("pulsating_place", PulsatingPlaceLevel.class);
        register("city_of_tears", CityOfTearsLevel.class,TearKingLevel.class);
        register("gardeners_tower", GardenersTowerLevel.class,GardenerBossLevel.class);
        register("jasg", JasgLevel.class,JasgBossLevel.class);
        register("alien", AlienLevel.class, AlienLevel.Arena.class);
        register("reactor",ReactorLevel.class,ReactorLevel.Arena.class);
        register("ancient_sewers",AncientSewerLevel.class,AncientSewerBossLevel.class);
        register("ancient_prison",AncientPrisonLevel.class,AncientPrisonLevel.Arena.class);
        register("great_mines",GreatMinesLevel.class,GreatMinesLevel.Arena.class);
        register("walking_city",WalkingCityLevel.class,WalkingCastleLevel.class);
        register("paradise_city",ParadiseCityLevel.class);
        register("enchanted_desert",FinalDesertLevel.class);
    }
    private RegionIntroAPI() {}
    @SafeVarargs
    public static void register(String id, Class<? extends Level>... types) {
        com.shatteredpixel.shatteredpixeldungeon.routes.RouteRegistry.id(id);
        for (Class<? extends Level> type : types) {
            if (regions.putIfAbsent(type, id) != null) throw new IllegalArgumentException("Duplicate region intro: " + type);
        }
    }
    public static String region(Level level) {
        if (level == null) return null;
        // Most specific class wins: ForgeLevel and GnomeMinesLevel extend RatCityLevel.
        for (Class<?> type = level.getClass(); type != null; type = type.getSuperclass()) {
            String id = regions.get(type);
            if (id != null) return id;
        }
        return null;
    }
    public static boolean nativeDocuments(Level level) { return region(level) == null; }
    public static String text(String id) { return Messages.get("scenes.regionintroapi." + id); }

    /** Claim once per run. Existing route-event serialization persists the claim on arrival. */
    public static String claim(Level level) {
        String id = region(level);
        if (id == null || RouteGame.context().event("intro." + id)) return null;
        RouteGame.recordEvent("intro." + id);
        return id;
    }
}
