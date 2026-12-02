// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.levels;

import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.ShadowMobs;
import com.shatteredpixel.shatteredpixeldungeon.content.RegionMusic;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.DemonSpawnerRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.ShadowSpawnerRoom;

/** Native Halls geometry, loot, torch supply, traps and spawner accounting. */
public class ShadowZoneLevel extends HallsLevel {
    {
        viewDistance = ShadowRules.darkView(viewDistance);
        color1 = 0x211c32;
        color2 = 0x777099;
    }
    public static class First extends ShadowZoneLevel {}
    public static class Second extends ShadowZoneLevel {}
    public static class Third extends ShadowZoneLevel {}
    public static class Fourth extends ShadowZoneLevel {}

    @Override public String tilesTex() { return "environment/tiles_shadow_zone.png"; }
    @Override public String waterTex() { return "environment/water_shadow_zone.png"; }
    @Override public void playLevelMusic() { RegionMusic.play("shadow_zone", false); }
    @Override public Mob createMob() { return ShadowMobs.variant(super.createMob()); }
    @Override protected DemonSpawnerRoom spawnerRoom() { return new ShadowSpawnerRoom(); }

    // Native Halls water emits orange flames. Do not add them to shadow water.
    @Override public com.watabou.noosa.Group addVisuals() {
        return baseHallsVisuals();
    }
}
