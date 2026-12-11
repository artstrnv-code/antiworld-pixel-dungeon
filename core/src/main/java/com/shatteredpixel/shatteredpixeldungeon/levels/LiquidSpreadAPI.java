package com.shatteredpixel.shatteredpixeldungeon.levels;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
/** One-shot, eight-neighbour flood. Never replaces doors, stairs or traps. Nearby dormant liquid wakes without chaining. */
public final class LiquidSpreadAPI {
    private LiquidSpreadAPI(){}
    public static boolean floodable(int terrain){return (terrain>=Terrain.STASIS_WATER&&terrain<=Terrain.STASIS_SLUDGE_WILD)||terrain==Terrain.WATER||terrain==Terrain.ANCIENT_SLUDGE||terrain==Terrain.EMPTY||terrain==Terrain.EMPTY_SP||terrain==Terrain.EMPTY_DECO||terrain==Terrain.ANCIENT_BANK_H||terrain==Terrain.ANCIENT_BANK_V||terrain==Terrain.ANCIENT_WALKWAY;}
    public static void spread(Level l,int cell,int liquid){
        for(int n:AncientGeometry.neighbors8(l.width(),l.height(),cell)){
            if(floodable(l.map[n])&&!l.solid[n]&&!l.pit[n]&&l.getTransition(n)==null&&l.traps.get(n)==null&&l.plants.get(n)==null&&!l.isRegionalSpecial(n)){
                Level.set(n,liquid,l);GameScene.updateMap(n);
            }
        }
    }
}
