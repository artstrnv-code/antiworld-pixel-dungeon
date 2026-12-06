// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.items.wands;
import com.shatteredpixel.shatteredpixeldungeon.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.items.*;
import com.shatteredpixel.shatteredpixeldungeon.sprites.*;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MagesStaff;
public class PermanentlyCursedWand extends Wand {
    { image=ItemSpriteSheet.CURSED_WAND; setCursed(cursedKnown=true); }
    @Override public boolean tryToZap(Hero hero,int target){ setCursed(true); return super.tryToZap(hero,target); }
    @Override public void onZap(Ballistica bolt) { } // native cursed-zap dispatch
    @Override public void onHit(MagesStaff staff,Char attacker,Char defender,int damage) { }
    @Override public void restoreFromBundle(com.watabou.utils.Bundle b){ super.restoreFromBundle(b); setCursed(true); }
    @Override public Item upgrade(){ super.upgrade(); setCursed(true); updateLevel(); return this; }
    @Override public Item random(){ super.random(); setCursed(true); return this; }
}
