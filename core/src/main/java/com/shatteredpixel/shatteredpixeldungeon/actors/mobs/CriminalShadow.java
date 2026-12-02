// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.actors.mobs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.CriminalShadowTrinket;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CriminalShadowSprite;
import com.watabou.utils.Random;

/** Independent aggressive hazard, no XP or loot, and no boss event. */
public class CriminalShadow extends Mob {
    { spriteClass=CriminalShadowSprite.class; HP=HT=1; EXP=0; maxLvl=0;
        baseSpeed=.5f; alignment=Alignment.ENEMY; flying=true; state=WANDERING; }
    @Override protected Char chooseEnemy() {
        Char best=null; int distance=Integer.MAX_VALUE;
        if (fieldOfView==null) return null;
        for (Char ch : Actor.chars()) {
            if (ch==this || !ch.isAlive() || ch.alignment==Alignment.NEUTRAL || ch.invisible>0
                    || ch.pos<0 || ch.pos>=fieldOfView.length || !fieldOfView[ch.pos]) continue;
            int d=Dungeon.level.distance(pos,ch.pos);
            if (d<distance || (d==distance && (best==null || ch.id()<best.id()))) { best=ch; distance=d; }
        }
        return best;
    }
    @Override public int attackSkill(Char target) { return 12; }
    @Override public int defenseSkill(Char enemy) { return 0; }
    @Override public int damageRoll() { int n=CriminalShadowTrinket.minDamage(CriminalShadowTrinket.carriedLevel()); return Random.NormalIntRange(n,n*2); }
    @Override public boolean heroShouldInteract() { return false; }
    @Override public boolean isInvulnerable(Class effect) { return true; }
    @Override public boolean isImmune(Class effect) { return true; }
    @Override public void damage(int damage,Object source) { /* Immortal by design. */ }
    @Override public void die(Object cause) { /* No kill rewards, no death. */ }
}
