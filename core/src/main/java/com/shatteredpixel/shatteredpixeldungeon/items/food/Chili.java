// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.items.food;
import com.shatteredpixel.shatteredpixeldungeon.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.items.*;
import com.shatteredpixel.shatteredpixeldungeon.sprites.*;
public class Chili extends Berry {
    { image=ItemSpriteSheet.CHILI; energy=100; }
    @Override protected void satisfy(Hero hero) { super.satisfy(hero); hero.damage(10,this); Item seeds=new com.shatteredpixel.shatteredpixeldungeon.plants.Firebloom.Seed().quantity(4); if(!seeds.collect()) Dungeon.level.drop(seeds,hero.pos).sprite.drop(); }
}
