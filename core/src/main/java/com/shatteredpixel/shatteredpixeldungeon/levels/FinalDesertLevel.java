package com.shatteredpixel.shatteredpixeldungeon.levels;
import com.shatteredpixel.shatteredpixeldungeon.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.*;
import com.shatteredpixel.shatteredpixeldungeon.content.*;
import com.shatteredpixel.shatteredpixeldungeon.items.*;
import com.shatteredpixel.shatteredpixeldungeon.items.food.DesertRoot;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHealing;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.elixirs.ElixirOfHoneyedHealing;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.routes.RouteGame;
import com.watabou.utils.*;
import java.util.ArrayList;
import java.util.Arrays;
/** 36–37: empty desert; 38–39: vast dark crypt; 40: final encounter, no victory stair. */
public class FinalDesertLevel extends AncientExpansionLevel {
 private boolean crypt,terminal;private int generatedBoss;
 private int[] stairs=new int[0],chambers=new int[0];
 public boolean crypt(){return crypt;}
 @Override protected int kind(){return 5;}@Override protected String bossId(){return "ancient_djinn";}@Override protected Mob boss(){return new AncientDjinn();}
 @Override protected boolean arena(){return terminal;}
 public boolean terminal(){return terminal;}
 @Override public String tilesTex(){return "environment/tiles_final_desert.png";}@Override public String waterTex(){return Assets.Environment.WATER_CAVES;}
 @Override public void playLevelMusic(){if(terminal){for(Mob m:mobs)if(m instanceof AncientDjinn&&((AncientDjinn)m).surrendered()){com.watabou.noosa.audio.Music.INSTANCE.stop();return;}}com.watabou.noosa.audio.Music.INSTANCE.play(terminal?Assets.Music.ANCIENT_DJINN:crypt?Assets.Music.ANCIENT_CRYPT:Assets.Music.ENCHANTED_DESERT,true);}
 @Override protected boolean build(){crypt=Dungeon.depth==38||Dungeon.depth==39;terminal=Dungeon.depth==40;int in,out;
  if(terminal){int n=51;setSize(n,n);Arrays.fill(map,Terrain.WALL);for(int y=1;y<n-1;y++)for(int x=1;x<n-1;x++)map[x+y*n]=Terrain.DESERT_SAND;in=n/2+4*n;out=-1;bossPos=n/2+15*n;generatedBoss=bossPos;}
  else{FinalRegionLayout g=new FinalRegionLayout(Random.Long(),crypt);setSize(g.w,g.h);int[] t={Terrain.WALL,Terrain.DESERT_SAND,Terrain.FROZEN_DUNE,Terrain.FROZEN_MIRAGE,Terrain.CRYPT_FLOOR,Terrain.CRYPT_SAND};for(int p=0;p<length();p++)map[p]=t[g.cells[p]];in=g.entry;out=g.exit;stairs=g.exits;chambers=g.chambers;if(crypt)viewDistance=3;else viewDistance=12;}
  map[in]=Terrain.ENTRANCE;LevelTransition a=new LevelTransition(this,in,LevelTransition.Type.REGULAR_ENTRANCE);transitions.add(a);RouteGame.anchor(RouteGame.bind(this,a,AncientContent.up(Dungeon.depth)),"entry");
  if(out>=0){for(int i=0;i<stairs.length;i++){int cell=stairs[i];map[cell]=Terrain.EXIT;LevelTransition b=new LevelTransition(this,cell,LevelTransition.Type.REGULAR_EXIT);transitions.add(b);RouteGame.anchor(RouteGame.bind(this,b,AncientContent.down(Dungeon.depth)),i==0?"exit":"exit_"+i);}}return true;}
 @Override public int exit(){return terminal?entrance():super.exit();}
 @Override public int mobLimit(){return 0;}@Override public Mob createMob(){return null;}
 @Override protected void createMobs(){if(terminal){for(Mob existing:mobs)if(existing instanceof AncientDjinn)return;Mob m=boss();m.pos=width()/2+15*width();mobs.add(m);}}
 @Override public Actor addRespawner(){return null;}@Override public boolean spawnMob(int n){return false;}
 private ArrayList<Integer> spots(){ArrayList<Integer> a=new ArrayList<>();for(int p=0;p<length();p++)if(map[p]==Terrain.DESERT_SAND||map[p]==Terrain.CRYPT_FLOOR||map[p]==Terrain.CRYPT_SAND)a.add(p);Random.shuffle(a);return a;}
 @Override protected void createItems(){itemsToSpawn.clear();if(terminal)return;ArrayList<Integer> a=spots();if(crypt){
  // The former 100 chambers are now 500 candidates. Supply each with a chest.
  int stocked=0;for(int cell:chambers)if(map[cell]==Terrain.CRYPT_FLOOR||map[cell]==Terrain.CRYPT_SAND){Heap heap=drop(new ElixirOfHoneyedHealing(),cell);heap.type=Heap.Type.CHEST;stocked++;}
  int remaining=Math.max(0,800-stocked);for(int i=0;i<remaining;i++)drop(new ElixirOfHoneyedHealing(),a.remove(a.size()-1));
  for(int i=0;i<102;i++)drop(new PotionOfHealing(),a.remove(a.size()-1));
  // Reserve copies near the entrance and each exit. Remaining copies are scattered independently.
  int[] ids=ProphecyCoverageAPI.selection(Dungeon.seed,Dungeon.depth);for(int copy=0;copy<5;copy++)for(int i=0;i<ids.length;i++){
   int cell=-1;if(copy==0){int anchor=i% (stairs.length+1)==0?entrance():stairs[(i%(stairs.length+1))-1];cell=nearRecord(anchor);if(cell>=0&&!a.contains(cell))cell=-1;}
   if(cell>=0)a.remove(Integer.valueOf(cell));else cell=a.remove(a.size()-1);drop(new ProphecyRecord(ids[i]),cell);}
  }else for(int i=0;i<90;i++)drop(new DesertRoot(),a.remove(a.size()-1));}
 /** Select nearby free floor by traversing maze corridors, not through walls. */
 private int nearRecord(int anchor){boolean[] seen=new boolean[length()];java.util.ArrayDeque<Integer> queue=new java.util.ArrayDeque<>();queue.add(anchor);seen[anchor]=true;
  while(!queue.isEmpty()){int p=queue.remove();if(distance(anchor,p)>=2&&(map[p]==Terrain.CRYPT_FLOOR||map[p]==Terrain.CRYPT_SAND)&&heaps.get(p)==null)return p;
   for(int n:AncientGeometry.neighbors8(width(),height(),p))if(!seen[n]&&!solid[n]&&passable[n]){seen[n]=true;queue.add(n);}}return -1;
 }
 /** The route stays registered for save validation, but is visibly buried and cannot be used. */
 public void sealTerminalEntrance(){if(terminal)TemporalStasisAPI.change(this,entrance(),Terrain.BURIAL_DEEP);}
 /** Post-surrender world time advances normally. Each ring takes four turns to accumulate. */
 public void burial(int tick){if(!terminal||!Dungeon.hero.isAlive())return;int w=width(),h=height(),hero=Dungeon.hero.pos;boolean changed=false;
  // Previously occupied cells solidify when vacated.
  for(int y=1;y<h-1;y++)for(int x=1;x<w-1;x++){int p=x+y*w,stage=FinalHazardRules.sandStage(w,h,p,tick);if(stage==0)continue;
   int t=stage==1?Terrain.BURIAL_SHALLOW:stage==2||Actor.findChar(p)!=null?Terrain.BURIAL_DEEP:Terrain.BURIAL_WALL;
   if(getTransition(p)!=null)t=Terrain.BURIAL_DEEP;
   if(map[p]!=t){Level.set(p,t,this);changed=true;}}
  if(changed)com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene.updateMap();
  if(FinalHazardRules.sandStage(w,h,hero,tick)>=3)Dungeon.hero.damage(Math.max(1,Dungeon.hero.HT/8),new FinalHazardAPI.Sandfall());
  if(Dungeon.hero.isAlive()){for(int p:FinalHazardRules.square(w,h,hero,3))if(heroFOV[p]&&Math.floorMod(p+tick,9)==0)com.shatteredpixel.shatteredpixeldungeon.effects.FinalHazardEffect.showDirected("djinn_wind",p,1,0);Dungeon.observe();}
 }
 @Override public void occupyCell(Char c){super.occupyCell(c);if(!terminal&&c==Dungeon.hero&&c.isAlive()&&!c.flying&&map[c.pos]==Terrain.FROZEN_DUNE&&c.buff(Avalanche.class)==null)trigger(c);}
 private void trigger(Char c){int p=c.pos;int dx=Random.Int(3)-1,dy=Random.Int(3)-1;if(dx==0&&dy==0)dy=1;int[] zone=FinalHazardRules.band(width(),height(),p,dx,dy,7,1);if(!FinalHazardAPI.canWarn(zone,3))return;TemporalStasisAPI.change(this,p,Terrain.DESERT_SAND);Avalanche b=Buff.affect(c,Avalanche.class);b.cells=zone;b.dx=dx;b.dy=dy;b.turns=3;b.depth=Dungeon.depth;FinalHazardAPI.warn(zone,4,"warn_avalanche",dx,dy);}
 @Override public boolean activateTransition(Hero h,LevelTransition t){return !terminal&&super.activateTransition(h,t);}
 @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("final_crypt",crypt);b.put("final_terminal",terminal);}
 @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);crypt=b.getBoolean("final_crypt");terminal=b.getBoolean("final_terminal");viewDistance=crypt?3:terminal?8:12;}
 @Override public String tileName(int tile){switch(tile){case Terrain.DESERT_SAND:return "Песок";case Terrain.FROZEN_DUNE:return "Застывшая дюна";case Terrain.FROZEN_MIRAGE:return "Застывший мираж";case Terrain.CRYPT_FLOOR:return "Каменный пол";case Terrain.CRYPT_SAND:return "Песчаный завал";case Terrain.BURIAL_SHALLOW:return "Нанос песка";case Terrain.BURIAL_DEEP:return "Глубокий песок";case Terrain.BURIAL_WALL:return "Песчаная стена";default:return super.tileName(tile);}}
 @Override public String tileDesc(int tile){if(tile==Terrain.FROZEN_DUNE)return "Песок застыл в древней магии. При наступании возможен сход лавины.";if(tile==Terrain.FROZEN_MIRAGE)return "Неподвижный образ, переживший свою эпоху.";return super.tileDesc(tile);}
 /** Persisted countdown. Moving to another level cancels the local event. */
 public static class Avalanche extends Buff {
  private int[] cells=new int[0];private int dx,dy,turns,depth;
  @Override public boolean act(){if(!(Dungeon.level instanceof FinalDesertLevel)||Dungeon.depth!=depth){detach();return true;}if(--turns>0){spend(TICK);return true;}
   FinalHazardAPI.hit(cells,null,24,dx,dy,3,"desert_avalanche");Level l=Dungeon.level;ArrayList<Heap> heaps=new ArrayList<>();for(int p:cells){if(l.map[p]==Terrain.FROZEN_DUNE)TemporalStasisAPI.change(l,p,Terrain.DESERT_SAND);Heap h=l.heaps.get(p);if(h!=null&&h.type==Heap.Type.HEAP)heaps.add(h);}
   for(Heap h:heaps){int x=h.pos%l.width()+dx*3,y=h.pos/l.width()+dy*3;if(x<=0||y<=0||x>=l.width()-1||y>=l.height()-1)continue;int p=x+y*l.width();if(!l.passable[p]||l.solid[p]||l.pit[p])continue;ArrayList<Item> items=new ArrayList<>(h.items);h.destroy();for(Item i:items)l.drop(i,p).sprite.drop();}
   FinalHazardAPI.clear(cells);detach();return true;}
  @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("av_cells",cells);b.put("av_dx",dx);b.put("av_dy",dy);b.put("av_turns",turns);b.put("av_depth",depth);}
  @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);cells=b.getIntArray("av_cells");dx=b.getInt("av_dx");dy=b.getInt("av_dy");turns=b.getInt("av_turns");depth=b.getInt("av_depth");}
 }
}
