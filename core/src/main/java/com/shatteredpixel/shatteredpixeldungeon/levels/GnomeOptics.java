package com.shatteredpixel.shatteredpixeldungeon.levels;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.*;
import com.shatteredpixel.shatteredpixeldungeon.effects.GnomeRay;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import java.util.*;
/** Single adapter for AI prediction, player casts, collision and visual effects. */
public final class GnomeOptics {
 private GnomeOptics(){}
 public static GnomeOpticsRules.Trace trace(int origin,double angle,boolean dis,boolean optical){return trace(origin,angle,dis,optical,-1);}
 public static GnomeOpticsRules.Trace trace(int origin,double angle,boolean dis,boolean optical,int oldOrigin){
  Level l=Dungeon.level;boolean[] walls=l.solid.clone();int[] kinds=new int[l.length()];double[] normals=new double[l.length()];boolean[] chars=new boolean[l.length()];
  for(Char c:Actor.chars())if(c.isAlive()&&c.pos>=0&&c.pos<l.length())chars[c.pos]=true;
  if(oldOrigin>=0&&oldOrigin<chars.length){chars[oldOrigin]=false;chars[origin]=true;}
  for(Mob m:l.mobs)if(m instanceof GnomeMobs.Optic){GnomeMobs.Optic o=(GnomeMobs.Optic)m;chars[o.pos]=false;if(optical){kinds[o.pos]=o.prism?GnomeOpticsRules.PRISM:GnomeOpticsRules.MIRROR;normals[o.pos]=o.normal;}else walls[o.pos]=true;}
  return GnomeOpticsRules.trace(l.width(),l.height(),origin,angle,dis,walls,kinds,normals,chars);
 }
 public static int fire(int origin,double angle,boolean dis,int damage,Object source){
  GnomeOpticsRules.Trace t=trace(origin,angle,dis,true);int total=0;
  for(GnomeOpticsRules.Segment s:t.segments){if(visibleSegment(s))GameScene.effect(new GnomeRay(DungeonTilemap.tileCenterToWorld(s.from),DungeonTilemap.tileCenterToWorld(s.to),dis));}
  for(int p:t.hits){Char c=Actor.findChar(p);if(c==null||!c.isAlive()||c instanceof GnomeMobs.Optic)continue;
   // The owner's shard is safe to use; the wizard can be struck by his own beam.
   if(source instanceof com.shatteredpixel.shatteredpixeldungeon.items.artifacts.PrismShard && c==Dungeon.hero)continue;
   int before=c.HP;c.damage(damage,source);if(c==Dungeon.hero&&!c.isAlive()&&source instanceof GnomeMobs.Wizard)Dungeon.fail(source);if(c.alignment==Char.Alignment.ENEMY)total+=Math.max(0,before-c.HP);
  }return total;
 }
 private static boolean visibleSegment(GnomeOpticsRules.Segment s){
  Level l=Dungeon.level;int x=s.from%l.width(),y=s.from/l.width(),dx=s.to%l.width()-x,dy=s.to/l.width()-y;int n=Math.max(Math.abs(dx),Math.abs(dy));
  for(int i=0;i<=n;i++){int p=x+(n==0?0:Math.round(dx*i/(float)n))+(y+(n==0?0:Math.round(dy*i/(float)n)))*l.width();if(l.heroFOV[p])return true;}return false;
 }
 public static boolean canPlace(Level l,int p,int from,int to){
  if(!l.insideMap(p)||!l.passable[p]||l.pit[p]||l.findMob(p)!=null||l.getTransition(p)!=null||l.heaps.get(p)!=null||l.traps.get(p)!=null)return false;
  if(l==Dungeon.level&&Actor.findChar(p)!=null)return false;
  boolean[] blocked=l.solid.clone();for(int i=0;i<blocked.length;i++)blocked[i]|=!l.passable[i]||l.pit[i];
  for(Mob m:l.mobs)if(m instanceof GnomeMobs.Optic)blocked[m.pos]=true;boolean[] before=blocked.clone();blocked[p]=true;
  if(!GnomeOpticsRules.connected(l.width(),l.height(),blocked,from,to))return false;
  for(int anchor:new int[]{l.entrance(),l.exit()})if(GnomeOpticsRules.connected(l.width(),l.height(),before,from,anchor)&&!GnomeOpticsRules.connected(l.width(),l.height(),blocked,from,anchor))return false;
  return true;
 }
 public static boolean place(Level l,int p,boolean prism,double normal,int lifetime,boolean live,int from,int to){
  if(!canPlace(l,p,from,to))return false;GnomeMobs.Optic o=new GnomeMobs.Optic();o.pos=p;o.prism=prism;o.normal=normal;o.life=lifetime;o.ghost=lifetime!=0;
  if(live)GameScene.add(o);else l.mobs.add(o);return true;
 }
}
