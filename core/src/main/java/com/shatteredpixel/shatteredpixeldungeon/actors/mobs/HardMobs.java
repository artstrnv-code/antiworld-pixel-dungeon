// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.actors.mobs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.content.HardBestiary;
import com.shatteredpixel.shatteredpixeldungeon.content.HardBestiaryRules;
import com.shatteredpixel.shatteredpixeldungeon.content.LinkedMobAPI;
import com.shatteredpixel.shatteredpixeldungeon.items.*;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.LeatherArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.food.FrozenCarpaccio;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.GooBlob;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Crossbow;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Whip;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.darts.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.HardMobSprite;
import com.watabou.utils.*;
import java.util.ArrayList;

/** Regional hard-mode enemies; native hit resolution, buffs and actor scheduling. */
public final class HardMobs {
    private HardMobs() {}
    public abstract static class Base extends Mob {
        protected int minDamage,maxDamage,accuracy,armor;
        protected int turns;
        protected void stats(int hp,int lo,int hi,int acc,int def,int dr,int xp,int max){HP=HT=hp;minDamage=lo;maxDamage=hi;accuracy=acc;defenseSkill=def;armor=dr;EXP=xp;maxLvl=max;}
        @Override public int damageRoll(){return Random.NormalIntRange(minDamage,maxDamage);}
        @Override public int attackSkill(Char c){return accuracy;}
        @Override public int drRoll(){return super.drRoll()+Random.NormalIntRange(0,armor);}
        @Override public boolean reset(){return true;}
        protected void refreshVision(){if(fieldOfView==null||fieldOfView.length!=Dungeon.level.length())fieldOfView=new boolean[Dungeon.level.length()];Dungeon.level.updateFieldOfView(this,fieldOfView);}
        protected boolean seesHero(){refreshVision();return Dungeon.hero!=null&&Dungeon.hero.isAlive()&&Dungeon.hero.invisible<=0&&ray(Dungeon.hero,viewDistance);}
        protected boolean ray(Char c,int range){return Dungeon.level.distance(pos,c.pos)<=range&&new Ballistica(pos,c.pos,Ballistica.PROJECTILE).collisionPos==c.pos;}
        protected boolean wander(){
            if(paralysed>0||rooted){spend(TICK);return true;}
            ArrayList<Integer> choices=new ArrayList<>();Level l=Dungeon.level;
            for(int o:PathFinder.NEIGHBOURS8){int c=pos+o;if(HardBestiary.free(l,c,true)&&com.shatteredpixel.shatteredpixeldungeon.items.AlchemistEffects.canMove(this,c))choices.add(c);}
            int old=pos;if(!choices.isEmpty())move(Random.element(choices));spend(1f/speed());if(old!=pos)return moveSprite(old,pos);return true;
        }
        protected void drop(Item i){if(i!=null)Dungeon.level.drop(i,pos).sprite.drop();}
        @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("hard_turns",turns);}
        @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);turns=b.getInt("hard_turns");}
    }
    public abstract static class Neutral extends Base {
        {alignment=Alignment.NEUTRAL;state=PASSIVE;}
        @Override protected boolean act(){return wander();}
        @Override public void damage(int n,Object src){super.damage(n,src);if(isAlive()){alignment=Alignment.NEUTRAL;state=PASSIVE;}}
        @Override public void aggro(Char c){}
        @Override public void beckon(int c){}
        @Override public int damageRoll(){return 0;}
    }
    public static class Snail extends Neutral {
        {spriteClass=HardMobSprite.Snail.class;stats(14,0,0,0,2,1,0,5);baseSpeed=.5f;}
        @Override public void move(int step,boolean travelling){int from=pos;super.move(step,travelling);if(pos!=from&&travelling)GameScene.add(Blob.seed(from,HardBestiaryRules.TRAIL_TURNS,SnailTrail.class));}
    }
    public static class NightmareAnt extends Base {{spriteClass=HardMobSprite.NightmareAnt.class;stats(8,1,4,8,2,1,1,5);}}
    public static class GauntAlbinoRat extends Base {
        {spriteClass=HardMobSprite.GauntAlbinoRat.class;stats(20,2,5,10,4,2,2,6);properties.add(Property.ICY);}
        @Override public int attackProc(Char c,int damage){int d=super.attackProc(c,damage);if(d>0)Buff.affect(c,Chill.class,3f);return d;}
        @Override public void rollToDropLoot(){drop(new FrozenCarpaccio());}
    }
    public static class Snowball extends Neutral {{spriteClass=HardMobSprite.Snowball.class;stats(36,0,0,0,0,1,0,5);properties.add(Property.INORGANIC);}}

    public static class GnollConvict extends Base {
        public int chain,slot,previousId;
        @Override public float spawningWeight(){return 1f/3f;}
        public boolean lastTurn,finishing;
        {spriteClass=HardMobSprite.GnollConvict.class;stats(10,2,5,12,5,1,2,12);}
        @Override protected boolean act(){
            ArrayList<GnollConvict> group=LinkedMobAPI.members(this);
            if(group.isEmpty()||group.get(0)!=this){spend(TICK);return true;}
            if(lastTurn){
                // One final group action; then all members die, once, with ordinary loot resolution.
                for(GnollConvict g:group)if(g.paralysed==0&&g.isAlive()&&Dungeon.hero.isAlive()&&Dungeon.level.adjacent(g.pos,Dungeon.hero.pos))g.attack(Dungeon.hero,1.5f,0,1f);
                for(GnollConvict g:group){g.finishing=true;g.HP=0;g.die(this);}spend(TICK);return true;
            }
            if(paralysed>0){spend(TICK);return true;}
            boolean attack=false;
            if(Dungeon.hero.isAlive()&&Dungeon.hero.invisible<=0)for(GnollConvict g:group)if(g.paralysed==0&&Dungeon.level.adjacent(g.pos,Dungeon.hero.pos)&&Dungeon.hero.isAlive()){g.attack(Dungeon.hero);attack=true;}
            if(attack){spend(TICK);return true;}
            // Shift the ordered chain through the leader's previous cells. Do not stretch it across obstacles.
            boolean mobile=true;for(GnollConvict g:group)if(g.rooted||g.paralysed>0)mobile=false;
            int old=pos;int[] prev=new int[group.size()];for(int i=0;i<group.size();i++)prev[i]=group.get(i).pos;
            if(mobile){if(seesHero())getCloser(Dungeon.hero.pos);else return chainWander(group,prev);}
            if(pos!=old)follow(group,prev);spend(TICK);return pos!=old?moveSprite(old,pos):true;
        }
        private boolean chainWander(ArrayList<GnollConvict> group,int[] prev){
            ArrayList<Integer> choices=new ArrayList<>();for(int o:PathFinder.NEIGHBOURS8)if(HardBestiary.free(Dungeon.level,pos+o,true))choices.add(pos+o);
            if(!choices.isEmpty())move(Random.element(choices));if(pos!=prev[0])follow(group,prev);spend(TICK);return pos!=prev[0]?moveSprite(prev[0],pos):true;
        }
        private void follow(ArrayList<GnollConvict> group,int[] prev){
            for(int i=1;i<group.size();i++){GnollConvict g=group.get(i);int dest=prev[i-1];if(Actor.findChar(dest)==null&&Dungeon.level.passable[dest]){g.move(dest,false);if(g.sprite!=null)g.sprite.place(g.pos);}}
        }
        @Override public void die(Object cause){if(finishing){super.die(cause);return;}HP=1;LinkedMobAPI.berserk(this);}
        @Override public void rollToDropLoot(){if(Random.Float()<.01f)drop(Generator.randomArtifact());}
        @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("chain",chain);b.put("slot",slot);b.put("previous_id",previousId);b.put("last_turn",lastTurn);}
        @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);chain=b.getInt("chain");slot=b.getInt("slot");previousId=b.getInt("previous_id");lastTurn=b.getBoolean("last_turn");}
    }
    public static class SleepingGuard extends Base {
        private boolean awake;
        {spriteClass=HardMobSprite.SleepingGuard.class;stats(70,12,20,18,10,5,6,14);state=SLEEPING;}
        public void wake(int cell){awake=true;state=WANDERING;super.beckon(cell);}
        public boolean awake(){return awake;}
        @Override protected boolean act(){if(!awake){state=SLEEPING;spend(TICK);return true;}return super.act();}
        @Override public void beckon(int cell){if(awake)super.beckon(cell);}
        @Override public void aggro(Char c){if(awake)super.aggro(c);}
        @Override public void damage(int n,Object src){super.damage(n,src);if(!awake&&isAlive())state=SLEEPING;}
        @Override public void rollToDropLoot(){if(Random.Float()<.65f)drop(Generator.random(Random.Int(2)==0?Generator.Category.POTION:Generator.Category.SCROLL));}
        @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("awake",awake);}
        @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);awake=b.getBoolean("awake");if(!awake)state=SLEEPING;}
    }
    public static class Imp extends Base {
        {spriteClass=HardMobSprite.Imp.class;stats(15,1,3,10,8,0,3,12);baseSpeed=1.25f;properties.add(Property.FIERY);}
        @Override protected boolean act(){if(paralysed==0&&seesHero()){int old=pos;if(getFurther(Dungeon.hero.pos)){spend(1f/speed());return moveSprite(old,pos);}spend(TICK);return true;}return wander();}
        @Override public void move(int step,boolean travelling){int old=pos;super.move(step,travelling);if(travelling&&old!=pos)GameScene.add(Blob.seed(old,3,Fire.class));}
    }
    public static class Torturer extends Base {
        {spriteClass=HardMobSprite.Torturer.class;stats(35,6,12,16,10,3,6,14);}
        @Override protected boolean canAttack(Char c){return super.canAttack(c)||ray(c,3);}
        @Override public void rollToDropLoot(){drop(new Whip());if(Random.Float()<.25f)drop(new LeatherArmor());}
    }
    public static class Piper extends Base {
        {spriteClass=HardMobSprite.Piper.class;stats(52,7,13,22,15,4,8,19);}
        @Override protected boolean canAttack(Char c){return super.canAttack(c)||ray(c,6);}
        @Override public int attackProc(Char c,int damage){
            // Native tipped-dart effects, with no inventory or thrown-item recovery.
            Dart dart=Random.oneOf(new Dart(),new PoisonDart(),new ChillingDart(),new BlindingDart(),new ParalyticDart(),new IncendiaryDart(),new AdrenalineDart(),new CleansingDart(),new DisplacingDart(),new HealingDart(),new HolyDart(),new RotDart(),new ShockingDart());
            return super.attackProc(c,dart.procAsEnemy(this,c,damage));
        }
        @Override public void rollToDropLoot(){drop(new Crossbow());}
    }
    public static class Trumpeter extends Base {
        {spriteClass=HardMobSprite.Trumpeter.class;stats(44,8,15,21,13,4,7,19);}
        @Override protected boolean act(){if(paralysed==0&&++turns%4==0&&seesHero())for(Mob m:new ArrayList<>(Dungeon.level.mobs))if(m!=this&&m.isAlive()&&m.alignment==alignment&&Dungeon.level.distance(pos,m.pos)<=3){switch(Random.Int(4)){case 0:Buff.affect(m,Bless.class,4f);break;case 1:Buff.affect(m,Haste.class,4f);break;case 2:Buff.affect(m,Adrenaline.class,4f);break;default:Buff.affect(m,Barrier.class).incShield(5);}}return super.act();}
    }
    public abstract static class StillEgg extends Base {
        {state=PASSIVE;properties.add(Property.IMMOVABLE);stats(8,0,0,0,0,0,0,19);}
        @Override protected boolean act(){spend(TICK);return true;}
    }
    public static class EggWithinEgg extends StillEgg {
        {spriteClass=HardMobSprite.EggWithinEgg.class;}
        @Override public void die(Object src){int p=pos;super.die(src);HardBestiary.spawnNear(Dungeon.level,new DinosaurMob.Tyrannosaurus(),p,true);}
    }
    public static class RottenEgg extends StillEgg {
        {spriteClass=HardMobSprite.RottenEgg.class;}
        @Override public void damage(int dmg,Object src){if(dmg>0&&isAlive())GameScene.add(Blob.seed(pos,8,ToxicGas.class));super.damage(dmg,src);}
        @Override public void rollToDropLoot(){drop(new GooBlob());}
    }
    public static class BeardedElder extends Base {
        private int alarmCooldown;
        {spriteClass=HardMobSprite.BeardedElder.class;stats(55,4,9,18,12,3,9,24);}
        @Override protected boolean act(){if(alarmCooldown>0)alarmCooldown--;if(paralysed==0&&alarmCooldown==0&&seesHero()){HardBestiary.summonAlarm(Dungeon.hero.pos);alarmCooldown=8;spend(TICK);return true;}return wander();}
        @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("alarm_cd",alarmCooldown);}
        @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);alarmCooldown=b.getInt("alarm_cd");}
    }
    public static class FlamingAssassin extends Base {
        {spriteClass=HardMobSprite.FlamingAssassin.class;stats(66,11,20,28,20,5,10,24);}
        @Override protected boolean canAttack(Char c){return super.canAttack(c)||ray(c,7);}
        @Override public int attackProc(Char c,int damage){Level l=Dungeon.level;for(int o:PathFinder.NEIGHBOURS9){int p=c.pos+o;if(l.insideMap(p)&&!l.solid[p])GameScene.add(Blob.seed(p,3,Fire.class));}return super.attackProc(c,damage);}
    }
    public static class SqlSpecialist extends Base {
        private int response=-1;
        {spriteClass=HardMobSprite.SqlSpecialist.class;stats(65,10,17,25,16,3,10,24);}
        @Override protected boolean act(){
            if(paralysed>0)return super.act();
            if(response>=0){int p=response;response=-1;com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter.get(p).burst(com.shatteredpixel.shatteredpixeldungeon.effects.Speck.factory(com.shatteredpixel.shatteredpixeldungeon.effects.Speck.LIGHT),8);Char c=Actor.findChar(p);if(c!=null&&c!=this){c.damage(damageRoll(),this);if(c==Dungeon.hero&&!c.isAlive())Dungeon.fail(this);}spend(TICK);return true;}
            if(seesHero()&&++turns%3==0){response=Dungeon.hero.pos;GameScene.targetedCell(response,1f);spend(TICK);return true;}return super.act();
        }
        @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("response",response);}
        @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);response=b.contains("response")?b.getInt("response"):-1;}
    }
    public static class BackedUpAutomaton extends Base {
        public boolean copy;
        {spriteClass=HardMobSprite.BackedUpAutomaton.class;stats(75,12,20,26,17,6,10,24);properties.add(Property.INORGANIC);}
        @Override public void die(Object src){int p=pos;boolean backup=!copy;copy=true;super.die(src);if(backup)HardBestiary.backup(p);}
        @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("backup_copy",copy);}
        @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);copy=b.getBoolean("backup_copy");}
    }
    public static class OrdinaryDemon extends Base {{spriteClass=HardMobSprite.OrdinaryDemon.class;stats(90,15,25,32,22,7,12,30);properties.add(Property.DEMONIC);}}
    public static class JackInTheBox extends Base {{spriteClass=HardMobSprite.JackInTheBox.class;stats(30,4,8,22,10,1,3,30);properties.add(Property.DEMONIC);}}
    public static class Vampire extends Base {
        private volatile boolean bat;
        private int normalHT;
        {spriteClass=HardMobSprite.Vampire.class;stats(100,14,23,31,21,7,12,30);properties.add(Property.UNDEAD);}
        public boolean batForm(){return bat;}
        @Override protected boolean act(){if(paralysed==0&&seesHero()&&++turns%5==0){int oldMax=HT;bat=!bat;flying=bat;if(bat){normalHT=HT;HT=HardBestiaryRules.batMax(HT);}else HT=Math.max(1,normalHT);HP=HardBestiaryRules.transformHealth(HP,oldMax,HT);spend(TICK);return true;}return super.act();}
        @Override public int drRoll(){return bat?Random.IntRange(0,2):super.drRoll();}
        @Override public void damage(int dmg,Object src){super.damage(bat?dmg:Math.round(dmg*.8f),src);}
        @Override public boolean attack(Char c,float multi,float bonus,float acc){int before=c.HP;boolean hit=super.attack(c,multi,bonus,acc);if(hit&&c==Dungeon.hero&&isAlive())HP=Math.min(HT,HP+Math.max(0,before-c.HP));return hit;}
        @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("bat",bat);b.put("normal_ht",normalHT);}
        @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);bat=b.getBoolean("bat");flying=bat;normalHT=b.getInt("normal_ht");}
    }
    public static class SleepingDead extends Base {
        {spriteClass=HardMobSprite.SleepingDead.class;stats(88,13,22,30,17,5,11,30);properties.add(Property.UNDEAD);state=SLEEPING;}
        @Override protected boolean act(){if(paralysed==0&&++turns%3==0){Level l=Dungeon.level;for(int o:PathFinder.NEIGHBOURS9){int p=pos+o;if(l.insideMap(p)&&!l.solid[p])GameScene.add(Blob.seed(p,5,SmokeScreen.class));}}return super.act();}
    }
}
