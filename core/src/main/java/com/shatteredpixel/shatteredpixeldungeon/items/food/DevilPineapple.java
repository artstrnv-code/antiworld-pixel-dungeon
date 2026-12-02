// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.items.food;
import com.shatteredpixel.shatteredpixeldungeon.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.items.*;
import com.shatteredpixel.shatteredpixeldungeon.sprites.*;
public class DevilPineapple extends Food {
    { image=ItemSpriteSheet.DEVIL_PINEAPPLE; energy=Hunger.STARVING; }
    @Override protected void satisfy(Hero hero) { super.satisfy(hero); hero.HP -= hero.HP*2/3; Buff.affect(hero, WellFed.class).setDuration(120); }
}
