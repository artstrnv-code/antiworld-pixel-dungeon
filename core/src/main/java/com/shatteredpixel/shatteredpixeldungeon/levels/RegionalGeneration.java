// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.levels;
import com.shatteredpixel.shatteredpixeldungeon.levels.builders.RegionalBuilder;
import com.watabou.utils.Random;
import com.shatteredpixel.shatteredpixeldungeon.levels.builders.DungeonStructureBuilder;
import java.util.ArrayList;

/** Adapter between pure layouts and existing Level generation hooks. */
public final class RegionalGeneration {
    private RegionalGeneration(){}
    public static RegionalBuilder.Layout build(Level l,RegionalBuilder.Profile profile,int ground){return paint(l,DungeonStructureBuilder.build(profile,Random::Int),ground);}
    public static RegionalBuilder.Layout paint(Level l,RegionalBuilder.Layout layout,int ground){
        l.setSize(layout.width,layout.height);for(int i=0;i<layout.open.length;i++)if(layout.open[i])l.map[i]=ground;
        for(int c:layout.cover)if(!layout.open[c]){
            if(l instanceof AlienLevel)l.map[c]=Terrain.ALIEN_SHELF;
            else if(l instanceof SaucerLevel)l.map[c]=Terrain.SAUCER_PANEL;
        }
        for(int c:layout.gardenPools)if(layout.open[c])l.map[c]=Terrain.WATER;
        for(int c:layout.gardenHedges)if(layout.open[c])l.map[c]=Terrain.HIGH_GRASS;
        for(int c:layout.gardenPaths)if(layout.open[c])l.map[c]=Terrain.EMPTY;
        for(int c:layout.doors)l.map[c]=Terrain.DOOR;return layout;
    }
    /** A solid fixture can be added only if the entire ordinary floor remains connected. */
    public static void fixture(Level l,RegionalBuilder.Layout layout,int c,int terrain){
        if(layout.protectedCell(c)||!layout.open[c]||l.map[c]!=Terrain.EMPTY)return;
        if((Terrain.flags[terrain]&Terrain.SOLID)==0){l.map[c]=terrain;return;}
        layout.open[c]=false;
        if(layout.connected()){l.map[c]=terrain;layout.reserveCell(c);}else layout.open[c]=true;
    }
    public static int exit(Level l,int legacy){for(int i=0;i<l.length();i++)if(l.map[i]==Terrain.EXIT)return i;return legacy;}
    public static int population(Level l,int base,int oldArea){int area=0;for(int t:l.map)if(t==Terrain.EMPTY||t==Terrain.EMPTY_DECO||t==Terrain.WATER||t==Terrain.GRASS||t==Terrain.HIGH_GRASS)area++;return Math.max(base,Math.min(base*2,Math.round(base*(float)Math.sqrt((double)area/oldArea))));}
    public static boolean ordinary(Level l,int c){return l.insideMap(c)&&!l.isRegionalSpecial(c);}
    public static int free(Level l,int minDistance){ArrayList<Integer> cells=new ArrayList<>();for(int c=0;c<l.length();c++)if(ordinary(l,c)&&l.passable[c]&&!l.solid[c]&&!l.pit[c]&&l.getTransition(c)==null&&l.findMob(c)==null&&l.heaps.get(c)==null&&l.traps.get(c)==null&&l.plants.get(c)==null&&l.distance(c,l.entrance())>=minDistance&&DinosaurTerrain.at(l,c)==null)cells.add(c);return cells.isEmpty()?-1:Random.element(cells);}
}
