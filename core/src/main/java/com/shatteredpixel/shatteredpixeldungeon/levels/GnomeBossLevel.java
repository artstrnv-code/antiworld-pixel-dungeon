package com.shatteredpixel.shatteredpixeldungeon.levels;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.*;
import com.shatteredpixel.shatteredpixeldungeon.content.*;
import com.shatteredpixel.shatteredpixeldungeon.routes.RouteGame;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
/** No arena overlay. Optics have their own sprites and are part of the saved actor list. */
public class GnomeBossLevel extends GnomeMinesLevel {
 private static final int W=25;
 @Override public int exit(){return 12+3*W;}
 @Override protected boolean build(){feeling=Feeling.NONE;setSize(W,W);Painter.fill(this,2,2,21,21,Terrain.EMPTY);stairs(12+21*W,12+3*W);for(int x:new int[]{5,19})for(int y:new int[]{5,19})Painter.fill(this,x-1,y-1,2,3,Terrain.MINE_CRYSTAL);return true;}
 @Override protected void createMobs(){if(RouteGame.context().event("boss.gnome_wizard")||mobs.stream().anyMatch(m->m instanceof GnomeMobs.Wizard))return;GnomeMobs.Wizard w=new GnomeMobs.Wizard();w.pos=12+7*W;mobs.add(w);initialOptics(w);}
 private void initialOptics(GnomeMobs.Wizard w){
  int m=17+14*width();double a=GnomeOpticsRules.angle(w.pos,m,width());double n=GnomeOpticsRules.aimNormal(a,GnomeOpticsRules.angle(m,entrance(),width()));
  GnomeOptics.place(this,m,false,n,0,false,entrance(),w.pos);
  int[] kinds=new int[length()];double[] normals=new double[length()];boolean[] occ=new boolean[length()];kinds[m]=GnomeOpticsRules.MIRROR;normals[m]=n;occ[w.pos]=occ[entrance()]=true;java.util.Set<Integer> protectedRay=GnomeOpticsRules.trace(width(),height(),w.pos,a,false,solid,kinds,normals,occ).cells;
  java.util.ArrayList<Integer> cells=new java.util.ArrayList<>();for(int p=0;p<length();p++)if(!protectedRay.contains(p)&&insideMap(p)&&passable[p]&&distance(p,w.pos)>2&&distance(p,entrance())>2)cells.add(p);
  com.watabou.utils.Random.shuffle(cells);int count=1;for(int p:cells){if(count>=38)break;boolean prism=count%5==0;double normal=count%3==0?GnomeOpticsRules.aimNormal(GnomeOpticsRules.angle(w.pos,p,width()),GnomeOpticsRules.angle(p,entrance(),width())):com.watabou.utils.Random.Int(180);if(GnomeOptics.place(this,p,prism,normal,0,false,entrance(),w.pos))count++;}
 }
 @Override public void storeInBundle(com.watabou.utils.Bundle b){super.storeInBundle(b);b.put("optics14",true);}
 @Override public void restoreFromBundle(com.watabou.utils.Bundle b){super.restoreFromBundle(b);if(!b.getBoolean("optics14")&&!locked){GnomeMobs.Wizard w=null;for(Mob m:mobs)if(m instanceof GnomeMobs.Wizard)w=(GnomeMobs.Wizard)m;if(w!=null){w.upgradeForAlpha14();mobs.removeIf(m->m instanceof GnomeMobs.Optic&&!((GnomeMobs.Optic)m).ghost);initialOptics(w);}}}
 @Override protected void createItems(){}
 @Override public Mob createMob(){return null;}
 @Override public int mobLimit(){return 0;}
 @Override public Actor addRespawner(){return null;}
 @Override public void playLevelMusic(){RegionMusic.play(GnomeContent.REGION,locked);}
 @Override public void seal(){super.seal();playLevelMusic();}
 @Override public void unseal(){super.unseal();playLevelMusic();}
 @Override public int fallCell(boolean pitRoom){return entrance();}
 @Override public boolean activateTransition(Hero h,LevelTransition t){if(t.forkReserved!=null)return false;return super.activateTransition(h,t);}
}
