package com.shatteredpixel.shatteredpixeldungeon.tiles;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.tainted.CrownRules;
import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.levels.*;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.noosa.Tilemap;
import com.watabou.utils.Bundle;
import java.util.ArrayList;
/** Permanent floor-local object. Its production timer and position are part of the floor save. */
public class CrownSurface extends CustomTilemap {
    public static final int VENT=0,TABLET=1,FUNGAL_BOMB=2;
    private int kind,turns,frame;private float elapsed;
    public CrownSurface(){configure();}
    private CrownSurface(int kind){this.kind=kind;configure();}
    private void configure(){texture=kind==FUNGAL_BOMB?"environment/apd32_fungal_bomb.png":kind==VENT?"environment/apd_vespene_vent.png":"environment/apd_shadow_tablet.png";}
    @Override public Tilemap create(){Tilemap t=super.create();t.map(new int[]{0},1);return t;}
    public void animate(float dt){if(vis==null||!vis.alive)return;elapsed+=dt;if(elapsed>=.2f){elapsed=0;frame=kind==FUNGAL_BOMB?(turns<5?0:turns<8?1:2):(frame+1)%3;vis.map(new int[]{frame},1);}}
    private int cell(Level l){return tileX+tileY*l.width();}
    public static boolean canPlace(Level l,int p,int kind){
        if(!l.insideMap(p)||!l.passable[p]||l.solid[p]||l.pit[p]||l.water[p]||(Actor.findChar(p)!=null&&!(kind==VENT&&Actor.findChar(p)==Dungeon.hero)))return false;
        int tile=l.map[p];if(tile==Terrain.ENTRANCE||tile==Terrain.ENTRANCE_SP||tile==Terrain.EXIT||tile==Terrain.UNLOCKED_EXIT||tile==Terrain.DOOR||tile==Terrain.OPEN_DOOR)return false;
        for(CustomTilemap t:l.customTiles)if(t instanceof CrownSurface&&((CrownSurface)t).cell(l)==p)return false;
        return true;
    }
    public static void place(int p,int kind){
        Level l=Dungeon.level;CrownSurface t=new CrownSurface(kind);t.pos(p,l);l.customTiles.add(t);GameScene.add(t,false);
        if(!l.blobs.containsKey(Clock.class))GameScene.add(Blob.seed(p,1,Clock.class));
    }
    private void tick(Level l){
        int p=cell(l);if(!l.insideMap(p))return;
        if(kind!=FUNGAL_BOMB&&(l.solid[p]||l.pit[p]))return;
        if(kind==FUNGAL_BOMB){
            if(++turns>=com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.tainted.Crown32Rules.BOMB_TURNS){
                l.customTiles.remove(this);if(vis!=null)vis.killAndErase();
                com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.tainted.Crown32.explode(p);
            }
            return;
        }
        if(++turns<(kind==VENT?CrownRules.VENT_INTERVAL:CrownRules.TABLET_INTERVAL))return;turns=0;
        if(kind==VENT){CrownGas.emit(l,p);}
        else {
            Item potion=Generator.randomUsingDefaults(Generator.Category.POTION);
            if(potion!=null&&!Challenges.isItemBlocked(potion))l.drop(potion,p).sprite.drop();
        }
    }
    @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("kind",kind);b.put("turns",turns);}
    @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);kind=b.getInt("kind");turns=b.getInt("turns");configure();}
    /** Actor lives in the level's native blob collection. Unloaded levels do not tick. */
    public static class Clock extends Blob {
        @Override public boolean act(){spend(TICK);Level l=Dungeon.level;if(l!=null)for(CustomTilemap t:new ArrayList<>(l.customTiles))if(t instanceof CrownSurface)((CrownSurface)t).tick(l);return true;}
    }
}
