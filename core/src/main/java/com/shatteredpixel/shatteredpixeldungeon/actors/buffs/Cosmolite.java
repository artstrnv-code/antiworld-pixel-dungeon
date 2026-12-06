// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.actors.buffs;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
/** Pure visual status for the hero; damaging exposure for enemies. */
public class Cosmolite extends FlavourBuff {
    {type=buffType.NEGATIVE;}
    @Override public int icon(){return 90;}
    public static void expose(Char ch,float duration){if(ch instanceof Hero)Buff.prolong(ch,Cosmolite.class,duration);else ch.damage(8,new Cosmolite());}
}
