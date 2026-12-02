// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.actors.buffs;

import com.shatteredpixel.shatteredpixeldungeon.content.BonusRegionRules;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.watabou.utils.Bundle;
/** Region statuses use the native actor clock and save system. */
public final class BonusBuffs {
    private BonusBuffs(){}
    public static class Marked extends FlavourBuff {{type=buffType.NEGATIVE;announced=true;}@Override public int icon(){return BuffIndicator.WEAKNESS;}}
    public static class CausticSlime extends Buff implements com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero.Doom {
        @Override public void onDeath(){Dungeon.fail(this);com.shatteredpixel.shatteredpixeldungeon.utils.GLog.n(Messages.get(this,"ondeath"));}
        {type=buffType.NEGATIVE;announced=true;}
        private int left=BonusRegionRules.SLIME_DURATION;
        public void refresh(){left=BonusRegionRules.SLIME_DURATION;}
        @Override public int icon(){return BuffIndicator.OOZE;}
        @Override public String iconTextDisplay(){return Integer.toString(left);}
        @Override public boolean act(){if(target.isAlive())target.damage(BonusRegionRules.SLIME_DAMAGE,this);if(--left<=0||!target.isAlive())detach();else spend(TICK);return true;}
        @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("left",left);}
        @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);left=b.getInt("left");}
    }
    public static class EmotionalDamage extends Buff {
        {type=buffType.NEGATIVE;announced=true;}
        private int stacks,clock;
        public void addStack(){stacks++;clock=0;}
        public void onDescent(){if(target!=null&&target.isAlive()&&!com.shatteredpixel.shatteredpixeldungeon.debug.DevToolsAPI.god()&&target.HP>1&&!com.shatteredpixel.shatteredpixeldungeon.actors.hero.TaintedRogueAPI.invulnerable(Dungeon.hero)){int n=BonusRegionRules.moralDamage(target.HP,stacks);target.HP-=n;if(n>0)com.shatteredpixel.shatteredpixeldungeon.utils.GLog.w(Messages.get(this,"descent",n));}}
        @Override public boolean act(){if(++clock>=BonusRegionRules.MORAL_DECAY_TURNS){clock=0;if(--stacks<=0){detach();return true;}}spend(TICK);return true;}
        @Override public int icon(){return BuffIndicator.DEGRADE;}
        @Override public String iconTextDisplay(){return Integer.toString(stacks);}
        @Override public String desc(){return Messages.get(this,"desc",stacks);}
        @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("stacks",stacks);b.put("clock",clock);}
        @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);stacks=b.getInt("stacks");clock=b.getInt("clock");}
    }
}
