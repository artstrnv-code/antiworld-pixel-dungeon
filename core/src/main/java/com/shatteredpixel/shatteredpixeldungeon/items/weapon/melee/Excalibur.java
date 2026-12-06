// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee;
import com.shatteredpixel.shatteredpixeldungeon.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.items.*;
import com.shatteredpixel.shatteredpixeldungeon.sprites.*;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
public class Excalibur extends Greatsword {
    { image=ItemSpriteSheet.EXCALIBUR; tier=5; }
    @Override public int min(int lvl){ return super.min(lvl)+3+lvl; }
    @Override public int max(int lvl){ return super.max(lvl)+8+2*lvl; }
    @Override public Weapon enchant(Weapon.Enchantment e){ return super.enchant(e!=null && e.curse()?null:e); }
    @Override public boolean doEquip(Hero hero){setCursed(false);return super.doEquip(hero);}
    @Override public Item random(){super.random();setCursed(false);return this;}
    @Override public void restoreFromBundle(com.watabou.utils.Bundle b){super.restoreFromBundle(b);setCursed(false);}
    @Override public int proc(Char attacker,Char defender,int damage){ return com.shatteredpixel.shatteredpixeldungeon.content.Alpha71.isDwarf(defender)?0:super.proc(attacker,defender,damage); }
}
