// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic;

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.SideEffects;

public class PotionOfSideEffects extends ExoticPotion {
    @Override public void apply(Hero hero) {
        identify();
        SideEffects.drink(hero);
    }
}
