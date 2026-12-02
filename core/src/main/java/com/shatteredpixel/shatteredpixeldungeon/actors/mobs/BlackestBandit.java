// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.actors.mobs;
import com.shatteredpixel.shatteredpixeldungeon.sprites.BlackestBanditSprite;
import com.shatteredpixel.shatteredpixeldungeon.levels.GehennaBalance;
import com.watabou.utils.Bundle;
/** Native bandit debuffs plus the Gehenna thief's escalating speed. */
public class BlackestBandit extends Bandit {
    private int rage;
    {spriteClass=BlackestBanditSprite.class;}
    @Override public float speed(){return super.speed()*GehennaBalance.thiefSpeedMultiplier(rage);}
    @Override public void damage(int dmg,Object src){int before=HP;super.damage(dmg,src);if(isAlive()&&HP<before){rage=Math.min(4,rage+1);if(sprite instanceof BlackestBanditSprite)((BlackestBanditSprite)sprite).rage();}}
    @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("rage",rage);}
    @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);rage=b.getInt("rage");}
}
