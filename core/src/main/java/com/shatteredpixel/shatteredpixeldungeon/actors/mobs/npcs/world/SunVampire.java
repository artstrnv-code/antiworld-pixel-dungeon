// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.world;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
public class SunVampire extends WorldNPC {
    {spriteClass=WorldNPCSprites.SunVampireArt.class;}
    @Override protected void talk(Hero hero){WorldPopulationIII.meetSun(this,hero);}
}
