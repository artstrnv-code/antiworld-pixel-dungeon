// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.items.food;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
public class RatCheese extends Food {
    {image=ItemSpriteSheet.RAT_CHEESE;energy=Hunger.HUNGRY;}
    @Override protected void satisfy(Hero hero){super.satisfy(hero);Buff.prolong(hero,Invisibility.class,5f+eatingTime());}
    @Override public int value(){return 8*quantity;}
}
