// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.world;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
public class SpeakingShadow extends SilentShadow {
    {spriteClass=WorldNPCSprites.SpeakingShadowArt.class;}
    @Override protected void talk(Hero hero){
        if(hero.heroClass==HeroClass.TAINTED_ROGUE){say("rogue");WorldPopulationIII.rewardShadow(this);}
        else if(hero.heroClass.name().startsWith("TAINTED_"))say("tainted");
        else say("ordinary");
    }
}
