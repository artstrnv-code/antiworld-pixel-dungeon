// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.actors.mobs;

import com.shatteredpixel.shatteredpixeldungeon.difficulty.DifficultyAPI;
import com.shatteredpixel.shatteredpixeldungeon.difficulty.HardRules;
import com.shatteredpixel.shatteredpixeldungeon.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.*;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.*;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.watabou.utils.*;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.DemonMask;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.BearTrap;
import java.util.ArrayList;
/** Tengu-compatible boss with saved, telegraphed dash and mechanical traps. */
public class Harikoto extends Tengu {
 private int jumps,dashCooldown=4; private int[] dash=new int[0];
 {spriteClass=HarikotoSprite.class;immunities.add(Burning.class);immunities.add(Fire.class);}
 @Override protected Item bossMask(){return new DemonMask();} @Override protected String bossId(){return "harikoto";}
 @Override protected boolean skipJump(){dash=new int[0];return !DifficultyAPI.hard() && ++jumps%2==0;}
 public void clearDash(){dash=new int[0];}
 @Override protected boolean synchronousShocker(){return true;}
 @Override protected boolean shockerAbility(){ArrayList<Integer> cells=new ArrayList<>();for(int o:PathFinder.NEIGHBOURS8){int p=Dungeon.hero.pos+o;if(Dungeon.level.insideMap(p)&&Dungeon.level.map[p]==Terrain.EMPTY&&Actor.findChar(p)==null&&Dungeon.level.heaps.get(p)==null&&Dungeon.level.traps.get(p)==null)cells.add(p);}Random.shuffle(cells);for(int i=0;i<Math.min(3,cells.size());i++){int p=cells.get(i);Level.set(p,Terrain.TRAP);Dungeon.level.setTrap(new BearTrap().reveal(),p);GameScene.updateMap(p);}return !cells.isEmpty();}
 @Override protected void onAdd(){super.onAdd();if(DifficultyAPI.hard())flying=true;}
 @Override protected boolean act(){if(DifficultyAPI.hard()){flying=true;if(paralysed==0&&state==HUNTING&&Random.Int(5)==0){java.util.ArrayList<Integer> c=DifficultyAPI.freeCells(pos,6);for(int i=0;i<Math.min(2,c.size());i++)GameScene.add(Blob.seed(c.get(i),5,Inferno.class));}}if(paralysed>0){for(int p:dash)GameScene.targetedCell(p,2f);return super.act();}if(dash.length>0){int dest=pos;for(int p:dash){if(!Dungeon.level.insideMap(p)||Dungeon.level.solid[p])break;Char ch=Actor.findChar(p);if(ch!=null&&ch!=this){ch.damage(Random.NormalIntRange(DifficultyAPI.hard()?14:9,DifficultyAPI.hard()?22:15),this);if(ch==Dungeon.hero&&!ch.isAlive())Dungeon.fail(this);}if(Actor.findChar(p)==null&&(Dungeon.level.passable[p]||(DifficultyAPI.hard()&&Dungeon.level.pit[p])))dest=p;}dash=new int[0];if(dest!=pos){if(sprite instanceof HarikotoSprite)((HarikotoSprite)sprite).dash(pos,dest);else sprite.move(pos,dest);move(dest);}spend(TICK);return true;}
 if(state==HUNTING&&--dashCooldown<=0&&Dungeon.hero.invisible==0){int target=Dungeon.hero.pos;if(DifficultyAPI.hard()&&Random.Int(3)==0){java.util.ArrayList<Integer> c=DifficultyAPI.freeCells(target,2);if(!c.isEmpty())target=c.get(0);}Ballistica ray=new Ballistica(pos,target,Ballistica.STOP_SOLID|Ballistica.STOP_TARGET);if(ray.dist>=2&&ray.collisionPos==target){java.util.List<Integer> path=ray.subPath(1,Math.min(GehennaBalance.DASH_RANGE,ray.dist));dash=new int[path.size()];for(int i=0;i<dash.length;i++){dash[i]=path.get(i);GameScene.targetedCell(dash[i],2f);}if(sprite instanceof HarikotoSprite)((HarikotoSprite)sprite).prepare();dashCooldown=DifficultyAPI.hard()?HardRules.HARIKOTO_DASH_INTERVAL:GehennaBalance.DASH_INTERVAL;spend(TICK);return true;}}return super.act();}
 @Override public void updateSpriteState(){super.updateSpriteState();for(int p:dash)if(Dungeon.level.insideMap(p))GameScene.targetedCell(p,2f);}
 @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("jumps",jumps);b.put("dash_cd",dashCooldown);b.put("dash",dash);}
 @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);jumps=b.getInt("jumps");dashCooldown=b.getInt("dash_cd");dash=b.contains("dash")?b.getIntArray("dash"):new int[0];}
}
