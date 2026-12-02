// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.items.food;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Ankh;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

public class HolyMango extends Food {
    { image=ItemSpriteSheet.HOLY_MANGO; energy=Hunger.STARVING; }
    @Override protected void satisfy(Hero hero) {
        super.satisfy(hero);
        for (Ankh ankh : hero.belongings.getAllItems(Ankh.class)) {
            if (!ankh.isBlessed()) { ankh.bless(); GLog.p(Messages.get(this,"blessed")); updateQuickslot(); break; }
        }
    }
}
