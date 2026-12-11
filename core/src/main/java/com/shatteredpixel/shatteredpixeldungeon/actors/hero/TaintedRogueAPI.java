package com.shatteredpixel.shatteredpixeldungeon.actors.hero;
import com.shatteredpixel.shatteredpixeldungeon.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.*;
import com.shatteredpixel.shatteredpixeldungeon.items.*;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.*;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.*;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.VelvetPouch;
import com.shatteredpixel.shatteredpixeldungeon.items.food.*;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.Potion;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.Ring;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Dagger;
import com.shatteredpixel.shatteredpixeldungeon.meta.*;
import com.shatteredpixel.shatteredpixeldungeon.content.*;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.*;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Random;
import java.util.*;
/** Shared form lifecycle for the rogue and corrupted liqueur. */
public final class TaintedRogueAPI {
    private TaintedRogueAPI() {}
    public static final String LIQUEUR="tainted.rogue.liqueur", CLOTH="tainted.rogue.cloth", GLASS="tainted.rogue.glass", YOUTH="tainted.rogue.youth";
    public static boolean rogue(Hero h){return h!=null&&h.heroClass==HeroClass.TAINTED_ROGUE;}
    public static boolean bloodied(Hero h){return rogue(h)&&h.subClass==HeroSubClass.BLOODIED;}
    public static boolean ghost(Char c){return c instanceof Hero&&((Hero)c).ghostForm;}
    public static boolean negative(Hero h){for(Buff b:h.buffs())if(b.type==Buff.buffType.NEGATIVE&&!(b instanceof Hunger))return true;return false;}
    public static boolean possible(Hero h){return rogue(h)&&h.subClass==HeroSubClass.POSSIBLE;}
    public static boolean rider(Hero h){return possible(h)&&h.hasTalent(Talent.GHOST_RIDER);}
    public static boolean invulnerable(Hero h){return ghost(h)&&!rider(h);}
    public static boolean canInteract(Hero h){return !ghost(h)||possible(h);}
    public static boolean canAttack(Char c){return !ghost(c)||possible((Hero)c);}
    public static boolean canEat(Hero h){return !ghost(h)||rider(h);}
    public static boolean allowed(Hero h,Item item){return item instanceof com.shatteredpixel.shatteredpixeldungeon.items.PortableJDollarTerminal||item instanceof com.shatteredpixel.shatteredpixeldungeon.items.world.Limerick||!ghost(h)||item instanceof PoundOfFlesh||rider(h)&&item instanceof Food||rogue(h)&&(item instanceof KingsCrown || item instanceof ClassArmor && item.isEquipped(h) && h.armorAbility instanceof com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.tainted.Crown32);}
    public static void hungerCost(Hero h,int cost){if(ghost(h)&&possible(h))Buff.affect(h,Hunger.class).affectHunger(-cost,true);}
    public static float hungerFactor(Char c){return c instanceof Hero&&possible((Hero)c)?TaintedRogueRules.hungerFactor(((Hero)c).pointsInTalent(Talent.DEVOURER)):1f;}
    public static float foodFactor(Hero h,Food f){return possible(h)&&(f instanceof MysteryMeat||f instanceof ChargrilledMeat||f instanceof FrozenCarpaccio||f instanceof StewedMeat||f instanceof MeatPie||f instanceof PhantomMeat)?TaintedRogueRules.meatFactor(h.pointsInTalent(Talent.MEAT_LOVER)):1f;}
    public static int meatRoll(Hero h){int points=h.pointsInTalent(Talent.MEAT_LOVER);return possible(h)&&points>0&&Random.Float()<.10f*points?Random.Int(4):Random.Int(5);}
    public static boolean reduceFood(){return rider(Dungeon.hero)&&Random.Float()<.35f;}
    public static float evasion(Hero h){return ghost(h)&&rider(h)?4f:1f;}
    public static void init(Hero h){
        ClothArmor armor=new ClothArmor();armor.identify();if(!Challenges.isItemBlocked(armor))h.belongings.armor=armor;
        h.belongings.weapon=new Dagger();h.belongings.weapon.identify();
        new Waterskin().collect();new VelvetPouch().collect();Dungeon.LimitedDrops.VELVET_POUCH.drop();
        PoundOfFlesh flesh=new PoundOfFlesh();flesh.identify();h.belongings.artifact=flesh;flesh.activate(h);Dungeon.quickslot.setSlot(0,flesh);
        enter(h,0,true);
    }
    public static void classTalents(ArrayList<LinkedHashMap<Talent,Integer>> tiers){
        for(Talent t:new Talent[]{Talent.CURSED_DAGGER,Talent.THIEF_KNOWLEDGE,Talent.HIDING_SHADOWS,Talent.FRIGHTENING_CLOAK})tiers.get(0).put(t,0);
        for(Talent t:new Talent[]{Talent.SURPRISE_EFFECT,Talent.DIVE_SHADOWS,Talent.AEROSOLS,Talent.LORD_RINGS,Talent.QUIET_STEPS})tiers.get(1).put(t,0);
    }
    public static void enter(Hero h,float duration,boolean force){
        if(!force&&negative(h))return;
        if(!h.ghostForm){h.ghostForm=true;h.invisible++;h.ghostOldFlying=h.flying;h.flying=true;h.ghostHP=h.HP;}
        h.ghostTime=duration;h.roguePhysicalTurns=0;refresh(h);
    }
    public static boolean leave(Hero h){
        if(!ghost(h))return true;
        if(Dungeon.level!=null&&Dungeon.level.pit[h.pos])return false;
        h.ghostForm=false;h.ghostTime=0;h.invisible=Math.max(0,h.invisible-1);h.flying=h.ghostOldFlying;h.rogueFirstAttack=true;h.roguePhysicalTurns=0;refresh(h);return true;
    }
    public static void refresh(Hero h){if(h.sprite instanceof HeroSprite&&Dungeon.hero==h)((HeroSprite)h.sprite).refreshRogueForm();}
    public static void restored(Hero h){if(h.ghostForm){h.invisible++;h.flying=true;}}
    public static void turn(Hero h,float time){
        com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.tainted.Crown32.MeatForm form=h.buff(com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.tainted.Crown32.MeatForm.class);
        if(form!=null)form.advance(h,time);
        if(ghost(h)){
            h.HP=Math.min(h.HP,h.ghostHP);
            if(h.invisible==0)h.invisible=1;
            h.flying=true;
            if(h.ghostTime>0){h.ghostTime=Math.max(0,h.ghostTime-time);if(h.ghostTime==0&&!rogue(h))leave(h);}
        }else if(rogue(h)){h.roguePhysicalTurns=Math.min(5,h.roguePhysicalTurns+time);}
    }
    public static void maintain(Hero h){checkCharges(h);if(ghost(h)){h.HP=Math.min(h.HP,h.ghostHP);h.flying=true;if(h.invisible==0)h.invisible=1;if(!rogue(h)&&h.ghostTime<=0)leave(h);}}
    public static boolean survive(Hero h){if(!bloodied(h)||Random.Float()>=TaintedRogueRules.survival(h.pointsInTalent(Talent.SELF_DESTRUCTION)))return false;h.HP=0;for(Buff b:h.buffs())if(b.type==Buff.buffType.NEGATIVE&&!(b instanceof Hunger))b.detach();enter(h,0,true);return true;}
    public static int defense(Hero h,int dr){return rogue(h)?Math.round(dr*TaintedRogueRules.PHYSICAL_FACTOR)+TaintedRogueRules.armor(h.pointsInTalent(Talent.HIDING_SHADOWS),(int)h.roguePhysicalTurns):dr;}
    public static float damage(Hero h){return rogue(h)?TaintedRogueRules.PHYSICAL_FACTOR:1f;}
    public static float enchant(Char c){return c instanceof Hero&&((Hero)c).rogueFirstAttack&&((Hero)c).pointsInTalent(Talent.CURSED_DAGGER)>=2?2f:1f;}
    public static int hit(Hero h,Char enemy,int damage){
        if(h.rogueFirstAttack&&h.hasTalent(Talent.CURSED_DAGGER))damage++;
        h.rogueFirstAttack=false;
        return damage;
    }
    public static void surprise(Hero h,Char enemy){if(!(enemy instanceof Mob)||!((Mob)enemy).surprisedBy(h))return;int n=h.pointsInTalent(Talent.SURPRISE_EFFECT);if(n==0)return;if(Random.Float()<.05f)fear(h,enemy);if(n>=2)h.rogueDodge=true;}
    public static void fear(Hero h,Char c){Buff.prolong(c,Terror.class,5f).object=h.id();}
    public static void debuff(Char c,Buff b){Hero h=Dungeon.hero;if(!rogue(h)||Dungeon.level==null||c.alignment!=Char.Alignment.ENEMY)return;int n=h.pointsInTalent(Talent.FRIGHTENING_CLOAK);if(n>0&&(b instanceof Terror||n>=2&&(b instanceof Weakness||b instanceof Cripple||b instanceof Hex||b instanceof Blindness))&&Random.Float()<.1f)recharge(h);}
    public static void recharge(Hero h){PoundOfFlesh p=h.belongings.getItem(PoundOfFlesh.class);if(p!=null)p.directCharge(1);}
    public static void thrown(Hero h,Item i,int cell){if(!(i instanceof Potion)||!rogue(h))return;int n=h.pointsInTalent(Talent.AEROSOLS);if(n>=1)recharge(h);if(n>=2)for(int off:com.watabou.utils.PathFinder.NEIGHBOURS9){int p=cell+off;if(p>=0&&p<Dungeon.level.length()&&!Dungeon.level.solid[p])GameScene.add(Blob.seed(p,5,SmokeScreen.class));}}
    public static int ringBonus(Ring ring){Hero h=Dungeon.hero;if(!rogue(h)||h.belongings==null)return 0;int n=h.pointsInTalent(Talent.LORD_RINGS);return n>=1&&h.belongings.ring()==ring||n>=2&&ring.isEquipped(h)?1:0;}
    public static void materialized(Hero h){
        int n=h.pointsInTalent(Talent.DEMONIC_ENTITY),m=h.pointsInTalent(Talent.BLOOD_MAGIC);
        for(Char c:new ArrayList<>(Actor.chars()))if(c.alignment==Char.Alignment.ENEMY&&Dungeon.level.distance(c.pos,h.pos)<=3&&Random.Float()<TaintedRogueRules.fearChance(m))fear(h,c);
        if(Random.Float()<TaintedRogueRules.spawnChance(n)){
            ArrayList<Integer> cells=new ArrayList<>();for(int off:com.watabou.utils.PathFinder.NEIGHBOURS8){int p=h.pos+off;if(Dungeon.level.insideMap(p)&&Dungeon.level.passable[p]&&Actor.findChar(p)==null)cells.add(p);}
            for(int i=0;i<TaintedRogueRules.spawnCount(n)&&!cells.isEmpty();i++){
                Mob mob=Dungeon.level.createMob();if(mob==null)break;int p=Random.element(cells);cells.remove(Integer.valueOf(p));mob.pos=p;mob.state=mob.HUNTING;GameScene.add(mob);mob.beckon(h.pos);
                if(n>0){mob.EXP=Math.round(mob.EXP*1.5f);switch(Random.Int(4)){case 0:fear(h,mob);break;case 1:Buff.prolong(mob,Weakness.class,5);break;case 2:Buff.prolong(mob,Blindness.class,5);break;default:Buff.prolong(mob,Hex.class,5);}}
            }
        }
        // Native Rage behavior, without consuming a scroll or spending an additional turn.
        if(Random.Float()<TaintedRogueRules.CALL_CHANCE)for(Mob mob:Dungeon.level.mobs.toArray(new Mob[0])){mob.beckon(h.pos);if(mob.alignment!=Char.Alignment.ALLY&&Dungeon.level.heroFOV[mob.pos])Buff.prolong(mob,Amok.class,5);}
    }
    private static void checkCharges(Hero h){
        if(!(rogue(h)||h.heroClass==HeroClass.ROGUE)||!MetaGame.isUnlocked(YOUTH))return;
        java.util.IdentityHashMap<Item,Boolean> next=new java.util.IdentityHashMap<>();
        for(Item i:h.belongings){boolean full;if(i instanceof Artifact)full=((Artifact)i).apdFullyCharged();else if(i instanceof com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand){com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand w=(com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand)i;full=w.curCharges>=w.maxCharges;}else continue;
            if(full&&Boolean.FALSE.equals(h.rogueChargeState.get(i)))charged(i);next.put(i,full);}
        h.rogueChargeState=next;
    }
    public static void charged(Item i){Hero h=Dungeon.hero;if(h!=null&&(rogue(h)||h.heroClass==HeroClass.ROGUE)&&MetaGame.isUnlocked(YOUTH))GLog.i(Messages.get(TaintedRogueAPI.class,"charged",i.name()));}
    public static void register(){
        String[] ids={LIQUEUR,CLOTH,GLASS,YOUTH},bosses={"tengu","harikoto","yog","you"};int[] icons={ItemSpriteSheet.CORRUPTED_LIQUEUR,ItemSpriteSheet.CLOTH_PLUS,ItemSpriteSheet.GLASS_SHARD,ItemSpriteSheet.ETERNAL_YOUTH};
        for(int i=0;i<ids.length;i++){MetaGame.registerUnlock(MetaProgress.Unlock.forHeroEvent(ids[i],"boss."+bosses[i],HeroClass.TAINTED_ROGUE.name()));Alpha71.ICONS.put(ids[i],icons[i]);}
        ContentGame.registerItem("item.corrupted_liqueur",Generator.Category.FOOD,CorruptedLiqueur.class,LIQUEUR,3,ctx->true);
        ContentGame.registerItem("item.cloth_plus",Generator.Category.ARMOR,ClothArmorPlus.class,CLOTH,3,ctx->true);
        ContentGame.registerItem("item.glass_shard",Generator.Category.FOOD,GlassShard.class,GLASS,3,ctx->true);
        ContentGame.registerCraftedItem("item.pound_of_flesh",PoundOfFlesh.class);
    }
}
