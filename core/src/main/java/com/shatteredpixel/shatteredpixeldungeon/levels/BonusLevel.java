// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.levels;

import com.shatteredpixel.shatteredpixeldungeon.content.BonusRegionRules;
import com.shatteredpixel.shatteredpixeldungeon.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.BonusBlobs;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.*;
import com.shatteredpixel.shatteredpixeldungeon.difficulty.DifficultyAPI;
import com.shatteredpixel.shatteredpixeldungeon.items.*;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfUpgrade;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfExperience;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.PotionOfDivineInspiration;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.routes.RouteGame;
import com.shatteredpixel.shatteredpixeldungeon.tiles.SettlingSurface;
import com.watabou.noosa.audio.Music;
import com.watabou.utils.Random;
import java.util.*;

/** Single-floor optional challenges: connected layouts, independent loot, no native quest rooms. */
public abstract class BonusLevel extends Level {
    private int[] roomIds;
    public boolean sameRoom(int a,int b){return roomIds!=null&&a>=0&&b>=0&&a<roomIds.length&&b<roomIds.length&&roomIds[a]>0&&roomIds[a]==roomIds[b];}
    @Override public void storeInBundle(com.watabou.utils.Bundle b){super.storeInBundle(b);if(roomIds!=null)b.put("wp3_bonus_rooms",roomIds);}
    @Override public void restoreFromBundle(com.watabou.utils.Bundle b){super.restoreFromBundle(b);roomIds=b.contains("wp3_bonus_rooms")?b.getIntArray("wp3_bonus_rooms"):null;}
    protected abstract boolean flesh();
    protected abstract String id();
    @Override public String tilesTex(){return "environment/tiles_"+id()+".png";}
    @Override public String waterTex(){return flesh()?"environment/water4.png":"environment/water0.png";}
    @Override public void playLevelMusic(){Music.INSTANCE.play("music/apd_"+id()+".ogg",true);}
    @Override protected boolean build(){
        feeling=Feeling.NONE;setSize(BonusLayout.WIDTH,BonusLayout.HEIGHT);
        BonusLayout.Result result=BonusLayout.layout(flesh(),Random.Long());int[] layout=result.cells;roomIds=result.rooms;
        for(int cell=0;cell<layout.length;cell++){
            int tile=layout[cell];map[cell]=tile==BonusLayout.WALL?Terrain.WALL:tile==BonusLayout.SLUDGE?Terrain.CUSTOM_DECO_EMPTY:Terrain.EMPTY;
            if(tile==BonusLayout.SLUDGE||tile==BonusLayout.BRIDGE){SettlingSurface t=new SettlingSurface(tile==BonusLayout.BRIDGE);t.pos(cell,this);customTiles.add(t);}
        }
        int in=BonusLayout.ENTRY,out=BonusLayout.EXIT;map[in]=Terrain.ENTRANCE;map[out]=Terrain.EXIT;
        LevelTransition t=new LevelTransition(this,in,LevelTransition.Type.REGULAR_ENTRANCE);transitions.add(t);RouteGame.anchor(t,"entry");
        RouteGame.place(this,out,id()+".exit");return true;
    }
    private int free(){ArrayList<Integer> cells=new ArrayList<>();for(int p=0;p<length();p++)if(map[p]==Terrain.EMPTY&&findMob(p)==null&&heaps.get(p)==null&&distance(p,entrance())>4)cells.add(p);return cells.isEmpty()?-1:Random.element(cells);}
    @Override public Mob createMob(){
        if(!flesh())return Random.oneOf(new BonusMobs.DrownedRat(),DifficultyAPI.hard()?new BonusMobs.SlimySnail():new BonusMobs.Snail(),new BonusMobs.GnollSkeleton(),new BonusMobs.SewageSlime());
        return Random.oneOf(new BonusMobs.Leukocyte(),new BonusMobs.Phagocyte(),new BonusMobs.RedCell(),new BonusMobs.ATP(),new BonusMobs.Virus());
    }
    @Override protected void createMobs(){for(int i=0;i<DifficultyAPI.count(flesh()?BonusRegionRules.FLESH_MOBS:BonusRegionRules.TANK_MOBS);i++){int c=free();if(c<0)break;Mob m=createMob();m.pos=c;mobs.add(m);}}
    private void treasure(Item item){int c=free();if(c>=0){Heap h=drop(item,c);h.type=Heap.Type.CHEST;}}
    @Override protected void createItems(){itemsToSpawn.clear();if(flesh()){treasure(new PotionOfExperience());treasure(new PotionOfDivineInspiration());Blob.seed(entrance(),1,BonusBlobs.Pulse.class,this);}else {treasure(new ScrollOfUpgrade());Blob.seed(entrance(),1,BonusBlobs.SludgeClock.class,this);}for(int i=0;i<BonusRegionRules.EXTRA_CHESTS;i++)treasure(Generator.randomUsingDefaults());}
    @Override public int exit(){return BonusLayout.EXIT;}
    @Override public int mobLimit(){return 0;}
    @Override public boolean spawnMob(int n){return false;}
    @Override public Actor addRespawner(){return null;}
    @Override public int fallCell(boolean pit){return entrance();}
    @Override public void occupyCell(Char ch){super.occupyCell(ch);if(!flesh()&&ch.isAlive()&&!ch.flying&&map[ch.pos]==Terrain.CUSTOM_DECO_EMPTY&&ch==Dungeon.hero)Buff.affect(ch,BonusBuffs.CausticSlime.class).refresh();}
}
