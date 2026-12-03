// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.levels;
import com.shatteredpixel.shatteredpixeldungeon.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.*;
import com.shatteredpixel.shatteredpixeldungeon.content.JasgContent;
import com.shatteredpixel.shatteredpixeldungeon.items.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.routes.RouteGame;
import com.watabou.noosa.audio.Music;
import com.watabou.utils.Random;
import java.util.*;
/** Open snowfields with staggered defensive lines and guaranteed clear lanes. */
public class JasgLevel extends Level {
    public static final int W=35,H=35;
    protected boolean arena(){return false;}
    protected int cell(int x,int y){return x+y*width();}
    @Override protected boolean build(){
        feeling=Feeling.NONE;setSize(W,H);
        for(int y=2;y<H-2;y++)for(int x=2;x<W-2;x++)map[cell(x,y)]=Random.Int(4)==0?Terrain.EMPTY_DECO:Terrain.EMPTY;
        // Short banks leave wide crossings through the central and outside lanes.
        if(!arena())for(int y=9;y<=25;y+=8)for(int x=5;x<=27;x++)if(x%9<3&&x!=17)map[cell(x,y)]=Terrain.WALL;
        int in=cell(4,4),out=exit();map[in]=Terrain.ENTRANCE;map[out]=Terrain.EXIT;
        LevelTransition t=new LevelTransition(this,in,LevelTransition.Type.REGULAR_ENTRANCE);transitions.add(t);
        RouteGame.bind(this,t,Dungeon.depth==JasgContent.FIRST?JasgContent.RETURN:JasgContent.up(Dungeon.depth));RouteGame.anchor(t,"entry");
        RouteGame.anchor(RouteGame.place(this,out,arena()?JasgContent.EXIT:JasgContent.down(Dungeon.depth)),"exit");return true;
    }
    @Override public int exit(){return cell(30,30);}
    public boolean clear(int c){return insideMap(c)&&passable[c]&&!solid[c]&&getTransition(c)==null&&findMob(c)==null&&heaps.get(c)==null;}
    public int free(int distance){ArrayList<Integer> cs=new ArrayList<>();for(int c=0;c<length();c++)if(clear(c)&&distance(c,entrance())>=distance&&distance(c,exit())>=2)cs.add(c);return cs.isEmpty()?-1:Random.element(cs);}
    protected void put(Mob m,int c){if(c>=0){m.pos=c;mobs.add(m);}}
    @Override public Mob createMob(){int roll=Random.Int(10);return roll<3?new JasgMobs.Strongman():roll<7?new JasgMobs.Thrower():new JasgMobs.AdvancedThrower();}
    @Override protected void createMobs(){
        // Fortifications are entities, with wide open lanes reserved around them.
        for(int y=7;y<=27;y+=5)for(int x=6;x<=28;x+=5){if(x==16||y==17)continue;int c=cell(x,y);if(clear(c)){JasgMobs.Fort f=Random.Int(3)==0?new JasgMobs.WoodFort():new JasgMobs.Fort();if(!(f instanceof JasgMobs.WoodFort))f.setStage(Random.IntRange(1,3));put(f,c);}}
        if(arena())put(new JasgMobs.Player(),cell(18,18));else for(int i=0;i<12;i++)put(createMob(),free(5));
    }
    @Override protected void createItems(){if(!arena()){for(Item item:itemsToSpawn){int c=free(3);if(c>=0)drop(item,c);}for(int i=0;i<4;i++){int c=free(3);if(c>=0)drop(Generator.randomUsingDefaults(),c);}}itemsToSpawn.clear();Blob.seed(entrance(),1,JasgMobs.SnowClock.class,this);}
    @Override public int mobLimit(){return 0;}
    @Override public boolean spawnMob(int n){return false;}
    @Override public Actor addRespawner(){return null;}
    @Override public int fallCell(boolean pit){return entrance();}
    @Override public String tilesTex(){return "environment/tiles_jasg.png";}
    @Override public String waterTex(){return Assets.Environment.WATER_SEWERS;}
    @Override public void playLevelMusic(){Music.INSTANCE.play("music/apd_jasg.ogg",true);}
}
