package com.shatteredpixel.shatteredpixeldungeon.actors.hero;
import com.shatteredpixel.shatteredpixeldungeon.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.*;
import com.shatteredpixel.shatteredpixeldungeon.items.*;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.VelvetPouch;
import com.shatteredpixel.shatteredpixeldungeon.items.food.*;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.LightGlove;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.LightFungalGrowths;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.MetalFloor;
import com.shatteredpixel.shatteredpixeldungeon.meta.*;
import com.shatteredpixel.shatteredpixeldungeon.content.*;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.watabou.utils.*;
import com.watabou.utils.Random;
import java.util.*;
/** Run-scoped floor summaries. Off-floor losses are tombstones, never loads of saved maps. */
public final class TaintedHuntressAPI {
    private TaintedHuntressAPI(){}
    public static final String KOMBUCHA="tainted.huntress.kombucha", MOONSHINE="tainted.huntress.moonshine", SHROOMED="tainted.huntress.shroomed", IMMORTALITY="tainted.huntress.immortality";
    private static final LinkedHashMap<String,Floor> floors=new LinkedHashMap<>();
    private static final Map<Integer,String> origins=new HashMap<>();
    private static int effective; private static float clock; private static Level active;
    public static class Floor implements Bundlable {
        public String key; public int depth,enemies; public int[] ids=new int[0],kinds=new int[0],dead=new int[0]; private int rats,targets;
        void recount(){rats=targets=0;for(int i=0;i<ids.length;i++)if(!contains(dead,ids[i])){if(kinds[i]==1)rats++;if(kinds[i]!=3)targets++;}}
        public final ArrayList<FungalMob.Gnoll> parked=new ArrayList<>();
        public Floor(){}
        public void storeInBundle(Bundle b){b.put("key",key);b.put("depth",depth);b.put("enemies",enemies);b.put("ids",ids);b.put("kinds",kinds);b.put("dead",dead);b.put("parked",parked);}
        public void restoreFromBundle(Bundle b){key=b.getString("key");depth=b.getInt("depth");enemies=b.getInt("enemies");ids=b.getIntArray("ids");kinds=b.getIntArray("kinds");dead=b.getIntArray("dead");parked.clear();if(b.contains("parked"))for(Bundlable v:b.getCollection("parked"))if(v instanceof FungalMob.Gnoll)parked.add((FungalMob.Gnoll)v);recount();}
    }
    public static boolean huntress(Hero h){return h!=null&&h.heroClass==HeroClass.TAINTED_HUNTRESS;}
    public static boolean mother(Hero h){return huntress(h)&&h.subClass==HeroSubClass.MYCELIUM_MOTHER;}
    public static boolean queen(Hero h){return huntress(h)&&h.subClass==HeroSubClass.BLIGHTED_QUEEN;}
    public static void init(Hero h){h.STR=8;h.HT=h.HP=12;LightGlove glove=new LightGlove();glove.identify();h.belongings.weapon=glove;LightFungalGrowths armor=new LightFungalGrowths();armor.identify();if(!Challenges.isItemBlocked(armor))h.belongings.armor=armor;new VelvetPouch().collect();Dungeon.LimitedDrops.VELVET_POUCH.drop();SporeBag bag=new SporeBag();bag.collect();Dungeon.quickslot.setSlot(0,bag);}
    private static String key(){return Dungeon.branch+":"+Dungeon.depth;}
    public static void reset(){floors.clear();origins.clear();effective=0;clock=0;active=null;}
    public static void store(Bundle b){snapshot();b.put("apd_mycelium",floors.values());b.put("apd_mycelium_clock",clock);}
    public static void restore(Bundle b){reset();if(!b.contains("apd_mycelium"))return;clock=b.getFloat("apd_mycelium_clock");for(Bundlable v:b.getCollection("apd_mycelium")){if(v instanceof Floor){Floor f=(Floor)v;floors.put(f.key,f);}}}
    public static void arrive(Level l){if(!huntress(Dungeon.hero))return;active=l;Floor f=floors.get(key());if(f!=null){for(Mob m:new ArrayList<>(l.mobs))if(m instanceof FungalMob&&contains(f.dead,m.id()))l.mobs.remove(m);f.parked.removeIf(m->contains(f.dead,m.id()));f.dead=new int[0];for(FungalMob.Gnoll m:new ArrayList<>(f.parked)){int cell=m.pos;if(!growthCell(l,cell)||l.findMob(cell)!=null||cell==Dungeon.hero.pos){cell=-1;for(int i=0;i<l.length();i++)if(growthCell(l,i)&&l.findMob(i)==null&&i!=Dungeon.hero.pos){cell=i;break;}}if(cell>=0){m.pos=cell;l.mobs.add(m);f.parked.remove(m);}}}boolean first=f==null;HostileNPC.convert(l);for(Mob m:l.mobs)if(m instanceof com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.DwarfScientist)((com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.DwarfScientist)m).makeHostile();if(first)Alpha30Talents.infectArrival(Dungeon.hero,l);snapshot();Dungeon.hero.updateHT(false);refreshCreatures(Dungeon.hero);}
    private static boolean contains(int[] a,int v){for(int i:a)if(i==v)return true;return false;}
    public static void snapshot(){if(!huntress(Dungeon.hero)||Dungeon.level==null||active!=Dungeon.level)return;Floor f=floors.get(key());if(f==null){f=new Floor();f.key=key();f.depth=Dungeon.depth;floors.put(f.key,f);}ArrayList<Integer> ids=new ArrayList<>(),kinds=new ArrayList<>();int enemies=0;for(Mob m:Dungeon.level.mobs)if(m.isAlive()){if(m instanceof FungalMob){ids.add(m.id());kinds.add(((FungalMob)m).kind());}else if(m.alignment==Char.Alignment.ENEMY)enemies+=m instanceof HostileNPC&&((HostileNPC)m).immortal()?8:1;}for(FungalMob.Gnoll m:f.parked){ids.add(m.id());kinds.add(2);}f.ids=ints(ids);f.kinds=ints(kinds);f.enemies=enemies;f.recount();recalc();}
    private static int[] ints(ArrayList<Integer> a){int[] out=new int[a.size()];for(int i=0;i<out.length;i++)out[i]=a.get(i);return out;}
    private static void recalc(){int old=effective;effective=0;for(Floor f:floors.values())for(int id:f.ids)if(!contains(f.dead,id))effective+=MyceliumRules.weight(f.depth-Dungeon.depth);if(old!=effective&&origins.isEmpty()&&huntress(Dungeon.hero))Dungeon.hero.updateHT(false);}
    public static int health(Hero h){return huntress(h)?-8+MyceliumRules.health(effective):0;}
    public static int strength(Hero h){return huntress(h)?MyceliumRules.strength(effective):0;}
    public static int damage(Hero h){return huntress(h)?(h.hasTalent(Talent.MUSHROOM_BOOST)?Alpha30Rules.permanentDamage(h.grownDamage):MyceliumRules.damage(effective)):0;}
    public static float effectiveCount(){return effective/100f;}
    public static int sporeDamage(){return MyceliumRules.sporeDamage(effective);}
    public static int interval(){return MyceliumRules.interval(effective);}
    public static float attackSpeed(Hero h){return h!=null&&(huntress(h)||h.heroClass==HeroClass.HUNTRESS)&&MetaGame.isUnlocked(SHROOMED)?1.3f:1f;}
    public static boolean immune(Hero h,Class c){return queen(h)&&(ToxicGas.class.isAssignableFrom(c)||ParalyticGas.class.isAssignableFrom(c)||CorrosiveGas.class.isAssignableFrom(c)||Poison.class.isAssignableFrom(c)||Paralysis.class.isAssignableFrom(c)||Corrosion.class.isAssignableFrom(c));}
    public static void refreshCreatures(Hero h){if(huntress(h)&&Dungeon.level!=null)for(Mob m:Dungeon.level.mobs)if(m instanceof FungalMob)((FungalMob)m).scale();}
    public static void turn(Hero h,float time){if(!huntress(h)||Dungeon.level==null||active!=Dungeon.level)return;clock+=time;while(clock>=1){clock--;lazyTick();}}
    private static void lazyTick(){float sum=0;ArrayList<Floor> candidates=new ArrayList<>();ArrayList<Float> weights=new ArrayList<>();for(Floor f:floors.values()){if(!MyceliumRules.lazyEligible(f.key.equals(key()),f.enemies,f.targets))continue;float w=MyceliumRules.risk(f.enemies,f.rats)*Alpha30Talents.swarmFactor(Dungeon.hero);sum+=w;candidates.add(f);weights.add(w);}if(sum<=0||Random.Float()>=MyceliumRules.lazyProbability(sum)*Alpha30Talents.swarmFactor(Dungeon.hero))return;float r=Random.Float()*sum;for(int i=0;i<candidates.size();i++){r-=weights.get(i);if(r>0)continue;Floor f=candidates.get(i);ArrayList<Integer> ids=new ArrayList<>();for(int j=0;j<f.ids.length;j++)if(f.kinds[j]!=3&&!contains(f.dead,f.ids[j]))ids.add(f.ids[j]);if(!ids.isEmpty()){f.dead=Arrays.copyOf(f.dead,f.dead.length+1);f.dead[f.dead.length-1]=Random.element(ids);f.recount();recalc();}return;}}
    public static boolean infectedDeath(Mob m){return m.alignment==Char.Alignment.ENEMY&&!(m instanceof FungalMob)&&!Char.hasProp(m,Char.Property.BOSS)&&m.buff(Spores.class)!=null;}
    public static void afterDeath(Mob m,boolean infected){if(m instanceof FungalMob){snapshot();if(huntress(Dungeon.hero)&&Dungeon.level!=null&&!Dungeon.level.pit[m.pos]){for(int p=0;p<Dungeon.level.length();p++)if(Dungeon.level.distance(p,m.pos)<=1&&!Dungeon.level.solid[p]){GameScene.add(Blob.seed(p,3,SporeCloud.class));Char c=Actor.findChar(p);if(c!=null&&c.alignment==Char.Alignment.ENEMY&&c.buff(Spores.class)==null)Buff.affect(c,Spores.class);}GameScene.add(Blob.seed(m.pos,6,ToxicGas.class));}return;}if(infected&&huntress(Dungeon.hero)&&Dungeon.hero.isAlive()){Alpha30Talents.hiveDeath(m.pos);int kind=m instanceof HostileNPC||m instanceof com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.DwarfScientist?3:0;int n=kind==3?1:MyceliumRules.offspring(Dungeon.hero.lvl,Random.Float());if(!(Dungeon.hero.hasTalent(Talent.THEY_SPRAY)&&Random.Float()<.10f&&Alpha30Talents.spawnBee(m.pos)))for(int i=0;i<n;i++)spawnNear(m.pos,kind);}snapshot();}
    public static Char preferredTarget(Mob m){if(!huntress(Dungeon.hero)||m.alignment!=Char.Alignment.ENEMY||m.fieldOfView==null||m.state==m.PASSIVE||m.state==m.SLEEPING||m.buff(Terror.class)!=null||m.buff(Dread.class)!=null)return null;Mob best=null;int d=Integer.MAX_VALUE;for(Mob f:Dungeon.level.mobs)if(f instanceof FungalMob&&f.isAlive()&&m.fieldOfView[f.pos]){int dist=Dungeon.level.distance(m.pos,f.pos);if(dist<d){d=dist;best=f;}}return best;}
    public static int count(){int n=0;for(Mob m:Dungeon.level.mobs)if(m instanceof FungalMob&&m.isAlive())n++;return n;}
    public static boolean spawnNear(int cell,int kind){if(Dungeon.level.pit[cell]||MetalFloor.covered(Dungeon.level,cell))return false;if(spawn(cell,kind))return true;for(int i=0;i<Dungeon.level.length();i++)if(Dungeon.level.distance(i,cell)==1&&spawn(i,kind))return true;return false;}
    /** Keep excess followers on their origin floor rather than deleting them or exceeding destination capacity. */
    public static void rememberOrigin(FungalMob.Gnoll m){origins.put(m.id(),key());}
    public static void parkFollower(FungalMob.Gnoll m){String origin=origins.remove(m.id());Floor f=floors.get(origin);if(f==null)f=floors.get(key());if(f==null){f=new Floor();f.key=key();f.depth=Dungeon.depth;floors.put(f.key,f);}f.parked.add(m);if(!contains(f.ids,m.id())){f.ids=Arrays.copyOf(f.ids,f.ids.length+1);f.kinds=Arrays.copyOf(f.kinds,f.kinds.length+1);f.ids[f.ids.length-1]=m.id();f.kinds[f.kinds.length-1]=2;}f.recount();}
    public static void followerArrived(FungalMob.Gnoll m){origins.remove(m.id());}
    public static boolean roomForFungus(Level l){int area=0,n=0;for(boolean p:l.passable)if(p)area++;for(Mob m:l.mobs)if(m instanceof FungalMob&&m.isAlive())n++;Floor f=floors.get(key());if(f!=null)n+=f.parked.size();return n<MyceliumRules.cap(area);}
    public static boolean growthCell(Level l,int cell){if(l==null||!l.insideMap(cell)||!l.passable[cell]||l.pit[cell]||MetalFloor.covered(l,cell))return false;int t=l.map[cell];return t!=com.shatteredpixel.shatteredpixeldungeon.levels.Terrain.ENTRANCE&&t!=com.shatteredpixel.shatteredpixeldungeon.levels.Terrain.ENTRANCE_SP&&t!=com.shatteredpixel.shatteredpixeldungeon.levels.Terrain.EXIT&&t!=com.shatteredpixel.shatteredpixeldungeon.levels.Terrain.UNLOCKED_EXIT&&t!=com.shatteredpixel.shatteredpixeldungeon.levels.Terrain.OPEN_DOOR&&t!=com.shatteredpixel.shatteredpixeldungeon.levels.Terrain.DOOR;}
    public static boolean spawn(int cell,int kind){Level l=Dungeon.level;if(!growthCell(l,cell)||Actor.findChar(cell)!=null||!roomForFungus(l))return false;if(kind==0&&Alpha30Talents.largeMushroom(Dungeon.hero))kind=3;FungalMob m=kind==1?new FungalMob.Rat():kind==2?new FungalMob.Gnoll():kind==3?new FungalMob.Special():new FungalMob();m.pos=cell;m.scale();m.HP=m.HT;GameScene.add(m);if((kind==0||kind==3)&&Dungeon.hero.hasTalent(Talent.MUSHROOM_BOOST))Dungeon.hero.grownDamage++;refreshCreatures(Dungeon.hero);snapshot();return true;}
    public static int spawnCrownColony(java.util.List<Integer> cells){
        Level l=Dungeon.level;int n=0;
        for(int cell:cells){
            if(!growthCell(l,cell)||Actor.findChar(cell)!=null||l.findMob(cell)!=null||Dungeon.hero.pos==cell)continue;
            FungalMob m=new FungalMob();m.crownFragile=true;m.HP=m.HT=1;m.pos=cell;GameScene.add(m);n++;
        }
        if(Dungeon.hero.hasTalent(Talent.MUSHROOM_BOOST))Dungeon.hero.grownDamage+=n;
        refreshCreatures(Dungeon.hero);snapshot();return n;
    }
    public static void register(){String[] ids={KOMBUCHA,MOONSHINE,SHROOMED,IMMORTALITY}, bosses={"tengu","harikoto","yog","you"};int[] icons={ItemSpriteSheet.KOMBUCHA,ItemSpriteSheet.MUSHROOM_MOONSHINE,ItemSpriteSheet.SHROOMED,ItemSpriteSheet.IMMORTALITY_SHARD};for(int i=0;i<ids.length;i++){MetaGame.registerUnlock(MetaProgress.Unlock.forHeroEvent(ids[i],"boss."+bosses[i],HeroClass.TAINTED_HUNTRESS.name()));Alpha71.ICONS.put(ids[i],icons[i]);}ContentGame.registerItem("item.kombucha",Generator.Category.FOOD,Kombucha.class,KOMBUCHA,3,ctx->true);ContentGame.registerItem("item.immortality_shard",Generator.Category.FOOD,ImmortalityShard.class,IMMORTALITY,3,ctx->true);ContentGame.registerCraftedItem("item.mushroom_moonshine",MushroomMoonshine.class);ContentGame.registerCraftedItem("item.spore_bag",SporeBag.class);}
}
