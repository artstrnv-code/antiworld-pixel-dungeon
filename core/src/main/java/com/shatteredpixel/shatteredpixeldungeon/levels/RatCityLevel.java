// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.levels;

import com.shatteredpixel.shatteredpixeldungeon.difficulty.DifficultyAPI;
import com.shatteredpixel.shatteredpixeldungeon.difficulty.HardRules;

import com.shatteredpixel.shatteredpixeldungeon.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.*;
import com.shatteredpixel.shatteredpixeldungeon.content.RatCityContent;
import com.shatteredpixel.shatteredpixeldungeon.items.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.routes.RouteGame;
import com.watabou.utils.Random;
import java.util.*;

/** Connected islands on a randomized spanning tree; all walkable cells use original SPD tiles. */
public class RatCityLevel extends Level {
    { color1=0x6e5136; color2=0xc69b63; }
    @Override public String tilesTex(){return Assets.Environment.TILES_SEWERS;}
    @Override public String waterTex(){return Assets.Environment.WATER_SEWERS;}
    @Override public void playLevelMusic(){com.shatteredpixel.shatteredpixeldungeon.content.RegionMusic.play("rat_city",false);}
    protected void applyLayout(RatCityLayout layout){
        setSize(layout.width,layout.height);
        int[] terrain={Terrain.WALL,Terrain.CHASM,Terrain.EMPTY_SP,Terrain.EMPTY,Terrain.BOOKSHELF};
        for(int p=0;p<length();p++)map[p]=terrain[layout.tiles[p]];
    }
    protected void stairs(int entry,int exit){
        map[entry]=Terrain.ENTRANCE; map[exit]=Terrain.EXIT;
        LevelTransition a=new LevelTransition(this,entry,LevelTransition.Type.REGULAR_ENTRANCE);
        LevelTransition b=new LevelTransition(this,exit,LevelTransition.Type.REGULAR_EXIT);
        transitions.add(a);transitions.add(b);
        RouteGame.anchor(RouteGame.bind(this,a,Dungeon.depth==6?RatCityContent.RETURN:RatCityContent.up(Dungeon.depth)),"entry");
        RouteGame.anchor(RouteGame.bind(this,b,Dungeon.depth==10?RatCityContent.CAVES:RatCityContent.down(Dungeon.depth)),"exit");
    }
    @Override protected boolean build(){
        RatCityLayout layout=RatCityLayout.normal(Random.Long());
        applyLayout(layout);stairs(layout.entry,layout.exit);return true;
    }
    private boolean hasStairs(int p){for(LevelTransition t:transitions)if(t.inside(cellToPoint(p)))return true;return false;}
    protected ArrayList<Integer> freeCells(boolean avoidEntry,boolean avoidHeaps){
        ArrayList<Integer> cells=new ArrayList<>();
        for(int p=0;p<length();p++) if(insideMap(p)&&!isRegionalSpecial(p)&&passable[p]&&!pit[p]&&findMob(p)==null
                && !hasStairs(p) && (!avoidHeaps||heaps.get(p)==null)
                && (!avoidEntry||distance(p,entrance())>=5)) cells.add(p);
        return cells;
    }
    @Override public Mob createMob(){return newCityMob();}
    public static Mob newCityMob(){
        int r=Random.Int(100);
        Mob mob=r<42?new Rat():r<52?new Albino():r<77?new RatArcher():new RatMage();
        mob.maxLvl=12; return mob;
    }
    @Override public void restoreFromBundle(com.watabou.utils.Bundle b){
        super.restoreFromBundle(b);
        restoreCityRats(mobs);
    }
    public static void restoreCityRats(Iterable<Mob> mobs){
        for(Mob m:mobs)if(m instanceof Rat && !(m instanceof Multirat.SwarmRat) && !(m instanceof Multirat.SwarmAlbino))m.maxLvl=12;
    }
    @Override public int mobLimit(){return DifficultyAPI.count(9+Dungeon.depth-6);}
    @Override protected void createMobs(){
        ArrayList<Integer> cells=freeCells(true,false); Random.shuffle(cells);
        for(int i=0;i<mobLimit()&&!cells.isEmpty();i++){
            Mob m=com.shatteredpixel.shatteredpixeldungeon.content.HardBestiary.replace(this,createMob());rollForChampion(m);
            int index=cells.size()-1;
            if(Char.hasProp(m,Char.Property.LARGE))while(index>=0&&!openSpace[cells.get(index)])index--;
            if(m instanceof com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Alpha25Mobs.SleepingGuardian){while(index>=0&&!com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Alpha25Mobs.SleepingGuardian.safeCell(this,cells.get(index)))index--;}
            if(index>=0){m.pos=cells.remove(index);mobs.add(m);}
        }
    }
    @Override protected void createItems(){
        ArrayList<Integer> cells=freeCells(false,true);Random.shuffle(cells);
        ArrayList<Item> items=new ArrayList<>(itemsToSpawn);
        Item shard=com.shatteredpixel.shatteredpixeldungeon.content.Alpha71.randomShard(); if(shard!=null)items.add(shard);
        if(com.shatteredpixel.shatteredpixeldungeon.content.Alpha81.opened(com.shatteredpixel.shatteredpixeldungeon.content.Alpha81.MASK) && Random.Float()<.08f)items.add(new com.shatteredpixel.shatteredpixeldungeon.items.quest.MaskShards());
        for(int i=0;i<DifficultyAPI.count(4);i++)items.add(Generator.random());
        for(Item item:items)if(item!=null&&!cells.isEmpty())drop(item,cells.remove(cells.size()-1));
        itemsToSpawn.clear();
    }
    @Override public int fallCell(boolean pitRoom){
        // A fall is a genuine floor transition; land on a safe platform, not another pit.
        ArrayList<Integer> cells=freeCells(false,false);
        return cells.isEmpty()?entrance():Random.element(cells);
    }
}
