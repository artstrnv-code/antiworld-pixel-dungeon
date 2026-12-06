// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.actors.buffs;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;

/** Two serialized actor phases. Only natural expiration triggers the crash. */
public final class SideEffects {
    public static final float BOOST_TURNS = 30, CRASH_TURNS = 60;
    private SideEffects() {}
    public static void drink(Hero hero) {
        if (hero.buff(Crash.class) != null) return;
        Buff.prolong(hero, Boost.class, BOOST_TURNS);
        Cosmolite.expose(hero, BOOST_TURNS);
    }
    public static int strength(Char ch) {
        return ch.buff(Crash.class) != null ? -10 : ch.buff(Boost.class) != null ? 6 : 0;
    }
    public static float factor(Char ch) {
        return ch.buff(Crash.class) != null ? 0.25f : ch.buff(Boost.class) != null ? 1.5f : 1f;
    }
    public static class Boost extends FlavourBuff {
        { type = buffType.POSITIVE; }
        @Override public int icon() { return BuffIndicator.NONE; }
        @Override public boolean act() {
            Char ch = target;
            detach();
            if (ch != null && ch.isAlive()) {
                Buff.detach(ch, Cosmolite.class);
                Buff.prolong(ch, Crash.class, CRASH_TURNS);
                ch.damage(Math.max(1, Math.round(ch.HT * 0.8f)), this);
                if (!ch.isAlive() && ch == Dungeon.hero) Dungeon.fail(getClass());
            }
            return true;
        }
    }
    public static class Crash extends FlavourBuff {
        { type = buffType.NEGATIVE; }
    }
}
