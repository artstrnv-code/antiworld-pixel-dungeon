// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.actors.mobs;
import com.shatteredpixel.shatteredpixeldungeon.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.items.*;
import com.shatteredpixel.shatteredpixeldungeon.sprites.*;
import com.shatteredpixel.shatteredpixeldungeon.items.food.MysteryMeat;
public class Destroyer extends Piranha {
    { spriteClass=DestroyerSprite.class; lootChance=0; }
    @Override public int damageRoll(){ return 3*super.damageRoll(); }
    @Override public void rollToDropLoot(){ Dungeon.level.drop(new MysteryMeat().quantity(5),pos).sprite.drop(); }
    @Override public boolean surprisedBy(Char enemy,boolean attacking){ return false; }
}
