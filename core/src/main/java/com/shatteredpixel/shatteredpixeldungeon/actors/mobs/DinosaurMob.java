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
import com.shatteredpixel.shatteredpixeldungeon.items.food.MysteryMeat;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.ExoticPotion;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
/** Dinosaur behaviours use the native actor scheduler, pathing and hit resolution. */
public class DinosaurMob extends Mob {
 protected int low=3,high=7,accuracy=18,turns; protected int[] warning=new int[0];
 {HP=HT=40;EXP=8;maxLvl=18;defenseSkill=15;}
 @Override public int damageRoll(){return Random.NormalIntRange(low,high);}
 @Override public int attackSkill(Char target){return accuracy;}
 @Override public boolean reset(){return true;}
 protected boolean seesHero(){return Dungeon.hero!=null&&Dungeon.hero.isAlive()&&inRange(Dungeon.hero.pos,8);}
 protected boolean inRange(int p,int d){return Dungeon.level.distance(pos,p)<=d&&new Ballistica(pos,p,Ballistica.PROJECTILE).collisionPos.intValue()==p;}
 protected boolean stepToward(int p){int old=pos;if(getCloser(p)){spend(1f/speed());return moveSprite(old,pos);}spend(TICK);return true;}
 protected void mark(int[] cells){warning=cells;for(int p:cells)GameScene.targetedCell(p,1f);}
 protected boolean strikeWarning(int min,int max){if(warning.length==0)return false;for(int p:warning){Char c=Actor.findChar(p);if(c!=null&&c!=this)c.damage(Random.NormalIntRange(min,max),this);}warning=new int[0];spend(TICK);return true;}
 public static int spawnNear(Level l,int center,Mob mob,boolean live){ArrayList<Integer> cells=new ArrayList<>();for(int p=0;p<l.length();p++)if(l.insideMap(p)&&l.distance(p,center)<=2&&l.passable[p]&&!l.pit[p]&&l.findMob(p)==null&&p!=l.entrance()&&p!=l.exit()&&(!live||Actor.findChar(p)==null)&&(!mob.properties().contains(Property.LARGE)||l.openSpace[p]))cells.add(p);if(cells.isEmpty())return -1;int p=Random.element(cells);mob.pos=p;if(live)GameScene.add(mob);else l.mobs.add(mob);return p;}
 protected static Mob offspring(){int r=Random.Int(100);return r<80?new Hatchling():r<95?new Stegosaurus():new Tyrannosaurus();}
 protected static int population(){int n=0;for(Mob m:Dungeon.level.mobs)if(m instanceof DinosaurMob&&m.isAlive())n++;return n;}
 @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("dino_turns",turns);b.put("dino_warning",warning);}
 @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);turns=b.getInt("dino_turns");warning=b.contains("dino_warning")?b.getIntArray("dino_warning"):new int[0];}
 public static class Stegosaurus extends DinosaurMob {
  {spriteClass=DinosaurSprite.Stegosaurus.class;HP=HT=90;low=1;high=4;EXP=9;}
  @Override protected boolean act(){if(paralysed==0&&seesHero()&&++turns%5==0){for(int p:PathFinder.NEIGHBOURS8)if(DinosaurTerrain.pillar(Dungeon.hero.pos+p)){spend(TICK);return true;}}return super.act();}
 }
 public static class Hatchling extends DinosaurMob {{spriteClass=DinosaurSprite.Hatchling.class;HP=HT=12;low=1;high=4;EXP=1;defenseSkill=8;accuracy=12;}}
 public static class Incubator extends DinosaurMob {{spriteClass=DinosaurSprite.Incubator.class;HP=HT=75;low=9;high=17;EXP=10;properties.add(Property.INORGANIC);}
  @Override protected boolean act(){if(paralysed==0&&++turns%6==0&&population()<24){spawnNear(Dungeon.level,pos,offspring(),true);spend(TICK);return true;}return super.act();}}
 public static class Tyrannosaurus extends DinosaurMob {{spriteClass=DinosaurSprite.Tyrannosaurus.class;HP=HT=65;low=14;high=25;EXP=10;}
  @Override protected boolean act(){if(paralysed==0){if(strikeWarning(low,high))return true;if(seesHero()&&Dungeon.level.distance(pos,Dungeon.hero.pos)==1&&++turns%3==0){int dx=Integer.signum(Dungeon.hero.pos%Dungeon.level.width()-pos%Dungeon.level.width()),dy=Integer.signum(Dungeon.hero.pos/Dungeon.level.width()-pos/Dungeon.level.width());int[] arc= com.shatteredpixel.shatteredpixeldungeon.levels.DinosaurRules.arc(pos,Dungeon.level.width(),dx,dy);mark(arc);spend(TICK);return true;}}return super.act();}}
 public static class FossilTyrannosaurus extends Tyrannosaurus {{spriteClass=DinosaurSprite.FossilTyrannosaurus.class;HP=HT=100;low=20;high=32;EXP=13;properties.add(Property.INORGANIC);}}
 public static class Triceratops extends DinosaurMob {{spriteClass=DinosaurSprite.Triceratops.class;HP=HT=55;low=12;high=20;EXP=10;}
  @Override public void damage(int n,Object src){if(src instanceof Char||src instanceof Weapon)return;super.damage(n,src);}}
 public static class Egg extends DinosaurMob {{spriteClass=DinosaurSprite.DinosaurEgg.class;HP=HT=6;EXP=0;state=PASSIVE;properties.add(Property.IMMOVABLE);defenseSkill=0;}
  @Override protected boolean act(){spend(TICK);return true;}@Override public int damageRoll(){return 0;}
  protected float hatchChance(){return .4f;} @Override public boolean isInvulnerable(Class e){return false;}
  @Override public void die(Object cause){int p=pos;super.die(cause);if(com.shatteredpixel.shatteredpixeldungeon.content.HardBestiary.innerEgg(this,p))return;if(Random.Float()<hatchChance())spawnNear(Dungeon.level,p,new Hatchling(),true);else Dungeon.level.drop(new MysteryMeat(),p).sprite.drop();}}
 public static class FreshEgg extends Egg {public int clutch;{spriteClass=DinosaurSprite.FreshEgg.class;}@Override protected float hatchChance(){return .8f;}@Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("clutch",clutch);}@Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);clutch=b.getInt("clutch");}}
 public static class FossilEgg extends DinosaurMob {{spriteClass=DinosaurSprite.FossilEgg.class;HP=HT=6;EXP=0;state=PASSIVE;properties.add(Property.IMMOVABLE);defenseSkill=0;}@Override protected boolean act(){spend(TICK);return true;}@Override public int damageRoll(){return 0;}@Override public void die(Object c){int p=pos;super.die(c);ArrayList<Class<? extends ExoticPotion>> pool=new ArrayList<>(ExoticPotion.exoToReg.keySet());if(!com.shatteredpixel.shatteredpixeldungeon.content.GnomeContent.opened(com.shatteredpixel.shatteredpixeldungeon.content.GnomeContent.MANA))pool.remove(com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.PotionOfLight.class);Class<? extends ExoticPotion> type=Random.element(pool);Item item=Reflection.newInstance(type);if(item!=null)Dungeon.level.drop(item,p).sprite.drop();}}
 public static class Pterodactyl extends DinosaurMob {{spriteClass=DinosaurSprite.Pterodactyl.class;HP=HT=180;low=12;high=23;EXP=15;flying=true;properties.add(Property.MINIBOSS);}
  @Override protected boolean act(){if(paralysed==0&&strikeWarning(15,25))return true;if(paralysed==0&&seesHero()){int p=Dungeon.hero.pos;switch(++turns%6){case 0:mark(new int[]{p,p-1,p+1});spend(TICK);return true;case 2:if(population()<24)spawnNear(Dungeon.level,p,Random.oneOf(new Hatchling(),new Tyrannosaurus(),new Triceratops()),true);spend(TICK);return true;case 4:for(int off:PathFinder.NEIGHBOURS8)if(DinosaurTerrain.place(Dungeon.level,p+off,DinosaurTerrain.Kind.AMBER,true))break;spend(TICK);return true;case 5:if(Dungeon.level.distance(pos,p)>2){int old=pos;if(getCloser(p)){spend(.5f);return moveSprite(old,pos);}}break;}}return super.act();}
  @Override public void die(Object c){if(Dungeon.level instanceof ResinCaveLevel){((ResinCaveLevel)Dungeon.level).defeated=true;com.shatteredpixel.shatteredpixeldungeon.routes.RouteGame.recordEvent("resin.pterodactyl."+Dungeon.depth);}super.die(c);}}
}
