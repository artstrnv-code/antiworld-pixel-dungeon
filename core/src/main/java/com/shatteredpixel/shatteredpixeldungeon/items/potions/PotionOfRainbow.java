// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.items.potions;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Cosmolite;
import com.watabou.utils.Random;

/** Drinking causes the existing Cosmolite effect; throwing deals direct damage. */
public class PotionOfRainbow extends Potion {
    @Override public void apply(Hero hero) {
        identify();
        Cosmolite.expose(hero, 20);
    }
    @Override public void shatter(int cell) {
        super.shatter(cell);
        Char victim = Actor.findChar(cell);
        if (victim != null) victim.damage(Random.NormalIntRange(18, 30), this);
        if (Dungeon.level.heroFOV[cell]) identify();
    }
}
