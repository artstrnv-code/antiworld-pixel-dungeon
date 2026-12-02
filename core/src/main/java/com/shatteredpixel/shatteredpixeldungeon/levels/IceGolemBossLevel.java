// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.levels;

import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.IceGolem;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;

/** Same arena layouts and progression as Goo. Old FrozenSewerBossLevel saves remain valid. */
public class IceGolemBossLevel extends FrozenSewerBossLevel {
    @Override public Mob createSewerBoss() { return new IceGolem(); }
}
