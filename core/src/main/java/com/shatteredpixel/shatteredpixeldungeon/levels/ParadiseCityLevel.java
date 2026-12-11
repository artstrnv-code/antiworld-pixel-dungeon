package com.shatteredpixel.shatteredpixeldungeon.levels;
import com.shatteredpixel.shatteredpixeldungeon.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.*;
import com.shatteredpixel.shatteredpixeldungeon.content.AncientContent;
import com.shatteredpixel.shatteredpixeldungeon.routes.RouteGame;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Random;
/** Irregular floating islands with expendable cloud routes. */
public class ParadiseCityLevel extends AncientExpansionLevel {
 protected int kind(){return 4;}protected String bossId(){return "paradise_city";}protected Mob boss(){throw new IllegalStateException("Floor 35 not designed");}
 @Override public String tilesTex(){return "environment/tiles_paradise_city.png";}
 @Override public String waterTex(){return Assets.Environment.WATER_SEWERS;}
 @Override public void playLevelMusic(){com.watabou.noosa.audio.Music.INSTANCE.play(Assets.Music.PARADISE_CITY,true);}
 @Override protected boolean build(){SkyIslandGraphAPI g=new SkyIslandGraphAPI(Random.Long());setSize(g.w,g.h);int[] t={Terrain.CHASM,Terrain.EMPTY,Terrain.SKY_CLOUD,Terrain.SKY_AIR,Terrain.SKY_LILY,Terrain.SKY_SPENT_LILY};for(int p=0;p<length();p++)map[p]=t[g.cells[p]];
  // Solid outer boundary keeps native pathfinding and tile stitching in bounds.
  for(int p=0;p<length();p++)if(p%width()==0||p%width()==width()-1||p/width()==0||p/width()==height()-1)map[p]=Terrain.WALL;
  map[g.entry]=Terrain.ENTRANCE;map[g.exit]=Terrain.EXIT;
  LevelTransition a=new LevelTransition(this,g.entry,LevelTransition.Type.REGULAR_ENTRANCE);transitions.add(a);RouteGame.anchor(RouteGame.bind(this,a,AncientContent.up(Dungeon.depth)),"entry");
  if(Dungeon.depth==AncientContent.LAST)RouteGame.anchor(RouteGame.reserveExit(this,g.exit,AncientContent.FUTURE),"exit");else{LevelTransition b=new LevelTransition(this,g.exit,LevelTransition.Type.REGULAR_EXIT);transitions.add(b);RouteGame.anchor(RouteGame.bind(this,b,AncientContent.down(Dungeon.depth)),"exit");}return true;
 }
 @Override public Mob createMob(){switch(Random.Int(5)){case 0:return new ParadiseCityMobs.Spirit();case 1:return new ParadiseCityMobs.Guard();case 2:return new ParadiseCityMobs.Snomancer();case 3:return new ParadiseCityMobs.Jumper();default:return new ParadiseCityMobs.Ghost();}}
 /** Cloud loss is intentional, even when it cuts off the last route. */
 public boolean collapse(int p,boolean heroDeparture){int next=SkyIslandGraphAPI.collapse(map[p],Terrain.SKY_CLOUD,Terrain.CHASM);if(next==map[p])return false;TemporalStasisAPI.change(this,p,next);return true;}
 public void wakeAir(int p){if(map[p]!=Terrain.SKY_AIR)return;TemporalStasisAPI.change(this,p,Terrain.EMPTY);for(int dy=-1;dy<=1;dy++)for(int dx=-1;dx<=1;dx++){int n=p+dx+dy*width();if(!insideMap(n))continue;if(map[n]==Terrain.SKY_CLOUD)collapse(n,false);else if(map[n]==Terrain.SKY_LILY)TemporalStasisAPI.change(this,n,Terrain.SKY_SPENT_LILY);}Dungeon.observe();}
 /** A lily selects among the nearest destination islands, never a cloud. */
 public int nearestIsland(int from){int best=Integer.MAX_VALUE,result=-1;for(int p=0;p<length();p++)if(map[p]==Terrain.EMPTY&&Actor.findChar(p)==null&&distance(from,p)>=8&&distance(from,p)<best){best=distance(from,p);result=p;}return result;}
 @Override public void restoreFromBundle(com.watabou.utils.Bundle b){super.restoreFromBundle(b);if(Dungeon.depth==34)for(LevelTransition t:transitions)if(AncientContent.FUTURE.equals(t.forkReserved)){t.forkReserved=null;t.type=LevelTransition.Type.REGULAR_EXIT;RouteGame.anchor(RouteGame.bind(this,t,AncientContent.down(34)),"exit");}}
 @Override public void occupyCell(Char c){super.occupyCell(c);if(!c.isAlive()||c!=Dungeon.hero)return;int p=c.pos;if(map[p]==Terrain.SKY_AIR)wakeAir(p);if(map[p]==Terrain.SKY_LILY){int dst=nearestIsland(p);if(dst>=0){TemporalStasisAPI.change(this,p,Terrain.SKY_SPENT_LILY);com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation.appear(c,dst);Dungeon.observe();}}}
 @Override public boolean activateTransition(com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero h,LevelTransition t){if(AncientContent.FUTURE.equals(t.forkReserved)){GLog.i(Messages.get(AncientSewerBossLevel.class,"future"));return false;}return super.activateTransition(h,t);}
 @Override public String tileName(int t){if(t>=Terrain.SKY_CLOUD&&t<=Terrain.SKY_SPENT_LILY)return Messages.get(this,"sky_"+t);return super.tileName(t);}
 @Override public String tileDesc(int t){if(t>=Terrain.SKY_CLOUD&&t<=Terrain.SKY_SPENT_LILY)return Messages.get(this,"sky_desc_"+t);return super.tileDesc(t);}
}
