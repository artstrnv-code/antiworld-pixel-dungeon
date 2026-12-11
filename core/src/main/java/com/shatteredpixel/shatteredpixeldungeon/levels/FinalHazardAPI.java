package com.shatteredpixel.shatteredpixeldungeon.levels;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vertigo;
import com.shatteredpixel.shatteredpixeldungeon.effects.*;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import java.util.*;
/** Adapter: turns and collision checks are authoritative; images are consequences of events. */
public final class FinalHazardAPI {
 private FinalHazardAPI(){}
 public static boolean canWarn(int[] cells,int warning){Level l=Dungeon.level;Char h=Dungeon.hero;if(h==null||!h.isAlive())return false;boolean[] walk=l.passable.clone();for(int p=0;p<walk.length;p++)walk[p]&=!l.solid[p]&&!l.pit[p]&&!l.avoid[p];for(Char c:Actor.chars())if(c!=h&&c.isAlive()){if(c instanceof MultiCellBody)for(int p:((MultiCellBody)c).occupied(l))walk[p]=false;else if(c.pos>=0&&c.pos<walk.length)walk[c.pos]=false;}
  for(int p:FinalHazardRules.square(l.width(),l.height(),h.pos,Math.max(1,(int)Math.ceil(warning*h.speed())))){if(!com.shatteredpixel.shatteredpixeldungeon.items.AlchemistEffects.canMove(h,p)||com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.world.CommunityAPI.sealed(l,p))walk[p]=false;}
  int steps=h.rooted||h.paralysed>0||h.buff(Vertigo.class)!=null?0:Math.max(0,(int)Math.floor((warning-1)*h.speed()));return FinalHazardRules.escape(l.width(),l.height(),h.pos,steps,walk,cells);}
 public static void warn(int[] cells,int turns){warn(cells,turns,null,0,0);}
 public static void warn(int[] cells,int turns,String texture,int dx,int dy){for(int p:cells){TargetedCell marker=GameScene.targetedCell(p,0xFFB34F,turns);if(marker!=null&&texture!=null)marker.hazard(texture,dx,dy);}Dungeon.hero.interrupt();}
 public static void clear(int[] cells){for(int p:cells){TargetedCell c=TargetedCell.cells.get(p);if(c!=null)c.time=Actor.now()-1;}}
 public static void push(Char c,int dx,int dy,int steps){push(c,dx,dy,steps,false);}
 public static void push(Char c,int dx,int dy,int steps,boolean forced){Level l=Dungeon.level;for(int k=0;k<steps;k++){int x=c.pos%l.width()+dx,y=c.pos/l.width()+dy;if(x<=0||y<=0||x>=l.width()-1||y>=l.height()-1)break;int p=x+y*l.width();if(!l.passable[p]||l.solid[p]||l.pit[p]||Actor.findChar(p)!=null)break;int old=c.pos;if(forced)c.moveForced(p);else c.move(p,false);if(c.pos==old||!c.isAlive())break;}if(c.sprite!=null){c.sprite.interruptMotion();c.sprite.place(c.pos);}Dungeon.observe();}
 public static void hit(int[] cells,Char source,int damage,int dx,int dy,int push,String effect){hit(cells,source,damage,dx,dy,push,effect,false);}
 public static void hit(int[] cells,Char source,int damage,int dx,int dy,int push,String effect,boolean forced){Level l=Dungeon.level;Set<Char> victims=new HashSet<>();for(int p:cells){if(p<0||p>=l.length())continue;if(l.heroFOV[p])FinalHazardEffect.showDirected(effect,p,dx,dy);Char c=Actor.findChar(p);if(c!=null&&c!=source)victims.add(c);}for(Char c:victims){c.damage(damage,source==null?new Sandfall():source);if(push>0&&c.isAlive())push(c,dx,dy,push,forced);}}
 public static class Sandfall implements com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero.Doom {public void onDeath(){Dungeon.fail(this);}}
}
