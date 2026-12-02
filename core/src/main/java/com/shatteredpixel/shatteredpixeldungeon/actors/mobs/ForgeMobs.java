package com.shatteredpixel.shatteredpixeldungeon.actors.mobs;
import com.shatteredpixel.shatteredpixeldungeon.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.*;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ForgeSprites;
import com.watabou.utils.*;
import com.watabou.utils.Random;
import java.util.ArrayList;
/** Four regional mobs; native combat and save hooks are retained. */
public final class ForgeMobs {
 private ForgeMobs(){}
 public static class Smith extends DinosaurMob {private int power;{spriteClass=ForgeSprites.Smith.class;HP=HT=130;low=18;high=28;accuracy=28;defenseSkill=18;EXP=12;maxLvl=25;properties.add(Property.INORGANIC);}
 @Override public int damageRoll(){return super.damageRoll()+power;}
 @Override protected boolean doAttack(Char enemy){if(Random.Int(4)==0){power+=4;spend(TICK);return true;}return super.doAttack(enemy);}
 @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("power",power);} @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);power=b.getInt("power");}}
 public static class Machine extends DinosaurMob {private int delay;{spriteClass=ForgeSprites.Machine.class;HP=HT=150;low=10;high=16;accuracy=25;EXP=13;maxLvl=25;properties.add(Property.INORGANIC);}
 @Override protected boolean act(){if(paralysed>0)return super.act();if(warning.length>0){if(--delay<=0){IndorAttacks.strike(this,warning,IndorAttacks.LASER,45);warning=new int[0];}else IndorAttacks.warn(warning,1);spend(TICK);return true;}if(seesHero()&&++turns%3==0){warning=IndorAttacks.line(pos,Dungeon.hero.pos);delay=2;IndorAttacks.warn(warning,2);spend(TICK);return true;}return super.act();}
 @Override public void updateSpriteState(){super.updateSpriteState();if(warning.length>0)IndorAttacks.warn(warning,Math.max(1,delay));}
 @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("delay",delay);} @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);delay=b.getInt("delay");}}
 public static class IndorElemental extends Elemental.ChaosElemental {{spriteClass=ForgeSprites.Elemental.class;HP=HT=42;}}
 public static class Melting extends DinosaurMob {{spriteClass=ForgeSprites.Melting.class;HP=HT=55;EXP=8;maxLvl=25;flying=true;state=WANDERING;immunities.add(Burning.class);immunities.add(com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Fire.class);}@Override protected boolean canAttack(Char c){return false;}
 @Override protected boolean act(){if(paralysed>0){spend(TICK);return true;}Level l=Dungeon.level;for(Char c:new ArrayList<Char>(Actor.chars()))if(c!=this&&c.isAlive()&&l.distance(pos,c.pos)<=1&&!c.isImmune(Burning.class))Buff.affect(c,Burning.class).reignite(c);ArrayList<Integer> cells=new ArrayList<>();for(int off:PathFinder.NEIGHBOURS8){int p=pos+off;if(l.insideMap(p)&&!l.solid[p]&&(l.passable[p]||l.pit[p])&&Actor.findChar(p)==null)cells.add(p);}if(!rooted&&!cells.isEmpty()){int old=pos;move(Random.element(cells));spend(TICK);return moveSprite(old,pos);}spend(TICK);return true;}}
 public static class Core extends Mob {{spriteClass=ForgeSprites.Core.class;HP=HT=1;EXP=0;alignment=Alignment.NEUTRAL;state=PASSIVE;flying=true;properties.add(Property.IMMOVABLE);properties.add(Property.INORGANIC);}@Override protected boolean act(){spend(TICK);return true;}@Override public boolean isInvulnerable(Class c){return true;}@Override public void damage(int n,Object source){}@Override public boolean reset(){return true;}}
}
