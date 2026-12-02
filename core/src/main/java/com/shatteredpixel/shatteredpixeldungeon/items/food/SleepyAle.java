// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.items.food;

import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.journal.Catalog;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import java.util.ArrayList;

/** A drink, not a meal: no food talent triggers or satiety. */
public class SleepyAle extends Food {
    public static final String AC_DRINK="DRINK";
    { image=ItemSpriteSheet.SLEEPY_ALE; energy=0; defaultAction=AC_DRINK; }
    @Override public ArrayList<String> actions(Hero hero) {
        ArrayList<String> result=super.actions(hero); result.remove(AC_EAT); result.add(AC_DRINK); return result;
    }
    @Override public void execute(Hero hero, String action) {
        if (AC_DRINK.equals(action)) {
            if (!hero.belongings.contains(this)) return;
            if (detach(hero.belongings.backpack)==null) return;
            Catalog.countUse(getClass());
            Buff.affect(hero,Drowsy.class,Drowsy.DURATION);
            GLog.i(Messages.get(this,"drink_msg"));
            hero.sprite.centerEmitter().start(Speck.factory(Speck.NOTE),.3f,5);
            hero.spend(1f); hero.busy();
            com.watabou.noosa.audio.Sample.INSTANCE.play(com.shatteredpixel.shatteredpixeldungeon.Assets.Sounds.DRINK);
            hero.sprite.operate(hero.pos);
        } else if (!AC_EAT.equals(action)) super.execute(hero,action);
    }
    @Override protected void onThrow(int cell) {
        Char target=Actor.findChar(cell);
        if (target instanceof Mob) {
            Buff.affect(target,MagicalSleep.class);
            if (target.sprite!=null) target.sprite.centerEmitter().start(Speck.factory(Speck.NOTE),.3f,5);
        }
        Catalog.countUse(getClass());
    }
    @Override public int value() { return 20*quantity; }
}
