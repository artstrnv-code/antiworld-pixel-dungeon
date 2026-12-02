// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bless;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.plants.Swiftthistle;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

/** Tier III heavy blade: normal tier damage, increased strength requirement. */
public class SvyatozarGlory extends MeleeWeapon {
    { image = ItemSpriteSheet.SVYATOZAR_GLORY; tier = 3;
      hitSound = com.shatteredpixel.shatteredpixeldungeon.Assets.Sounds.HIT_SLASH; hitSoundPitch = 0.85f; }
    @Override public int STRReq(int lvl) { return super.STRReq(lvl) + 4; }
    @Override public int proc(Char attacker, Char defender, int damage) {
        if (attacker instanceof Hero) Buff.prolong(attacker, Bless.class, 2f);
        return super.proc(attacker, defender, damage);
    }
    @Override protected void duelistAbility(Hero hero, Integer target) {
        beforeAbilityUsed(hero, null);
        Buff.affect(hero, Swiftthistle.TimeBubble.class).reset(4);
        hero.sprite.operate(hero.pos);
        afterAbilityUsed(hero);
        hero.spendAndNext(1f); // native bubble adds one turn for the activating action
    }
}
