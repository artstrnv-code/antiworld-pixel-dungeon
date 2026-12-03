package com.shatteredpixel.shatteredpixeldungeon.levels;
import com.shatteredpixel.shatteredpixeldungeon.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.*;
import com.shatteredpixel.shatteredpixeldungeon.content.ForgeContent;
import com.shatteredpixel.shatteredpixeldungeon.routes.RouteGame;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.effects.ForgeSfx;
import com.watabou.utils.Bundle;
/** Arena terrain is saved by Level. No transient actor owns the flood map. */
public class ForgeBossLevel extends ForgeLevel {
 private boolean dreamOpened,dreamNoticeShown;
 public int center(){return width()/2+height()/2*width();}
 public int radius(){return ForgeRules.radius(width());}
 public boolean inFurnace(int p){return ForgeRules.hole(p%width(),p/width(),width());}
 @Override protected boolean build(){feeling=Feeling.NONE;setSize(ForgeRules.BOSS_W,ForgeRules.BOSS_W);Painter.fill(this,2,2,width()-4,height()-4,Terrain.EMPTY);for(int p=0;p<length();p++){int x=p%width(),y=p/width();if(ForgeRules.hole(x,y,width())&&!ForgeRules.island(x,y,width())&&!ForgeRules.bridge(x,y,width()))map[p]=Terrain.CHASM;}decorateForge();stairs(width()/2+(height()-6)*width(),width()/2+5*width());return true;}
 @Override protected void createMobs(){if(RouteGame.context().event("boss."+ForgeContent.BOSS)){if(!dreamOpened&&mobs.stream().noneMatch(m->m instanceof ForgeMobs.Core)){ForgeMobs.Core c=new ForgeMobs.Core();c.pos=center();mobs.add(c);}return;}if(mobs.stream().noneMatch(m->m instanceof IndorBoss)){IndorBoss b=new IndorBoss();b.pos=center();mobs.add(b);}}
 @Override protected void createItems(){}
 @Override public Mob createMob(){return null;} @Override public int mobLimit(){return 0;} @Override public Actor addRespawner(){return null;}
 @Override public int fallCell(boolean pitRoom){return entrance();}
 @Override public void playLevelMusic(){com.watabou.noosa.audio.Music.INSTANCE.play(locked?Assets.Music.CITY_BOSS:Assets.Music.CITY_1,true);}
 @Override public void seal(){super.seal();playLevelMusic();} @Override public void unseal(){super.unseal();playLevelMusic();}
 @Override public boolean activateTransition(Hero h,LevelTransition t){if(locked)return false;if(t.forkReserved!=null){GLog.i(Messages.get(this,"future"));return false;}return super.activateTransition(h,t);}
 /** Fill only the original pit during phase two, one band per tick. */
 public void heatBand(int radius){boolean changed=false;for(int p=0;p<length();p++)if(map[p]==Terrain.CHASM&&inFurnace(p)&&ForgeRules.ring(p%width(),p/width(),width())<=radius){set(p,Terrain.INDOR_METAL,this);changed=true;}if(changed){ForgeSfx.heat();GameScene.updateMap();Dungeon.observe();}}
 public void heat(){heatBand(radius());}
 public boolean canOpenDream(){return !locked&&!dreamOpened&&RouteGame.context().event("boss."+ForgeContent.BOSS)&&mobs.stream().anyMatch(m->m instanceof ForgeMobs.Core);}
 public boolean openDream(){if(!canOpenDream())return false;dreamOpened=true;for(Mob m:new java.util.ArrayList<Mob>(mobs))if(m instanceof ForgeMobs.Core){m.destroy();if(m.sprite!=null)m.sprite.killAndErase();}for(int p=0;p<length();p++)if(inFurnace(p))set(p,Terrain.INDOR_DREAM,this);GameScene.updateMap();Dungeon.observe();GameScene.flash(0x6688CCFF);GameScene.focusForge(center());return true;}
 @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("indor_dream_open",dreamOpened);b.put("indor_dream_notice",dreamNoticeShown);}
 @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);dreamOpened=b.getBoolean("indor_dream_open");dreamNoticeShown=b.getBoolean("indor_dream_notice");}

 /** Check the next band against current mobility, without making metal safe to enter. */
 public boolean canFlood(int band){
  if(Dungeon.hero.flying||!inFurnace(Dungeon.hero.pos)||ForgeRules.ring(Dungeon.hero.pos%width(),Dungeon.hero.pos/width(),width())>band)return true;
  java.util.ArrayList<Integer> cells=new java.util.ArrayList<>();for(int p=0;p<length();p++)if(inFurnace(p)&&ForgeRules.ring(p%width(),p/width(),width())<=band)cells.add(p);
  return IndorSafety.canDodge(cells.stream().mapToInt(Integer::intValue).toArray(),2);
 }
 // Flood one concentric band per two turns, from the centre towards the outside.
 public void warnFlood(int radius){for(int p=0;p<length();p++)if(inFurnace(p)&&ForgeRules.ring(p%width(),p/width(),width())<=radius&&map[p]!=Terrain.INDOR_METAL)GameScene.targetedCell(p,2f);}
 public boolean flood(int radius){boolean changed=false;for(int p=0;p<length();p++)if(inFurnace(p)&&ForgeRules.ring(p%width(),p/width(),width())<=radius&&map[p]!=Terrain.INDOR_METAL){set(p,Terrain.INDOR_METAL,this);changed=true;Char c=Actor.findChar(p);if(c!=null&&!c.flying&&!(c instanceof IndorBoss))metalDeath(c);}if(changed){ForgeSfx.heat();GameScene.updateMap();Dungeon.observe();}return radius>=radius();}
 public void metalDeath(Char c){if(c==Dungeon.hero){Hero h=(Hero)c;h.HP=0;h.die(new IndorMetalDeath());if(h.isAlive()){h.pos=entrance();h.sprite.place(h.pos);Dungeon.observe();}}else if(c instanceof Mob)c.die(IndorMetalDeath.class);}
 @Override public void occupyCell(Char c){if(!c.flying&&map[c.pos]==Terrain.INDOR_METAL){metalDeath(c);return;}super.occupyCell(c);if(c==Dungeon.hero&&map[c.pos]==Terrain.INDOR_DREAM)com.shatteredpixel.shatteredpixeldungeon.content.ParadiseContent.enter((Hero)c,this);}
 public static class IndorMetalDeath implements Hero.Doom {public void onDeath(){Dungeon.fail(this);GLog.n(Messages.get(ForgeBossLevel.class,"metal_death"));}}
 @Override public String tileName(int t){return t==Terrain.INDOR_DREAM?Messages.get(this,"dream_name"):t==Terrain.INDOR_METAL?Messages.get(this,"metal_name"):super.tileName(t);}
 @Override public String tileDesc(int t){return t==Terrain.INDOR_DREAM?Messages.get(this,"dream_desc"):t==Terrain.INDOR_METAL?Messages.get(this,"metal_desc"):super.tileDesc(t);}
 public void complete(IndorBoss b){if(RouteGame.bossDefeated(ForgeContent.BOSS)){ForgeMobs.Core c=new ForgeMobs.Core();c.pos=center();GameScene.add(c);unseal();GameScene.bossSlain();}}
}
