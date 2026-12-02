package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs;
import com.shatteredpixel.shatteredpixeldungeon.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.levels.ParadiseLevel;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ParadiseSprite;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndInfoMob;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.watabou.utils.Bundle;
/** Immune, non-hostile creators. Only the guide walks. */
public class ParadiseNPC extends NPC {
 {spriteClass=ParadiseSprite.class;properties.add(Property.IMMOVABLE);}
 @Override public boolean isInvulnerable(Class effect){return true;}
 @Override public void damage(int n,Object src){if(creator() && n>0)punishAttack(this);}
 @Override public void die(Object src){}
 public boolean creator(){return this instanceof Guide || this instanceof Blue || this instanceof Red || this instanceof Yellow;}
 public static void punishAttack(Char target){
  if(target instanceof ParadiseNPC && ((ParadiseNPC)target).creator())
   throw new IllegalStateException("FATAL: Attempt to damage the creator.");
 }
 @Override public boolean interact(Char c){com.watabou.noosa.Game.runOnRenderThread(()->GameScene.show(new WndInfoMob(this)));return true;}
 @Override protected boolean act(){spend(TICK);return true;}
 public static class Blue extends ParadiseNPC {{spriteClass=ParadiseSprite.Blue.class;}}
 public static class Red extends ParadiseNPC {{spriteClass=ParadiseSprite.Red.class;}}
 public static class Yellow extends ParadiseNPC {{spriteClass=ParadiseSprite.Yellow.class;}}
 public static class Worker extends ParadiseNPC {
  {spriteClass=ParadiseSprite.Worker.class;} public String hero="";
  @Override public String description(){return hero.isEmpty()?super.description():Messages.get(this,"hero_desc",heroTitle());}
  private String heroTitle(){try{return com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass.valueOf(hero).title();}catch(IllegalArgumentException e){return hero;}}
  @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("hero_statue",hero);}
  @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);hero=b.getString("hero_statue");if(hero==null)hero="";}
 }
 public static class Desk extends ParadiseNPC {{spriteClass=ParadiseSprite.Desk.class;}}
 public static class Column extends ParadiseNPC {{spriteClass=ParadiseSprite.Column.class;}}
 public static class Throne extends ParadiseNPC {{spriteClass=ParadiseSprite.Throne.class;}}
 public static class Guide extends ParadiseNPC {
  {properties.remove(Property.IMMOVABLE);}
  @Override protected boolean act(){if(Dungeon.level instanceof ParadiseLevel){ParadiseLevel l=(ParadiseLevel)Dungeon.level;if(fieldOfView==null||fieldOfView.length!=l.length())fieldOfView=new boolean[l.length()];java.util.Arrays.fill(fieldOfView,true);int dst=l.guideStep(this);if(dst>=0&&dst!=pos){int old=pos;if(getCloser(dst)){spend(TICK);return moveSprite(old,pos);}}}spend(TICK);return true;}
  @Override public boolean interact(Char c){if(Dungeon.level instanceof ParadiseLevel&&((ParadiseLevel)Dungeon.level).tourFinished()){((ParadiseLevel)Dungeon.level).wishes();return true;}return super.interact(c);}
 }
}
