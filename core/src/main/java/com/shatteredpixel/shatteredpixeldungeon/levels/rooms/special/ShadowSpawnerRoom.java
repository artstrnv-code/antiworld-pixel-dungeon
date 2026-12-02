// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special;

import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DemonSpawner;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.ShadowMobs;

/** Reuses the native room painter and its spawnersAlive bookkeeping. */
public class ShadowSpawnerRoom extends DemonSpawnerRoom {
    @Override protected DemonSpawner createSpawner() { return new ShadowMobs.Spawner(); }
    @Override protected CustomFloor createFloor() { return new ShadowFloor(); }
    public static class ShadowFloor extends CustomFloor {
        { texture = "environment/shadow_special.png"; }
    }
}
