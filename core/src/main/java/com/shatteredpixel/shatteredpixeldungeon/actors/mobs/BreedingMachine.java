package com.shatteredpixel.shatteredpixeldungeon.actors.mobs;
import com.shatteredpixel.shatteredpixeldungeon.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.*;
import com.shatteredpixel.shatteredpixeldungeon.items.*;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.utils.*;
import java.util.ArrayList;
import com.shatteredpixel.shatteredpixeldungeon.sprites.DinosaurSprite;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.ui.BossHealthBar;
import com.shatteredpixel.shatteredpixeldungeon.routes.RouteGame;
/** Health thresholds clamp before each egg-clutch phase. Telegraphs are saved in the mob. */
public class BreedingMachine extends DinosaurMob {
 private boolean awake;private int completed,clutch,ability;
 {spriteClass=DinosaurSprite.BreedingMachine.class;HP=HT=300;EXP=30;low=15;high=25;accuracy=20;state=SLEEPING;properties.add(Property.BOSS);properties.add(Property.LARGE);properties.add(Property.INORGANIC);}
 public void awaken(){awake=true;state=HUNTING;BossHealthBar.assignBoss(this);}
 @Override public boolean isInvulnerable(Class effect){return clutch>0||super.isInvulnerable(effect);}
 @Override public void damage(int n,Object src){if(!awake){if(Dungeon.level instanceof DinosaurBossLevel&&!Dungeon.level.locked)Dungeon.level.seal();else awaken();}if(clutch>0)return;int floor=DinosaurRules.phaseFloor(HT,completed);super.damage(completed<2?Math.min(n,Math.max(0,HP-floor)):n,src);if(completed<2&&clutch==0&&HP<=floor)beginClutch(floor);}
 private void beginClutch(int floor){HP=floor;clutch=completed+1;warning=new int[0];if(Dungeon.level instanceof DinosaurBossLevel&&((DinosaurBossLevel)Dungeon.level).openClutch(clutch)>0)return;completed=clutch;clutch=0;}
 private boolean eggsRemain(){for(Mob m:Dungeon.level.mobs)if(m instanceof FreshEgg&&((FreshEgg)m).clutch==clutch&&m.isAlive())return true;return false;}
 @Override protected boolean act(){if(!awake){spend(TICK);return true;}if(!BossHealthBar.isAssigned())BossHealthBar.assignBoss(this);if(clutch>0&&!eggsRemain()){completed=clutch;clutch=0;}if(paralysed>0){spend(TICK);return true;}
  if(warning.length>0){if(ability==1){for(int p:warning)if(Dungeon.level.insideMap(p)&&!Dungeon.level.solid[p])GameScene.add(Blob.seed(p,10,ParalyticGas.class));}else if(ability==2){int p=warning[0];Char c=Actor.findChar(p);if(c!=null&&c!=this)c.damage(Random.IntRange(10,20),this);spawnNear(Dungeon.level,p,new Hatchling(),true);}else{for(int p:warning){Char c=Actor.findChar(p);if(c!=null&&c!=this)c.damage(Random.IntRange(15,25),this);}}warning=new int[0];spend(TICK);return true;}
  int p=Dungeon.hero.pos;turns++;if(turns%7==0){ArrayList<Integer> gas=new ArrayList<>();for(int cell=0;cell<Dungeon.level.length();cell++)if(Dungeon.level.distance(p,cell)==2&&Dungeon.level.distance(pos,cell)<=5&&!Dungeon.level.solid[cell])gas.add(cell);if(!gas.isEmpty()){int c=Random.element(gas);ability=1;mark(new int[]{c});spend(TICK);return true;}}
  if(clutch==0&&completed==2&&turns%3==0){ability=2;mark(new int[]{p});spend(TICK);return true;}
  if(clutch==0&&turns%4==0&&inRange(p,10)){Ballistica ray=new Ballistica(pos,p,Ballistica.PROJECTILE);ArrayList<Integer> cells=new ArrayList<>();for(int c:ray.path){if(c==pos)continue;cells.add(c);if(c==p)break;}int[] a=new int[cells.size()];for(int i=0;i<a.length;i++)a[i]=cells.get(i);ability=0;mark(a);spend(TICK);return true;}
  if(clutch>0){if(fieldOfView==null||fieldOfView.length!=Dungeon.level.length())fieldOfView=new boolean[Dungeon.level.length()];Dungeon.level.updateFieldOfView(this,fieldOfView);return stepToward(p);}return super.act();}
 @Override public void die(Object cause){if(completed<2){beginClutch(DinosaurRules.phaseFloor(HT,completed));return;}super.die(cause);Dungeon.level.unseal();GameScene.bossSlain();Badges.validateBossSlain();RouteGame.bossDefeated("breeding_machine");Statistics.bossScores[2]+=3000;for(int i=0;i<4;i++)Dungeon.level.drop(new com.shatteredpixel.shatteredpixeldungeon.items.dinosaur.RedLightBulb(),pos).sprite.drop();}
 @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("awake",awake);b.put("completed",completed);b.put("clutch",clutch);b.put("ability",ability);}
 @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);awake=b.getBoolean("awake");completed=b.getInt("completed");clutch=b.getInt("clutch");ability=b.getInt("ability");}
}
