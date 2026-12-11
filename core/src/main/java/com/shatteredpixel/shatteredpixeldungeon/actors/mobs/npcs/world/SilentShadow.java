// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.world;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.watabou.utils.Bundle;
/** Neutral roaming residents deliberately never acquire combat targets. */
public class SilentShadow extends WorldNPC {
    private int destination=-1;
    {spriteClass=WorldNPCSprites.SilentShadowArt.class;}
    @Override public boolean heroShouldInteract(){return true;}
    @Override public boolean isImmune(Class effect){return true;}
    @Override protected void talk(Hero hero){say("silence");}
    @Override protected boolean act(){
        observeNPC();
        if(destination<0||destination==pos)destination=Dungeon.level.randomDestination(this);
        if(!stepToward(destination)){destination=-1;spend(TICK);}
        return true;
    }
    @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("wp3_destination",destination);}
    @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);destination=b.contains("wp3_destination")?b.getInt("wp3_destination"):-1;}
}
