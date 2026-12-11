package com.shatteredpixel.shatteredpixeldungeon.actors.mobs;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.*;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CityExpansionSprite;
import com.watabou.utils.Random;
import com.watabou.utils.Bundle;
/** Provisional stats; region mechanics are separated from rendering. */
public final class ParadiseCityMobs {
 private ParadiseCityMobs(){}
 public static class Spirit extends HardMobs.Base {
  {spriteClass=CityExpansionSprite.Spirit.class;stats(85,15,24,35,20,5,14,30);flying=true;}
  @Override protected boolean act(){if(++turns%5==0&&Dungeon.level instanceof ParadiseCityLevel){ParadiseCityLevel l=(ParadiseCityLevel)Dungeon.level;int add=-1;for(int p:AncientGeometry.neighbors8(l.width(),l.height(),pos))if(l.insideMap(p)&&l.map[p]==Terrain.CHASM&&Actor.findChar(p)==null){add=p;break;}
   if(add>=0){TemporalStasisAPI.change(l,add,Terrain.SKY_CLOUD);boolean removed=false;int start=Random.Int(l.length());for(int k=0;k<l.length();k++){int p=(start+k)%l.length();if(p!=add&&l.distance(pos,p)>4&&l.collapse(p,false)){removed=true;break;}}if(!removed)TemporalStasisAPI.change(l,add,Terrain.CHASM);Dungeon.observe();}}
   return super.act();}
 }
 public static class Guard extends HardMobs.Base {
  {spriteClass=CityExpansionSprite.Guard.class;stats(140,24,34,38,24,12,20,30);}
  @Override protected boolean canAttack(Char enemy){return Dungeon.level.distance(pos,enemy.pos)<=2&&new com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica(pos,enemy.pos,com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica.PROJECTILE).collisionPos==enemy.pos;}
 }
 public static class Snomancer extends HardMobs.Base {
  {spriteClass=CityExpansionSprite.Snomancer.class;stats(90,18,29,35,20,6,18,30);}
  @Override protected boolean act(){if(++turns%6==0&&Dungeon.level instanceof ParadiseCityLevel&&Dungeon.level.distance(pos,Dungeon.hero.pos)<=8){for(int p:AncientGeometry.neighbors8(Dungeon.level.width(),Dungeon.level.height(),pos))if(Dungeon.level.map[p]==Terrain.EMPTY&&Actor.findChar(p)==null)TemporalStasisAPI.change(Dungeon.level,p,Terrain.SKY_AIR);}return super.act();}
 }
 public static class Jumper extends HardMobs.Base {
  {spriteClass=CityExpansionSprite.Jumper.class;stats(65,0,0,0,26,2,35,30);state=PASSIVE;}
  @Override protected boolean act(){if(++turns%3==0&&Dungeon.level instanceof ParadiseCityLevel){int p=((ParadiseCityLevel)Dungeon.level).nearestIsland(pos);if(p>=0){move(p,false);if(sprite!=null)sprite.place(pos);}}spend(TICK);return true;}
  @Override public void rollToDropLoot(){for(int i=0;i<3;i++)drop(com.shatteredpixel.shatteredpixeldungeon.items.Generator.random());}
 }
 public static class Ghost extends HardMobs.Base {
  {spriteClass=CityExpansionSprite.Ghost.class;stats(110,21,33,36,22,5,0,30);flying=true;}
  private boolean departing;
  @Override public void die(Object src){if(departing)return;departing=true;HP=HT;com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.world.WorldMigrationManager.departGhost(this);}
 }
}
