package com.shatteredpixel.shatteredpixeldungeon.actors.mobs;
import com.shatteredpixel.shatteredpixeldungeon.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.spells.ClericSpell;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.spells.Spell;
import com.shatteredpixel.shatteredpixeldungeon.levels.*;
import com.shatteredpixel.shatteredpixeldungeon.sprites.FinalRegionSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.BossHealthBar;
import com.watabou.utils.*;
/** Does not die or report a victory. The last HP boundary is a surrender, not a boss kill. */
public class AncientDjinn extends AncientExpansionMobs.LargeBoss {
 private boolean surrendered;private int burialTick,orbitCenter=-1,orbitTurn;private boolean primaryDone;private int[] primary=new int[0];private int warning,kind,stage,dx,dy,ticks;private int[] path=new int[0],left=new int[0],right=new int[0];
 {spriteClass=FinalRegionSprite.Djinn.class;stats(1200,25,40,45,18,5,0,40);}
 @Override protected int size(){return 5;}@Override protected String bossId(){return "ancient_djinn";}
 public boolean surrendered(){return surrendered;}
 @Override protected int minimumHealthAfterDamage(){return HT/10;}
 @Override public boolean isInvulnerable(Class c){return surrendered||super.isInvulnerable(c);}
 @Override public float resist(Class c){float r=super.resist(c);return Wand.class.isAssignableFrom(c)||ClericSpell.class.isAssignableFrom(c)||Spell.class.isAssignableFrom(c)?r*.25f:r;}
 @Override public void damage(int n,Object source){if(surrendered)return;super.damage(n,source);if(HP<=HT/10)surrender();}
 @Override public void die(Object cause){surrender();}
 private void surrender(){if(surrendered)return;surrendered=true;HP=Math.max(1,HP);alignment=Alignment.NEUTRAL;state=PASSIVE;}
 /** This executes on the actor turn, never inside the hero attack animation callback. */
 private void beginBurial(){FinalHazardAPI.clear(pending);pending=new int[0];path=new int[0];left=new int[0];right=new int[0];primary=new int[0];orbitCenter=-1;
  // Terminal routes remain prohibited. Unlock native boss state so hunger and turns continue.
  Dungeon.level.unseal();((FinalDesertLevel)Dungeon.level).sealTerminalEntrance();BossHealthBar.assignBoss(null);Dungeon.hero.interrupt();
  if(sprite instanceof FinalRegionSprite)ShatteredPixelDungeon.runOnRenderThread(()->{if(sprite instanceof FinalRegionSprite)((FinalRegionSprite)sprite).surrender();});}
 private void teleport(){Level l=Dungeon.level;int h=Dungeon.hero.pos;for(int i=0;i<48;i++){int x=3+Random.Int(l.width()-6),y=3+Random.Int(l.height()-6),p=x+y*l.width();int d=l.distance(p,h);if(d>=5&&d<=14&&l.distance(p,pos)>=5&&fits(p)){if(sprite!=null)com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation.appear(this,p);else move(p,false);Dungeon.observe();return;}}}
 private int[] orbitZone(int turn){Level l=Dungeon.level;int[] centers=FinalHazardRules.orbit(l.width(),l.height(),orbitCenter,turn);int[][] zones=new int[centers.length][];for(int i=0;i<centers.length;i++)zones[i]=FinalHazardRules.square(l.width(),l.height(),centers[i],1);return FinalHazardRules.union(zones);}
 private void plan(){Level l=Dungeon.level;int h=Dungeon.hero.pos;dx=Integer.signum(h%l.width()-pos%l.width());dy=Integer.signum(h/l.width()-pos/l.width());if(dx==0&&dy==0)dx=1;
  for(int attempt=0;attempt<8;attempt++){kind=Random.Int(HP>HT*3/4?3:4);stage=0;primaryDone=false;orbitCenter=-1;orbitTurn=0;left=new int[0];right=new int[0];warning=3;int[] cells;
   switch(kind){case 0: path=FinalHazardRules.band(l.width(),l.height(),h,dx,dy,6,0);int[][] zones=new int[path.length][];for(int i=0;i<path.length;i++)zones[i]=FinalHazardRules.square(l.width(),l.height(),path[i],1);cells=FinalHazardRules.union(zones);break;
    case 1: path=FinalHazardRules.band(l.width(),l.height(),h,dx,dy,12,1);cells=path;break;
    case 2: path=AncientGeometry.ray(l.width(),l.height(),l.solid,pos,h,Math.min(35,l.distance(pos,h)+7));if(HP<HT*3/4){left=offsetRay(l,h,2);right=offsetRay(l,h,-2);}cells=FinalHazardRules.union(path,left,right);break;
    default: path=AncientGeometry.ray(l.width(),l.height(),l.solid,pos,h,100);if(HP<HT/2){left=offsetRay(l,h,3);right=offsetRay(l,h,-3);}cells=FinalHazardRules.union(path,left,right);break;}
   primary=cells;
   // Validate combined attacks against the entire announced footprint.
   if(kind==0||HP<HT/2&&Random.Int(2)==0){orbitCenter=h;int[][] frames=new int[8][];for(int i=0;i<8;i++)frames[i]=orbitZone(i);cells=FinalHazardRules.union(cells,FinalHazardRules.union(frames));}
   if(cells.length>0&&FinalHazardAPI.canWarn(cells,warning)){pending=cells;FinalHazardAPI.warn(primary,warning+Math.max(1,kind==2?(Math.max(path.length,Math.max(left.length,right.length))+2)/3:kind==0?path.length:1),new String[]{"warn_vortex","warn_wind","warn_projectile","warn_laser"}[kind],dx,dy);if(orbitCenter>=0){int[][] frames=new int[8][];for(int i=0;i<8;i++)frames[i]=orbitZone(i);FinalHazardAPI.warn(FinalHazardRules.union(frames),warning+8,"warn_vortex",0,1);}return;}}
  path=new int[0];primary=new int[0];pending=new int[0];orbitCenter=-1;warning=0;
 }
 private int[] offsetRay(Level l,int target,int offset){int x=Math.max(1,Math.min(l.width()-2,target%l.width()-dy*offset)),y=Math.max(1,Math.min(l.height()-2,target/l.width()+dx*offset));return AncientGeometry.ray(l.width(),l.height(),l.solid,pos,x+y*l.width(),kind==3?100:35);}
 private void fire(){Level l=Dungeon.level;FinalRegionSprite s=sprite instanceof FinalRegionSprite?(FinalRegionSprite)sprite:null;
  if(!primaryDone){if(stage==0&&s!=null){if(kind==3)s.laser();else s.cast();}
   if(kind==0){if(stage<path.length){FinalHazardAPI.hit(FinalHazardRules.square(l.width(),l.height(),path[stage++],1),this,25,dx,dy,2,"djinn_sand_vortex");}primaryDone=stage>=path.length;}
   else if(kind==2){int max=Math.max(path.length,Math.max(left.length,right.length));java.util.ArrayList<Integer> p=new java.util.ArrayList<>();for(int i=0;i<3&&stage<max;i++,stage++){if(stage<path.length)p.add(path[stage]);if(stage<left.length)p.add(left[stage]);if(stage<right.length)p.add(right[stage]);}FinalHazardAPI.hit(p.stream().mapToInt(Integer::intValue).toArray(),this,38,dx,dy,0,"djinn_magic_projectile");primaryDone=stage>=max;}
   else if(kind==1){FinalHazardAPI.hit(primary,this,14,dx,dy,7,"djinn_wind",true);primaryDone=true;}
   else {FinalHazardAPI.hit(primary,this,55,dx,dy,0,"djinn_laser_segment");primaryDone=true;}}
  if(orbitCenter>=0&&orbitTurn<8&&Dungeon.hero.isAlive()){
   int[] zone=orbitZone(orbitTurn++);for(int p:FinalHazardRules.orbit(l.width(),l.height(),orbitCenter,orbitTurn-1))if(l.heroFOV[p])com.shatteredpixel.shatteredpixeldungeon.effects.FinalHazardEffect.showDirected("djinn_sand_vortex",p,0,1);
   if(java.util.Arrays.stream(zone).anyMatch(p->p==Dungeon.hero.pos)){Char h=Dungeon.hero;h.damage(25,this);if(h.isAlive()){int vx=Integer.signum(h.pos%l.width()-orbitCenter%l.width()),vy=Integer.signum(h.pos/l.width()-orbitCenter/l.width());if(vx==0&&vy==0)vx=1;FinalHazardAPI.push(h,vx,vy,2);}}
  }
  if(primaryDone&&(orbitCenter<0||orbitTurn>=8)){FinalHazardAPI.clear(pending);pending=new int[0];primary=new int[0];path=new int[0];stage=0;orbitCenter=-1;}
 }
 @Override protected boolean act(){if(!surrendered&&HP<=HT/10)surrender();if(surrendered){if(burialTick==0)beginBurial();((FinalDesertLevel)Dungeon.level).burial(++burialTick);spend(TICK);return true;}if(!ready()){spend(TICK);return true;}ticks++;if(pending.length>0){if(warning>0)warning--;if(warning<=0)fire();}else if(ticks%7==0)teleport();else if(ticks%(HP>HT/2?3:2)==0)plan();else if(range()>4)step(false);spend(TICK);return true;}
 @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("djinn_surrender",surrendered);b.put("djinn_warning",warning);b.put("djinn_kind",kind);b.put("djinn_stage",stage);b.put("djinn_dx",dx);b.put("djinn_dy",dy);b.put("djinn_ticks",ticks);b.put("djinn_path",path);b.put("djinn_left",left);b.put("djinn_right",right);b.put("djinn_burial",burialTick);b.put("djinn_orbit_center",orbitCenter);b.put("djinn_orbit_turn",orbitTurn);b.put("djinn_primary",primary);b.put("djinn_primary_done",primaryDone);}
 @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);surrendered=b.getBoolean("djinn_surrender");warning=b.getInt("djinn_warning");kind=b.getInt("djinn_kind");stage=b.getInt("djinn_stage");dx=b.getInt("djinn_dx");dy=b.getInt("djinn_dy");ticks=b.getInt("djinn_ticks");path=b.getIntArray("djinn_path");left=b.getIntArray("djinn_left");right=b.getIntArray("djinn_right");burialTick=b.getInt("djinn_burial");orbitCenter=b.contains("djinn_orbit_center")?b.getInt("djinn_orbit_center"):-1;orbitTurn=b.getInt("djinn_orbit_turn");primary=b.contains("djinn_primary")?b.getIntArray("djinn_primary"):pending;primaryDone=b.getBoolean("djinn_primary_done");if(surrendered){alignment=Alignment.NEUTRAL;state=PASSIVE;BossHealthBar.assignBoss(null);}}
}
