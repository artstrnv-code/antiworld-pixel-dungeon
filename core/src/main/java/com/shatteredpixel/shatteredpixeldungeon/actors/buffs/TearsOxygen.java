// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.actors.buffs;
import com.shatteredpixel.shatteredpixeldungeon.*;
import com.shatteredpixel.shatteredpixeldungeon.content.TearsRules;
import com.shatteredpixel.shatteredpixeldungeon.levels.CityOfTearsLevel;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.watabou.utils.Bundle;
/** One tick of oxygen per unit of elapsed actor time, saved with the hero. */
public class TearsOxygen extends Buff implements com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero.Doom {
    private int air=TearsRules.OXYGEN, suffocation;
    {type=buffType.NEUTRAL;}
    public int air(){return air;}
    public void change(int n){air=TearsRules.refill(air,n);if(air>0)suffocation=0;BuffIndicator.refreshHero();}
    @Override public boolean act(){
        if(!com.shatteredpixel.shatteredpixeldungeon.content.FloodAPI.underwater(Dungeon.level)||!target.isAlive()){detach();return true;}
        if(com.shatteredpixel.shatteredpixeldungeon.content.FloodAPI.breathable(Dungeon.level,target.pos))change(TearsRules.OXYGEN);
        else if(air>0)change(-1);
        else {target.damage(TearsRules.suffocation(++suffocation),this);BuffIndicator.refreshHero();}
        spend(TICK);return true;
    }
    @Override public int icon(){return BuffIndicator.HUNGER;}
    @Override public String iconTextDisplay(){return Integer.toString(air);}
    @Override public float iconFadePercent(){return 1f-air/(float)TearsRules.OXYGEN;}
    @Override public String desc(){return Messages.get(this,"desc",air,TearsRules.OXYGEN);}
    @Override public void onDeath(){Badges.validateDeathFromSuffocation();Dungeon.fail(this);}
    @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("air",air);b.put("suffocation",suffocation);}
    @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);air=b.getInt("air");suffocation=b.getInt("suffocation");}
}
