package com.shatteredpixel.shatteredpixeldungeon.levels;
import com.shatteredpixel.shatteredpixeldungeon.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.IndorBoss;
import com.shatteredpixel.shatteredpixeldungeon.effects.ForgeEffect;
import com.shatteredpixel.shatteredpixeldungeon.effects.ForgeSfx;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.watabou.utils.Random;
import java.util.*;
/** Shared telegraph and resolution geometry. Pending cells are saved by each actor. */
public final class IndorAttacks {
 public static final int FIRE=0,SHOCK=1,FROST=2,HAMMER=3,GAS=4,RAIN=5,LASER=6;
 private IndorAttacks(){}
 public static int[] line(int from,int to){Ballistica b=new Ballistica(from,to,Ballistica.STOP_SOLID);java.util.ArrayList<Integer> a=new java.util.ArrayList<>();for(int i=1;i<=b.dist;i++){int p=b.path.get(i);if(Dungeon.level.insideMap(p)&&!Dungeon.level.solid[p])a.add(p);}return a.stream().mapToInt(Integer::intValue).toArray();}
 public static int[] area(int center,int radius){Level l=Dungeon.level;java.util.ArrayList<Integer> a=new java.util.ArrayList<>();for(int p=0;p<l.length();p++)if(l.insideMap(p)&&!l.solid[p]&&l.distance(p,center)<=radius)a.add(p);return a.stream().mapToInt(Integer::intValue).toArray();}
 public static void warn(int[] cells,int delay){for(int p:cells)GameScene.targetedCell(p,delay);}
 public static void strike(Char source,int[] cells,int type,int damage){Level l=Dungeon.level;
 // Do not stack a sound for every tile of a large attack or change ordinary enemies.
 if(source instanceof IndorBoss && l.heroFOV!=null){for(int p:cells){if(l.insideMap(p)&&l.heroFOV[p]){ForgeSfx.strike(type);break;}}}
 String asset=type==FROST?"indor_frost_wave":type==SHOCK||type==LASER?"indor_shock_wave":type==HAMMER?"indor_boss_hammer":type==RAIN?"indor_fire_core":"indor_fire_wave";for(int p:cells){if(!l.insideMap(p))continue;if(l.heroFOV[p])GameScene.effect(new ForgeEffect(asset,p,false));Char c=Actor.findChar(p);if(c!=null&&c!=source&&c.isAlive()){c.damage(damage,source);if(c==Dungeon.hero&&!c.isAlive())Dungeon.fail(source);if(c.isAlive()&&type==FIRE&&!c.isImmune(Burning.class))Buff.affect(c,Burning.class).reignite(c);if(c.isAlive()&&type==FROST)Buff.prolong(c,Chill.class,5f);}
 if(type==GAS){if(Random.Int(2)==0)GameScene.add(Blob.seed(p,2,IndorGas.class));else GameScene.add(Blob.seed(p,2,IndorGas.Hot.class));}else if(type==HAMMER||type==RAIN){if(l.heroFOV[p])GameScene.effect(new ForgeEffect(Random.Int(2)==0?"indor_shock_wave":"indor_fire_wave",p,false));} } }
}
