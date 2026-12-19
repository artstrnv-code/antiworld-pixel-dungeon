// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.levels;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.LoreFixture;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.watabou.noosa.audio.Music;
import java.util.Arrays;

/** A fixed deserted memory, not an ordinary floor or an accessible staircase. */
public class ArchaeologyMemoryLevel extends Level {
    @Override public String tilesTex(){return Assets.Environment.TILES_CAVES;}
    @Override public String waterTex(){return Assets.Environment.WATER_CAVES;}
    @Override public void playLevelMusic(){Music.INSTANCE.stop();}
    @Override protected boolean build(){
        setSize(31,31);viewDistance=3;Arrays.fill(map,Terrain.WALL);
        for(int y=1;y<30;y++)for(int x=1;x<30;x++)map[x+y*width()]=Terrain.EMPTY;
        // Broken masonry and empty aisles. Each statue is reachable from the central arrival.
        for(int y=5;y<26;y+=5)for(int x=5;x<26;x+=5)if((x+y)%3==0)map[x+y*width()]=Terrain.WALL;
        int entry=15+15*width();map[entry]=Terrain.EMPTY;
        transitions.add(new LevelTransition(this,entry,LevelTransition.Type.REGULAR_ENTRANCE));
        int[] statues={5+5*width(),25+8*width(),15+25*width()};
        for(int i=0;i<3;i++){map[statues[i]]=Terrain.EMPTY;LoreFixture f=new LoreFixture(LoreFixture.MEMORY_STATUE,i);f.pos=statues[i];mobs.add(f);}
        return true;
    }
    @Override public boolean activateTransition(Hero h,LevelTransition t){return false;}
    @Override public com.watabou.noosa.Group addVisuals(){
        com.watabou.noosa.Group group=super.addVisuals();
        for(int y=1;y<30;y+=4)for(int x=1;x<30;x+=4){
            com.watabou.noosa.Image mist=new com.watabou.noosa.Image("environment/apd_archaeology_mist.png");
            mist.x=x*16-8;mist.y=y*16-8;mist.alpha(.48f);group.add(mist);
        }
        return group;
    }
    @Override public int mobLimit(){return 0;}
    @Override public Mob createMob(){return null;}
    @Override public Actor addRespawner(){return null;}
    @Override protected void createMobs(){}
    @Override protected void createItems(){itemsToSpawn.clear();}
}
