// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.TaintedHeroAPI;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.TaintedRules;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

public class Kettlebell extends MeleeWeapon {
    {
        tier = 5;
        image = ItemSpriteSheet.KETTLEBELL;
        // Native Weapon applies the usual strength penalties to these base values.
        ACC = 1f; // Temporary starting accuracy is now supplied by the hero buff.
        DLY = TaintedRules.KETTLEBELL_DELAY;
    }

    @Override
    public int STRReq(int lvl) {
        return TaintedRules.KETTLEBELL_STRENGTH + STRReq(tier, lvl) - STRReq(tier, 0);
    }

    @Override
    public int min(int lvl) {
        return TaintedRules.kettlebellDamage(super.min(lvl));
    }

    @Override
    public int max(int lvl) {
        return TaintedRules.kettlebellDamage(super.max(lvl));
    }

    @Override
    public int proc(Char attacker, Char defender, int damage) {
        if (attacker instanceof Hero && defender.alignment == Char.Alignment.ENEMY) {
            TaintedHeroAPI.train((Hero) attacker);
        }
        return super.proc(attacker, defender, damage);
    }
}
