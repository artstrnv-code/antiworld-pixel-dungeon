package com.shatteredpixel.shatteredpixeldungeon.actors.buffs;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.TaintedHuntressAPI;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.utils.Bundle;
/** Permanent infection. Reapplication does not reset the counter. */
public class Spores extends Buff {
    private int elapsed;
    {type=buffType.NEGATIVE;}
    @Override public boolean act(){if(!target.isAlive()){detach();return true;}if(++elapsed>=TaintedHuntressAPI.interval()){elapsed=0;target.damage(TaintedHuntressAPI.sporeDamage(),this);}spend(TICK);return true;}
    // Live infections cannot be cleansed; actor removal still releases the buff.
    @Override public void detach(){if(target!=null&&target.isAlive()&&com.shatteredpixel.shatteredpixeldungeon.actors.Actor.chars().contains(target))return;super.detach();}
    @Override public int icon(){return BuffIndicator.SPORES;}
    @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("elapsed",elapsed);}
    @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);elapsed=b.getInt("elapsed");}
}
