// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.levels;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.items.food.FrozenCarpaccio;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.utils.Random;
/** Regional terrain rules. Only initial generation freezes water. */
public final class FrozenEnvironment {
    private FrozenEnvironment() {}
    public static boolean applies(Level l){return l instanceof FrozenSewerLevel || l instanceof FrozenSewerBossLevel;}
    public static void generate(Level l){
        for(int p=0;p<l.length();p++){
            if(l.map[p]==Terrain.WATER) l.map[p]=Terrain.ICE;
            else if(l.map[p]==Terrain.STATUE || l.map[p]==Terrain.STATUE_SP) l.map[p]=Terrain.FREEZER;
        }
    }
    public static void freezeWater(int p){
        Level l=Dungeon.level;if(l!=null&&l.insideMap(p)&&l.map[p]==Terrain.WATER){Level.set(p,Terrain.ICE,l);GameScene.updateMap(p);}
    }
    public static void melt(int p){
        Level l=Dungeon.level;
        if(l!=null&&l.insideMap(p)&&l.map[p]==Terrain.ICE){Level.set(p,Terrain.WATER,l);GameScene.updateMap(p);}
    }
    public static boolean breakFreezer(Level l,int p){
        if(!applies(l)||!l.insideMap(p)||l.map[p]!=Terrain.FREEZER)return false;
        Level.set(p,Terrain.EMPTY,l);
        if(Random.Int(100)<15)l.drop(new FrozenCarpaccio(),p).sprite.drop();
        GameScene.updateMap(p);Dungeon.observe();return true;
    }
}
