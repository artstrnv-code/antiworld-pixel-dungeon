// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.content;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.levels.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.StandardRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.*;
import com.shatteredpixel.shatteredpixeldungeon.items.*;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.*;
import com.shatteredpixel.shatteredpixeldungeon.items.food.*;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.*;
import com.shatteredpixel.shatteredpixeldungeon.meta.MetaGame;
import com.shatteredpixel.shatteredpixeldungeon.routes.RouteRegistry;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.watabou.utils.Random;
import java.util.ArrayList;
/** Hard rewards and generation hooks; independent of current difficulty once unlocked. */
public final class Alpha81 {
    private Alpha81() {}
    public static final String CAULDRON="hard.great_cauldron", IMP="hard.ice_imp", MASK="hard.mask_shards", BANDIT="hard.blackest_bandit", CAPE="hard.cape", BEACON="hard.beacon", TRAPS="hard.returned_traps";
    public static final int CAULDRON_DEPTH=23;
    private static void reward(String id,String boss,int icon){MetaGame.registerHardUnlock(id,boss);Alpha71.ICONS.put(id,icon);}
    public static void register(){
        reward(CAULDRON,"goo",ItemSpriteSheet.GREAT_CAULDRON);
        reward(IMP,"ice_golem",ItemSpriteSheet.ICE_IMP);
        reward(MASK,"tengu",ItemSpriteSheet.MASK_SHARDS);
        reward(BANDIT,"harikoto",ItemSpriteSheet.BLACKEST_BANDIT);
        reward(CAPE,"dm300",ItemSpriteSheet.ARTIFACT_CAPE);
        reward(BEACON,"dwarf_king",ItemSpriteSheet.ARTIFACT_BEACON);
        reward(TRAPS,"yog",ItemSpriteSheet.RETURNED_TRAPS);
        ContentGame.registerCraftedItem("item.super_brewer",SuperBrewer.class);
        ContentGame.registerCraftedItem("item.super_food",SuperFood.class);
        ContentGame.registerCraftedItem("item.mask_shards",MaskShards.class);
        ContentGame.registerCraftedItem("item.hard_cape",CapeOfThorns.class);
        ContentGame.registerItem("item.lloyds_beacon",Generator.Category.ARTIFACT,LloydsBeacon.class,BEACON,8,RouteRegistry.always());
    }
    public static boolean opened(String id){return ContentGame.enabled() && ContentGame.unlockedForRun(id);}
    public static Mob replace(Mob m){
        if(m.getClass()==FrozenSlime.class && opened(IMP) && ContentGame.modRoll("hard_rare",.05f))return new IceImp();
        if(m.getClass()==AngryThief.class && opened(BANDIT) && ContentGame.modRoll("hard_rare",.05f))return new BlackestBandit();
        return m;
    }
    public static boolean greatCauldron(Level level,int cell){return level instanceof HallsLevel && Dungeon.depth==CAULDRON_DEPTH && opened(CAULDRON) && cell>=0 && cell<level.length() && level.map[cell]==Terrain.ALCHEMY;}
    private static ArrayList<Integer> emptyCells(Level level){
        ArrayList<Integer> cells=new ArrayList<>();
        for(int p=0;p<level.length();p++) if(level.insideMap(p) && level.map[p]==Terrain.EMPTY && (!(level instanceof RegularLevel) || ((RegularLevel)level).room(p) instanceof StandardRoom) && level.distance(level.entrance(),p)>3 && level.getTransition(p)==null && level.traps.get(p)==null && level.heaps.get(p)==null && level.findMob(p)==null && level.plants.get(p)==null) cells.add(p);
        Random.shuffle(cells);return cells;
    }
    private static boolean safePotCell(Level level,int p){
        int open=0;for(int d:new int[]{1,-1,level.width(),-level.width()}){
            int c=p+d;if(!level.insideMap(c))return false;
            if(level.map[c]==Terrain.DOOR||level.map[c]==Terrain.OPEN_DOOR||level.map[c]==Terrain.LOCKED_DOOR)return false;
            if(level.passable[c])open++;
        }return open>=3;
    }
    public static void afterGeneration(Level l){
        if(!(l instanceof RegularLevel || l instanceof RatCityLevel) || Dungeon.bossLevel() || !ContentGame.enabled())return;
        Level level=l;
        if(level instanceof HallsLevel && Dungeon.depth==CAULDRON_DEPTH && opened(CAULDRON)){
            boolean present=false;for(int terrain:level.map)if(terrain==Terrain.ALCHEMY){present=true;break;}
            if(!present){
                ArrayList<Integer> cells=emptyCells(level);
                // Prefer a wall-side cell in an ordinary room, away from doors and narrow passages.
                cells.removeIf(p->!safePotCell(level,p));
                if(!cells.isEmpty()){
                    int p=cells.get(0);Level.set(p,Terrain.ALCHEMY,level);
                    com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob.seed(p,1,com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Alchemy.class,level);
                }
            }
        }
        if(opened(TRAPS) && Random.Float()<.25f){
            ArrayList<Integer> cells=emptyCells(level);if(!cells.isEmpty()){
                int p=cells.get(0);Trap t;
                switch(Random.Int(3)){case 0:t=new ReturnedTraps.Snow();break;case 1:t=new ReturnedTraps.Rats();break;default:t=new ReturnedTraps.Rain();}
                Level.set(p,Terrain.SECRET_TRAP,level);level.setTrap(t,p).hide();
            }
        }
    }
}
