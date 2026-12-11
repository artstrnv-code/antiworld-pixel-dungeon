// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.world;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.world.PlasticMagnet;
import com.watabou.utils.Bundle;
public class FreedCubeMan extends WorldNPC {
    private boolean rewarded;
    {spriteClass=WorldNPCSprites.FreedCubeManArt.class;}
    @Override protected void talk(Hero hero){
        if(!rewarded){rewarded=true;say("thanks");give(new PlasticMagnet());}
        else say("after");
    }
    @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("wp3_rewarded",rewarded);}
    @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);rewarded=b.getBoolean("wp3_rewarded");}
}
