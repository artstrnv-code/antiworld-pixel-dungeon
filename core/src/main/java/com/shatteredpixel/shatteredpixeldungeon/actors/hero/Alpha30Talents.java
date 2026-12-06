package com.shatteredpixel.shatteredpixeldungeon.actors.hero;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.*;
import com.shatteredpixel.shatteredpixeldungeon.items.*;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Food;
import com.shatteredpixel.shatteredpixeldungeon.items.robot.*;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.*;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Random;
import java.util.*;
import static com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent.*;

/** Talent registration and gameplay hooks shared by the robot and the mycelium. */
public final class Alpha30Talents {
    private Alpha30Talents() {}
    private static final Talent[] ICONS={ROBOTO_JUMP,STEEL_HOOVES,COMBAT_CLEAVER,CHOP_CABBAGE,BURN,BYTECODE,AMMUNITION,DESTRUCTION,SLOW_TICKING,BLACK_PANTHER,POGO,SELF_HEALING,MUSHROOM_STRENGTH,SPORE_POP,SPORE_SHIELD,DESTROY_MUSHROOMS,HIVE_POWER,SWARM_BOOST,BAG_BOMB,MUSHROOM_BOOST,RAKING,THEY_GROW,THEY_GROW_INSIDE,THEY_SPRAY};
    public static int icon(Talent t){return Arrays.asList(ICONS).indexOf(t);}
    private static void tier(ArrayList<LinkedHashMap<Talent,Integer>> ts,int index,Talent... values){while(ts.size()<=index)ts.add(new LinkedHashMap<>());for(Talent t:values)ts.get(index).putIfAbsent(t,0);}
    public static void classTalents(HeroClass c,ArrayList<LinkedHashMap<Talent,Integer>> ts){
        if(c==HeroClass.TAINTED_DUELIST){tier(ts,0,ROBOTO_JUMP,STEEL_HOOVES,COMBAT_CLEAVER);tier(ts,1,CHOP_CABBAGE,BURN,BYTECODE);}
        else if(c==HeroClass.TAINTED_HUNTRESS){tier(ts,0,MUSHROOM_STRENGTH,SPORE_POP,SPORE_SHIELD);tier(ts,1,DESTROY_MUSHROOMS,HIVE_POWER,SWARM_BOOST);}
    }
    public static boolean subclassTalents(HeroSubClass c,ArrayList<LinkedHashMap<Talent,Integer>> ts){
        switch(c){
            case TANK:tier(ts,2,AMMUNITION,DESTRUCTION,SLOW_TICKING);return true;
            case VIAL_MASTER:tier(ts,2,BLACK_PANTHER,POGO,SELF_HEALING);return true;
            case BLIGHTED_QUEEN:tier(ts,2,BAG_BOMB,MUSHROOM_BOOST,RAKING);return true;
            case MYCELIUM_MOTHER:tier(ts,2,THEY_GROW,THEY_GROW_INSIDE,THEY_SPRAY);return true;
            default:return false;
        }
    }
    private static void give(Hero h,Item i){if(i!=null&&!i.collect())Dungeon.level.drop(i,h.pos);}
    private static void parts(Hero h,int amount){for(int i=0;i<amount;i++)give(h,RobotPart.make(Random.Int(4),1));}
    public static void upgraded(Hero h,Talent t){
        int rank=h.pointsInTalent(t);
        switch(t){
            case STEEL_HOOVES:parts(h,rank==1?3:5);break;
            case CHOP_CABBAGE:
                if(rank==1){MeleeWeapon w=null;for(int i=0;i<100;i++){MeleeWeapon candidate=Generator.randomWeapon(true);if(candidate.STRReq()<=h.STR()&&!com.shatteredpixel.shatteredpixeldungeon.Challenges.isItemBlocked(candidate)){w=candidate;break;}}if(w==null)w=new WornShortsword();give(h,w);}
                else give(h,new WeldingBadge());break;
            case BLACK_PANTHER:if(rank==1)give(h,Generator.randomUsingDefaults(Generator.Category.RING));else parts(h,16);break;
            case SELF_HEALING:h.HP=rank==1?Math.min(h.HT,h.HP+(h.HT+1)/2):h.HT;break;
            case MUSHROOM_STRENGTH:TaintedHuntressAPI.refreshCreatures(h);break;
            default:break;
        }
    }
    // Separate diagnostic RNG: cosmetic log messages do not perturb the dungeon RNG.
    private static final java.util.Random BYTECODE_RANDOM = new java.util.Random();
    // The actor thread polls a single recovery task. A worker never touches game state.
    private static java.lang.ref.WeakReference<Hero> bytecodeOwner = new java.lang.ref.WeakReference<>(null);
    private static java.util.concurrent.Future<String> bytecodePending;
    private static void clearBytecodePending() {
        if (bytecodePending != null) com.shatteredpixel.shatteredpixeldungeon.jpm.game.BytecodeLogs.cancel(bytecodePending);
        bytecodePending = null;
    }
    public static void turn(Hero h, float time) {
        int rank = h.pointsInTalent(BYTECODE);
        if (rank <= 0) {
            if (bytecodePending != null) clearBytecodePending();
            return;
        }
        if (bytecodeOwner.get() != h) {
            clearBytecodePending();
            bytecodeOwner = new java.lang.ref.WeakReference<>(h);
        }
        if (time <= 0) return;
        if (bytecodePending != null && bytecodePending.isDone()) {
            try {
                String log = bytecodePending.get(); // isDone(): never waits for the search.
                GLog.newLine(); GLog.i(log); GLog.newLine();
            } catch (java.util.concurrent.ExecutionException e) {
                GLog.i("[error]: diagnostic address recovery failed.");
            } catch (java.util.concurrent.CancellationException ignored) {
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } finally { bytecodePending = null; }
        }
        if (h.bytecodeNext <= 0 || h.bytecodeRank != rank) {
            h.bytecodeNext = com.shatteredpixel.shatteredpixeldungeon.jpm.game.BytecodeLogs.interval(rank, BYTECODE_RANDOM);
            h.bytecodeRank = rank;
        }
        h.bytecodeClock += time;
        if (h.bytecodeClock >= h.bytecodeNext && bytecodePending == null) {
            h.bytecodeClock = 0;
            h.bytecodeNext = com.shatteredpixel.shatteredpixeldungeon.jpm.game.BytecodeLogs.interval(rank, BYTECODE_RANDOM);
            try {
                bytecodePending = com.shatteredpixel.shatteredpixeldungeon.jpm.game.BytecodeLogs.submit(BYTECODE_RANDOM.nextLong());
            } catch (java.util.concurrent.RejectedExecutionException ignored) {
                // A cancelled previous-run search may still be exiting. Try on the next interval.
            }
        }
    }
    public static void jumpDamage(Hero h,int cell,int level,boolean start){int rank=h.pointsInTalent(ROBOTO_JUMP);if(rank<(start?2:1))return;for(Char c:Actor.chars())if(c.isAlive()&&c.alignment==Char.Alignment.ENEMY&&Dungeon.level.distance(cell,c.pos)<=1)c.damage(Alpha30Rules.jumpDamage(level),h);}
    public static void burn(Hero h,Food food){if(!MechanicalHunterAPI.robot(h)||!h.hasTalent(BURN)||!h.ready||!h.belongings.contains(food))return;if(food.detach(h.belongings.backpack)==null)return;for(int i=0;i<Dungeon.level.length();i++)if(Dungeon.level.distance(h.pos,i)<=1&&!Dungeon.level.solid[i])GameScene.add(Blob.seed(i,4,RobotSteam.class));h.sprite.operate(h.pos);h.spendAndNext(1f);}
    public static boolean slowFuse(){return Dungeon.hero!=null&&Dungeon.hero.hasTalent(SLOW_TICKING);}
    public static float fuseRate(int cell){return Alpha30Rules.fuseRate(Dungeon.level.distance(Dungeon.hero.pos,cell));}
    public static void blastTerrain(int center,int radius){Hero h=Dungeon.hero;if(h==null||!h.hasTalent(DESTRUCTION))return;Level l=Dungeon.level;for(int c=0;c<l.length();c++)if(l.insideMap(c)&&l.distance(c,center)<=radius&&l.getTransition(c)==null){int t=l.map[c];if(t==Terrain.DOOR||t==Terrain.OPEN_DOOR||t==Terrain.WATER||(h.pointsInTalent(DESTRUCTION)>=2&&!Dungeon.bossLevel()&&l instanceof RegularLevel&&t==Terrain.WALL&&Random.Float()<.20f)){Level.set(c,Terrain.EMPTY,l);GameScene.updateMap(c);}}Dungeon.observe();}
    public static float swarmFactor(Hero h){return h==null?1f:Alpha30Rules.swarmFactor(h.pointsInTalent(SWARM_BOOST));}
    public static int mushroomArmor(FungalMob m){Hero h=Dungeon.hero;if(h==null||Dungeon.level==null||(m.kind()!=0&&m.kind()!=3))return 0;int n=h.pointsInTalent(MUSHROOM_STRENGTH);if(n==0)return 0;for(Mob other:Dungeon.level.mobs)if(other!=m&&other instanceof FungalMob&&(((FungalMob)other).kind()==0||((FungalMob)other).kind()==3)&&other.isAlive()&&Dungeon.level.adjacent(other.pos,m.pos))return Alpha30Rules.mushroomHP(n);return 0;}
    public static boolean largeMushroom(Hero h){int n=h==null?0:h.pointsInTalent(THEY_GROW);return n>0&&Random.Float()<Alpha30Rules.largeChance(n);}
    public static void hiveDeath(int cell){Hero h=Dungeon.hero;int n=h.pointsInTalent(HIVE_POWER);if(n==0)return;int kind=Alpha30Rules.hiveKind(n,Random.Float());if(kind>0)TaintedHuntressAPI.spawnNear(cell,kind);}
    public static void infectArrival(Hero h,Level l){if(!h.hasTalent(THEY_GROW_INSIDE))return;ArrayList<Mob> candidates=new ArrayList<>();for(Mob m:l.mobs)if(m.alignment==Char.Alignment.ENEMY&&m.isAlive()&&!Char.hasProp(m,Char.Property.BOSS))candidates.add(m);for(int i=0;i<3&&!candidates.isEmpty();i++){Mob m=Random.element(candidates);candidates.remove(m);Buff.affect(m,Spores.class);}}
    public static boolean spawnBee(int cell){Level l=Dungeon.level;for(int p=0;p<l.length();p++)if(l.distance(cell,p)<=1&&TaintedHuntressAPI.growthCell(l,p)&&Actor.findChar(p)==null&&l.findMob(p)==null){SporeBee bee=new SporeBee();bee.pos=p;GameScene.add(bee);return true;}return false;}
}
