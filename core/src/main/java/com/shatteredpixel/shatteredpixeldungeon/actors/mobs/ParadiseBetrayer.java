package com.shatteredpixel.shatteredpixeldungeon.actors.mobs;
import com.shatteredpixel.shatteredpixeldungeon.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.*;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.FinalRegionSprite;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.watabou.utils.Bundle;
/** Frozen summoner, then invisible pursuer; the last words are a persisted invulnerable phase. */
public class ParadiseBetrayer extends AncientExpansionMobs.LargeBoss {
 private int ticks,dialog=-1,priorHero=-1;
 {spriteClass=FinalRegionSprite.Betrayer.class;stats(750,28,42,45,25,8,0,40);}
 @Override protected int size(){return 1;}@Override protected String bossId(){return "betrayer";}
 public boolean frozen(){return HP>HT/2&&dialog<0;}
 @Override protected int minimumHealthAfterDamage(){return 1;}
 @Override public boolean isInvulnerable(Class c){return dialog>=0||super.isInvulnerable(c);}
 @Override public void damage(int n,Object src){if(dialog>=0)return;super.damage(n,src);if(HP<=HT/20)beginLast();}
 private void beginLast(){if(dialog>=0)return;HP=Math.max(1,HP);dialog=0;Invisibility.dispel(this);Dungeon.hero.interrupt();}
 @Override public void die(Object src){if(dialog==7){HP=0;super.die(src);}else beginLast();}
 private void summon(){Level l=Dungeon.level;int count=0;for(Mob m:l.mobs)if(m instanceof ParadiseCityMobs.Guard)count++;if(count>=6)return;for(int p:around(2))if(l.passable[p]&&!l.solid[p]&&Actor.findChar(p)==null&&l.getTransition(p)==null){ParadiseCityMobs.Guard guard=new ParadiseCityMobs.Guard();guard.pos=p;guard.state=guard.HUNTING;GameScene.add(guard,1);if(sprite instanceof FinalRegionSprite)((FinalRegionSprite)sprite).cast();break;}}
 private void behind(){Level l=Dungeon.level;int h=Dungeon.hero.pos;int dx=priorHero<0?Integer.signum(h%l.width()-pos%l.width()):Integer.signum(h%l.width()-priorHero%l.width());int dy=priorHero<0?Integer.signum(h/l.width()-pos/l.width()):Integer.signum(h/l.width()-priorHero/l.width());int best=-1,score=Integer.MIN_VALUE;for(int p:AncientGeometry.neighbors8(l.width(),l.height(),h))if(fits(p)){int v=-(p%l.width()-h%l.width())*dx-(p/l.width()-h/l.width())*dy;if(v>score){best=p;score=v;}}if(best>=0){ScrollOfTeleportation.appear(this,best);Buff.affect(this,Invisibility.class,3f);if(sprite instanceof FinalRegionSprite)((FinalRegionSprite)sprite).vanish();}}
 @Override protected boolean act(){if(dialog>=0){String[] lines={"Нет! Ты безумец, если хочешь ступить в земли Джинна!","Даже армия с ним не совладала!","...","Только если ты не...","...герой пророчества, да, "+SPDSettings.apdPlayerName()+"?","Хах. Тогда милости просим, Ваттэ."};if(dialog<lines.length){yell(lines[dialog++]);if(dialog==lines.length&&sprite instanceof FinalRegionSprite)((FinalRegionSprite)sprite).last();Dungeon.hero.interrupt();spend(TICK);return true;}dialog=7;HP=0;super.die(this);return true;}
  if(!ready()){spend(TICK);return true;}ticks++;if(ticks%5==1)summon();if(!frozen()){if(ticks%5==0)behind();else if(range()<=1){Invisibility.dispel(this);attack(Dungeon.hero);if(sprite instanceof FinalRegionSprite)((FinalRegionSprite)sprite).strike();}else step(false);}priorHero=Dungeon.hero.pos;spend(TICK);return true;}
 @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("betrayer_ticks",ticks);b.put("betrayer_dialog",dialog);b.put("betrayer_prior",priorHero);}
 @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);ticks=b.getInt("betrayer_ticks");dialog=b.contains("betrayer_dialog")?b.getInt("betrayer_dialog"):-1;priorHero=b.contains("betrayer_prior")?b.getInt("betrayer_prior"):-1;}
}
