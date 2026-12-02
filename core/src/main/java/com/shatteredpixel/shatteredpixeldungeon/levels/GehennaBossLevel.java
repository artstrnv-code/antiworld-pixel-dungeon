// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.levels;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.*;
import com.shatteredpixel.shatteredpixeldungeon.content.RegionMusic;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.*;
public class GehennaBossLevel extends PrisonBossLevel {
 @Override public String tilesTex(){return "environment/tiles_gehenna.png";}
 @Override public String waterTex(){return "environment/water_gehenna.png";}
 @Override protected Tengu createBoss(){return new Harikoto();}
 @Override protected Trap arenaTrap(){return new HarikotoFireTrap();}
 @Override public void playLevelMusic(){RegionMusic.play("gehenna",state()==State.FIGHT_START||state()==State.FIGHT_ARENA);}
}
