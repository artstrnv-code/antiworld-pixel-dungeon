package com.shatteredpixel.shatteredpixeldungeon.levels;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.effects.WalkingCityWakeEffect;

/** One entry point for all significant city events. Existing water/grass rules stay unchanged. */
public final class AncientCityEventAPI {
    public enum Reason { DEATH, BOMB, ARCANA, LIGHTNING }
    public static final int RADIUS=WalkingCityRules.WAKE_RADIUS;
    private AncientCityEventAPI(){}
    public static boolean inRange(int width,int origin,int cell){
        return WalkingCityRules.inWakeRange(width,origin,cell);
    }
    public static void wake(Level level,int origin,Reason reason){
        if(!(level instanceof WalkingCityLevel)||origin<0||origin>=level.length())return;
        boolean changed=false;
        for(int cell=0;cell<level.length();cell++){
            if(!inRange(level.width(),origin,cell))continue;
            boolean here=false;
            if(level.map[cell]==Terrain.STASIS_DOOR){
                // Bypass the ordinary setter's seal guard only for this authorized transition.
                level.map[cell]=Terrain.DOOR; level.updateCellFlags(cell); here=true;
            }
            Heap heap=level.heaps.get(cell);
            if(heap!=null&&heap.type==Heap.Type.STASIS_CHEST){
                heap.type=Heap.Type.CHEST;
                if(heap.sprite!=null)heap.sprite.link();
                here=true;
            }
            if(here){
                changed=true; GameScene.updateMap(cell);
                if(level==Dungeon.level&&level.heroFOV!=null&&level.heroFOV[cell]
                        && com.watabou.noosa.Game.scene() instanceof GameScene)WalkingCityWakeEffect.show(cell);
            }
        }
        if(changed){level.cleanWalls();if(level==Dungeon.level&&Dungeon.hero!=null&&Dungeon.hero.isAlive())Dungeon.observe();}
    }
}
