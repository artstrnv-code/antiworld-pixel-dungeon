package com.shatteredpixel.shatteredpixeldungeon.levels;
import com.shatteredpixel.shatteredpixeldungeon.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.*;
import com.shatteredpixel.shatteredpixeldungeon.content.AncientContent;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.routes.RouteGame;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.items.*;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Food;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfStrength;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfUpgrade;
import com.watabou.utils.Random;
import java.util.*;
/** Shared route and generation adapter; native arena actors use the existing MultiCellBody contract. */
public abstract class AncientExpansionLevel extends AncientSewerLevel {
 protected int bossPos;protected int[] pylons=new int[0];
 protected abstract int kind();protected abstract String bossId();protected abstract Mob boss();
 @Override protected boolean build(){int in,out;
  if(arena()){int size=kind()==2?39:35;setSize(size,size);Arrays.fill(map,Terrain.WALL);
   for(int y=2;y<size-2;y++)for(int x=2;x<size-2;x++)map[x+y*size]=kind()==2?Terrain.STASIS_MAGMA:Terrain.EMPTY;
   in=size/2+3*size;out=size/2+(size-4)*size;bossPos=size/2+size/2*size;
   if(kind()==2){for(int y=2;y<size-2;y++)for(int x=2;x<size-2;x++)if(x%6==3||y%6==3)map[x+y*size]=Terrain.EMPTY;
    pylons=new int[]{5+5*size,size-6+5*size,5+(size-6)*size,size-6+(size-6)*size};
    for(int y=5;y<size-5;y+=7)for(int x=8;x<size-6;x+=8)if(Math.abs(x-size/2)>4)map[x+y*size]=Terrain.WALL;
    for(int p:pylons)map[p]=Terrain.EMPTY;
    for(int y=8;y<size-5;y++)for(int x=4;x<size-4;x++)if(map[x+y*size]==Terrain.STASIS_MAGMA&&Random.Int(5)==0)map[x+y*size]=Terrain.MAGMA;
   }else{for(int y=6;y<size-5;y+=8)for(int x=5;x<size-5;x+=9)map[x+y*size]=Terrain.WALL;}
  }else{RoomGraphAPI g=RoomGraphAPI.make(Random.Long(),kind());setSize(g.w,g.h);int[] types={Terrain.WALL,Terrain.EMPTY,Terrain.EMPTY,Terrain.STASIS_MAGMA,Terrain.STASIS_WATER,Terrain.STASIS_WATER_WILD,Terrain.STASIS_GRASS,Terrain.STASIS_SLUDGE,Terrain.STASIS_SLUDGE_WILD,Terrain.DOOR};
   for(int i=0;i<map.length;i++)map[i]=types[g.cells[i]];in=g.entry;out=g.exit;}
  map[in]=Terrain.ENTRANCE;map[out]=Terrain.EXIT;LevelTransition start=new LevelTransition(this,in,LevelTransition.Type.REGULAR_ENTRANCE);transitions.add(start);RouteGame.anchor(RouteGame.bind(this,start,AncientContent.up(Dungeon.depth)),"entry");
  if(Dungeon.depth==AncientContent.LAST)RouteGame.anchor(RouteGame.reserveExit(this,out,AncientContent.FUTURE),"exit");else{LevelTransition end=new LevelTransition(this,out,LevelTransition.Type.REGULAR_EXIT);transitions.add(end);RouteGame.anchor(RouteGame.bind(this,end,AncientContent.down(Dungeon.depth)),"exit");}return true;
 }
 @Override public int exit(){for(LevelTransition t:transitions)if(AncientContent.FUTURE.equals(t.forkReserved))return t.cell();return super.exit();}
 @Override public boolean activateTransition(Hero h,LevelTransition t){if(arena()&&t.cell()==exit()){if(!RouteGame.context().event("boss."+bossId()))return false;if(t.forkReserved!=null){GLog.i(Messages.get(AncientSewerBossLevel.class,"future"));return false;}}return super.activateTransition(h,t);}
 @Override protected void createMobs(){if(arena()){if(!RouteGame.context().event("boss."+bossId())){Mob m=boss();m.pos=bossPos;mobs.add(m);if(m instanceof AncientExpansionMobs.GreatMiner){((AncientExpansionMobs.GreatMiner)m).pylonCells=pylons;for(int p:pylons){AncientExpansionMobs.Pylon py=new AncientExpansionMobs.Pylon();py.pos=p;mobs.add(py);}}}return;}
  ArrayList<Integer> spots=free(true);Random.shuffle(spots);for(int i=0;i<mobLimit()&&!spots.isEmpty();i++){Mob m=createMob();m.pos=spots.remove(spots.size()-1);mobs.add(m);}
 }
 @Override protected void createItems(){if(arena()){itemsToSpawn.clear();return;}ArrayList<Item> stock=new ArrayList<>(itemsToSpawn);itemsToSpawn.clear();stock.add(new Food());if(Dungeon.depth%5==1||Dungeon.depth%5==3)stock.add(new PotionOfStrength());if(Dungeon.depth%5!=4&&!Dungeon.isChallenged(Challenges.NO_SCROLLS))stock.add(new ScrollOfUpgrade());for(int i=0;i<6;i++)stock.add(Generator.random());ArrayList<Integer> spots=free(false);Random.shuffle(spots);for(Item i:stock)if(i!=null&&!spots.isEmpty())drop(i,spots.remove(spots.size()-1));}
 @Override public void seal(){super.seal();playLevelMusic();}
 @Override public void unseal(){super.unseal();playLevelMusic();}
 @Override public Actor addRespawner(){return arena()?null:super.addRespawner();}
 @Override public boolean spawnMob(int n){return !arena()&&super.spawnMob(n);}
}
