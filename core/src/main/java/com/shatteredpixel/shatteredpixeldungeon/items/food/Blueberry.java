// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.items.food;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.content.TenguItems;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

public class Blueberry extends Berry {
    { image=ItemSpriteSheet.BLUEBERRY; }
    @Override protected void satisfy(Hero hero) {
        super.satisfy(hero);
        Buff.affect(hero,Healing.class).setHeal(TenguItems.BERRY_HEAL,0,1);
        Buff.prolong(hero,Bless.class,TenguItems.BERRY_BLESS+eatingTime());
    }
}
