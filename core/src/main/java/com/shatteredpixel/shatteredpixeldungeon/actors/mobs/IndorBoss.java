package com.shatteredpixel.shatteredpixeldungeon.actors.mobs;
import com.shatteredpixel.shatteredpixeldungeon.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.MagicalFireRoom;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ForgeSprites;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.effects.ForgeEffect;
import com.shatteredpixel.shatteredpixeldungeon.effects.ForgeSfx;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.shatteredpixel.shatteredpixeldungeon.ui.BossHealthBar;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.utils.*;
import com.watabou.utils.Random;
import java.util.ArrayList;
/** One persistent encounter actor. No actor replacement until final victory. */
public class IndorBoss extends DinosaurMob {
 public int stage;private int attackType,delay,floodRadius,rainLeft,heatRadius,rest;private boolean started, legacySafety;
 {spriteClass=ForgeSprites.Boss.class;HP=HT=800;EXP=40;maxLvl=30;defenseSkill=12;accuracy=35;low=28;high=42;state=PASSIVE;properties.add(Property.BOSS);properties.add(Property.IMMOVABLE);}
 public float floodProgress(){return Math.max(0f,Math.min(1f,floodRadius/(2f*arena().radius())));}
 private ForgeBossLevel arena(){return (ForgeBossLevel)Dungeon.level;}
 private void start(){if(!started){started=true;stage=1;arena().seal();BossHealthBar.assignBoss(this);}}
 @Override public void notice(){super.notice();start();}
 @Override public int drRoll(){return stage<=2?Random.NormalIntRange(12,24):Random.NormalIntRange(4,12);}
 @Override public boolean isInvulnerable(Class effect){return stage==3||stage==6||stage==7||super.isInvulnerable(effect);}
 @Override public void damage(int n,Object src){if(stage==0&&n>0)start();if(stage==3||stage>=6)return;if(stage<=2&&src==Dungeon.hero&&Dungeon.level.distance(pos,Dungeon.hero.pos)>1)return;super.damage(stage<=2?Math.round(n*.55f):n,src);if(stage==1&&ForgeRules.second(HP,HT))hot();if(stage==4&&ForgeRules.second(HP,HT))fallen();}
 private void hot(){stage=2;heatRadius=0;arena().heatBand(heatRadius);}
 private void clearGreenFire(){MagicalFireRoom.EternalFire fire=(MagicalFireRoom.EternalFire)Dungeon.level.blobs.get(MagicalFireRoom.EternalFire.class);if(fire!=null&&fire.volume>0)fire.fullyClear();}
 private void fallen(){stage=5;ForgeSfx.collapse();clearGreenFire();warning=new int[0];GameScene.effectOverFog(new ForgeEffect("indor_fire_core",arena().center(),true));GameScene.flash(0xAAFF8844);if(sprite!=null&&sprite.parent!=null)new com.shatteredpixel.shatteredpixeldungeon.effects.Flare(8,48).color(0xFFAA66,true).show(sprite,1.4f);PixelScene.shake(5,1f);GameScene.focusForge(arena().center());int p=safeGround();if(p>=0){pos=p;sprite.place(pos);}flying=false;}
 private int safeGround(){Level l=Dungeon.level;int best=-1,d=999;for(int p=0;p<l.length();p++)if(l.insideMap(p)&&l.passable[p]&&!l.pit[p]&&Actor.findChar(p)==null&&l.getTransition(p)==null){int n=l.distance(pos,p);if(n<d){d=n;best=p;}}return best;}
 @Override public void die(Object cause){if(stage<=2){if(stage==1)hot();arena().heat();stage=3;ForgeSfx.melt();HP=1;warning=new int[0];floodRadius=-10;flying=true;GameScene.effectOverFog(new ForgeEffect("indor_fire_core",pos,false));PixelScene.shake(4,1f);return;}if(stage==4){HP=HT/2;fallen();return;}if(stage==5){stage=6;ForgeSfx.collapse();HP=1;warning=new int[0];rainLeft=8;clearGreenFire();GameScene.flash(0x99FF6644);PixelScene.shake(6,1f);return;}if(stage==7)super.die(cause);}
 private void winged(){stage=4;ForgeSfx.emerge();HP=HT=com.shatteredpixel.shatteredpixeldungeon.content.InfinityRules.scale(1600,Dungeon.infinityCycle);properties.remove(Property.IMMOVABLE);flying=true;pos=arena().center();sprite.place(pos);BossHealthBar.assignBoss(this);GameScene.focusForge(arena().center());GameScene.effectOverFog(new ForgeEffect("indor_boss_winged",arena().center(),false,1.5f));GameScene.flash(0x66FFCC88);}
 @Override protected boolean act(){if(legacySafety){legacySafety=false;clearGreenFire();warning=new int[0];}if(!started){if(Dungeon.level.distance(pos,Dungeon.hero.pos)<=arena().radius()+2)start();else{spend(TICK);return true;}}if(stage==2&&heatRadius<arena().radius())arena().heatBand(++heatRadius);
 if(stage==3){ // two turns per band; initial warning gives a head start on the retreat.
  int next=floodRadius+1;int band=Math.floorDiv(next,2);
  // If an outside effect has made retreat impossible, hold the next band instead of forcing a death.
  if(band>=0&&band>Math.floorDiv(floodRadius,2)&&!arena().canFlood(band)){arena().warnFlood(band);spend(TICK);return true;}
  floodRadius=next;
  if(band>=0&&arena().flood(band)){winged();}else if(band>=-1)arena().warnFlood(band+1);
  spend(TICK);return true;}

 if(stage==6){if(warning.length>0&&--delay>0){IndorAttacks.warn(warning,delay);spend(TICK);return true;}if(warning.length>0){IndorAttacks.strike(this,warning,IndorAttacks.RAIN,24);warning=new int[0];}if(--rainLeft<=0){stage=7;destroy();if(sprite!=null)sprite.killAndErase();arena().complete(this);return true;}ArrayList<Integer> a=new ArrayList<>();Level l=Dungeon.level;for(int p=0;p<l.length();p++)if(l.insideMap(p)&&l.passable[p]&&!l.pit[p]&&l.distance(p,Dungeon.hero.pos)<=4)a.add(p);Random.shuffle(a);warning=a.stream().limit(5).mapToInt(Integer::intValue).toArray();if(!IndorSafety.canDodge(warning,2))warning=new int[0];delay=2;IndorAttacks.warn(warning,2);spend(TICK);return true;}
 if(paralysed>0){spend(TICK);return true;}
 if(fieldOfView==null||fieldOfView.length!=Dungeon.level.length())fieldOfView=new boolean[Dungeon.level.length()];Dungeon.level.updateFieldOfView(this,fieldOfView);
 if(stage==5){HP=Math.max(1,HP-5);if(HP<=1){die(this);spend(TICK);return true;}}
 if(warning.length>0){if(--delay<=0){IndorAttacks.strike(this,warning,attackType,attackType==IndorAttacks.HAMMER?44:attackType==IndorAttacks.GAS?1:22);warning=new int[0];rest=1;}else IndorAttacks.warn(warning,delay);spend(TICK);return true;}
 if(rest>0){rest--;spend(TICK);return true;}turns++;if(Dungeon.hero.isAlive()){int target=Dungeon.hero.pos;int choice=Random.Int(6);
 if(stage<=2){attackType=stage==2&&choice<2?IndorAttacks.GAS:Random.Int(3);warning=attackType==IndorAttacks.GAS?IndorAttacks.area(target,2):IndorAttacks.line(pos,target);}
 else if(stage==4&&choice==0){MagicalFireRoom.EternalFire fire=(MagicalFireRoom.EternalFire)Dungeon.level.blobs.get(MagicalFireRoom.EternalFire.class);if(fire!=null&&fire.volume>0){fire.fullyClear();}else IndorSafety.placeFire();spend(TICK);return true;}
 else if(choice<=2){attackType=IndorAttacks.HAMMER;warning=IndorAttacks.area(target,1);}
 else if(stage==5&&choice==3){attackType=IndorAttacks.GAS;warning=IndorAttacks.area(target,2);}
 else if(stage==5&&choice==4){attackType=Random.Int(3);warning=IndorAttacks.line(pos,target);}
 else{if(Dungeon.level.adjacent(pos,target)){attackType=IndorAttacks.HAMMER;warning=IndorAttacks.area(target,1);delay=2;if(IndorSafety.canDodge(warning,delay)){if(warning.length>0)ForgeSfx.windup();IndorAttacks.warn(warning,delay);}else warning=new int[0];spend(TICK);return true;}if(stage==4&&choice==5&&!rooted){int[] path=IndorAttacks.line(pos,target);int n=Math.min(4,path.length-1);while(n>=0){int p=path[n--];if(p!=target&&Actor.findChar(p)==null&&!Dungeon.level.solid[p]){int old=pos;move(p);spend(TICK);return moveSprite(old,pos);}}}return stepToward(target);}
 if(warning.length>0){delay=2;if(attackType!=IndorAttacks.GAS&&!IndorSafety.canDodge(warning,delay))warning=new int[0];else {ForgeSfx.windup();IndorAttacks.warn(warning,delay);}}
 }spend(TICK);return true;}
 @Override public void updateSpriteState(){super.updateSpriteState();if(started&&stage<7)BossHealthBar.assignBoss(this);if(warning.length>0)IndorAttacks.warn(warning,Math.max(1,delay));if(stage==3&&floodRadius>=-2)arena().warnFlood(Math.floorDiv(floodRadius,2)+1);}
 @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("indor_stage",stage);b.put("indor_started",started);b.put("indor_type",attackType);b.put("indor_delay",delay);b.put("indor_flood",floodRadius);b.put("indor_rain",rainLeft);b.put("indor_heat",heatRadius);b.put("indor_rest",rest);b.put("indor_flood_v2",true);}
 @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);stage=b.getInt("indor_stage");started=b.getBoolean("indor_started");attackType=b.getInt("indor_type");delay=b.getInt("indor_delay");floodRadius=b.getInt("indor_flood");rainLeft=b.getInt("indor_rain");heatRadius=b.getInt("indor_heat");rest=b.getInt("indor_rest");if(!b.getBoolean("indor_flood_v2")){legacySafety=true;if(stage==3)floodRadius*=2;if(warning.length>0)delay=Math.max(delay,2);}if(stage>=4)properties.remove(Property.IMMOVABLE);flying=stage==3||stage==4;}
}
