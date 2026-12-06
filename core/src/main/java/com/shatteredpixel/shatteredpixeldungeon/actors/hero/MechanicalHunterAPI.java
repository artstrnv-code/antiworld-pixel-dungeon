package com.shatteredpixel.shatteredpixeldungeon.actors.hero;
import com.shatteredpixel.shatteredpixeldungeon.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.*;
import com.shatteredpixel.shatteredpixeldungeon.items.*;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.*;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Artifact;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.*;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Food;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.Potion;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.Scroll;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.Ring;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfFuror;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.*;
import com.shatteredpixel.shatteredpixeldungeon.items.robot.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.meta.*;
import com.shatteredpixel.shatteredpixeldungeon.content.*;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.watabou.utils.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.ListIterator;
/** Per-hero welding ledger. No static run state or synthetic equipment slots. */
public final class MechanicalHunterAPI {
    private MechanicalHunterAPI(){}
    public static final String OIL="tainted.duelist.oil", MINI="tainted.duelist.mini", GRACE="tainted.duelist.grace", SHARD="tainted.duelist.steam";
    public static class State implements Bundlable {
        public final ArrayList<MeleeWeapon> weapons=new ArrayList<>();
        public final ArrayList<Armor> armor=new ArrayList<>();
        public final ArrayList<Ring> rings=new ArrayList<>();
        public int weapon=-1,enchant=-1,hp,damage,defense;
        public float lastDelay=1;
        public transient int stealth;
        public void storeInBundle(Bundle b){b.put("weapons",weapons);b.put("armor",armor);b.put("rings",rings);b.put("weapon",weapon);b.put("enchant",enchant);b.put("hp",hp);b.put("damage",damage);b.put("defense",defense);}
        public void restoreFromBundle(Bundle b){for(Bundlable v:b.getCollection("weapons"))if(v instanceof MeleeWeapon)weapons.add((MeleeWeapon)v);for(Bundlable v:b.getCollection("armor"))if(v instanceof Armor)armor.add((Armor)v);for(Bundlable v:b.getCollection("rings"))if(v instanceof Ring)rings.add((Ring)v);weapon=b.getInt("weapon");enchant=b.getInt("enchant");hp=b.getInt("hp");damage=b.getInt("damage");defense=b.getInt("defense");}
    }
    public static boolean robot(Char c){return c instanceof Hero&&((Hero)c).heroClass==HeroClass.TAINTED_DUELIST;}
    public static boolean tank(Hero h){return robot(h)&&h.subClass==HeroSubClass.TANK;}
    public static boolean master(Hero h){return robot(h)&&h.subClass==HeroSubClass.VIAL_MASTER;}
    public static void init(Hero h){h.HT=h.HP=20;h.STR=10;SolderingIron i=new SolderingIron();i.collect();Dungeon.quickslot.setSlot(0,i);for(int k=0;k<4;k++)RobotPart.make(k,2).collect();com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Mechaspring spring=new com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Mechaspring();spring.collect();Dungeon.quickslot.setSlot(1,spring);Buff.affect(h,com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Mechaspring.Recharger.class);}
    public static void onSubclass(Hero h){if(tank(h)){Cannon c=new Cannon();if(!c.collect())Dungeon.level.drop(c,h.pos);}}
    public static boolean immune(Class c){return ToxicGas.class.isAssignableFrom(c)||ParalyticGas.class.isAssignableFrom(c)||Poison.class.isAssignableFrom(c)||Bleeding.class.isAssignableFrom(c)||Burning.class.isAssignableFrom(c)||Fire.class.isAssignableFrom(c);}
    public static void wet(Char c){if(Dungeon.level!=null&&Dungeon.level.insideMap(c.pos)&&Dungeon.level.water[c.pos])Buff.affect(c,Corrosion.class).set(2f,2+Dungeon.scalingDepth()/5);}
    private static MeleeWeapon selected(Hero h){State s=h.robotState;return s.weapon>=0&&s.weapon<s.weapons.size()?s.weapons.get(s.weapon):null;}
    public static MeleeWeapon active(Hero h){MeleeWeapon w=selected(h);return w instanceof WeldedWeapon?((WeldedWeapon)w).current():w;}
    /** Flatten only passive bonuses; keep fused weapons intact in the active pool. */
    public static ArrayList<MeleeWeapon> allWeapons(Hero h){ArrayList<MeleeWeapon> result=new ArrayList<>();for(MeleeWeapon w:h.robotState.weapons){if(w instanceof WeldedWeapon)result.addAll(Arrays.asList(((WeldedWeapon)w).components()));else result.add(w);}return result;}
    public static void advance(Hero h){MeleeWeapon w=selected(h);if(w instanceof WeldedWeapon)((WeldedWeapon)w).advance();rotate(h);}
    public static void rotate(Hero h){State s=h.robotState;if(s.weapons.isEmpty()){s.weapon=s.enchant=-1;return;}if(!s.weapons.isEmpty()){s.weapon=Random.Int(s.weapons.size());ArrayList<Integer> enchanted=new ArrayList<>();ArrayList<MeleeWeapon> all=allWeapons(h);for(int j=0;j<all.size();j++)if(all.get(j).enchantment!=null)enchanted.add(j);s.enchant=enchanted.isEmpty()?-1:Random.element(enchanted);}}
    public static int health(Hero h){return robot(h)?-5*(h.lvl-1)+h.robotState.hp:0;}
    public static int damage(Hero h){int sum=h.robotState.damage;for(MeleeWeapon w:allWeapons(h))sum+=MechanicalRules.weaponBonus(w.tier,w.level());return (h.robotState.weapons.isEmpty()&&hasRing(h,com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfForce.Force.class)?com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfForce.damageRoll(h):Hero.heroDamageIntRange(1,8))+sum;}
    public static int defense(Hero h){int n=Random.NormalIntRange(0,2)+Random.IntRange(0,1)+h.robotState.defense;for(Armor a:h.robotState.armor)n+=Math.max(0,Random.NormalIntRange(a.DRMin(),a.DRMax()));return n;}
    public static float accuracy(Hero h,Char target){MeleeWeapon w=active(h);return w==null?1f:w.accuracyFactor(h,target);}
    public static float delay(Hero h){MeleeWeapon w=active(h);return w==null?1f/RingOfFuror.attackSpeedMultiplier(h):w.delayFactor(h);}
    public static int reach(Hero h){int r=1;for(MeleeWeapon w:allWeapons(h))if(w instanceof Whip)r=Math.max(r,w.RCH);MeleeWeapon w=active(h);return w==null?r:Math.max(r,w.RCH);}
    public static Crossbow crossbow(Hero h){if(robot(h))for(MeleeWeapon w:allWeapons(h))if(w instanceof Crossbow)return (Crossbow)w;return null;}
    public static float grace(Hero h){return (h.heroClass==HeroClass.DUELIST||robot(h))&&MetaGame.isUnlocked(GRACE)&&h.belongings.attackingWeapon()==null&&(!robot(h)||h.robotState.weapons.isEmpty())?1.5f:1;}
    /** Adapt automatic abilities without recursively starting native action animations or consuming charges. */
    public static int proc(Hero h,Char enemy,int damage){
        State s=h.robotState;MeleeWeapon w=active(h);
        int level=w==null?0:w.buffedLvl();
        if(w==null)damage+=5;
        else if(w instanceof HereticKnife){damage=Math.round(damage*1.5f);Buff.affect(enemy,Bleeding.class).set(Math.max(1,damage/3));for(Char c:new ArrayList<>(Actor.chars()))if(c!=enemy&&c.isAlive()&&c.alignment==Char.Alignment.ENEMY&&Dungeon.level.distance(h.pos,c.pos)==1){c.damage(damage,h);if(c.isAlive())Buff.affect(c,Bleeding.class).set(Math.max(1,damage/3));}}
        else if(w instanceof Rapier||w instanceof Katana)damage+=w.augment.damageFactor(w instanceof Katana?8+2*level:5+Math.round(1.5f*level));
        else if(w instanceof Dagger||w instanceof Dirk||w instanceof AssassinsBlade){/* invisibility is applied after the attack animation clears it */}
        else if(w instanceof Mace||w instanceof Cudgel||w instanceof WarHammer||w instanceof HandAxe||w instanceof BattleAxe){int bonus=w instanceof Cudgel?3:w instanceof HandAxe?4:w instanceof WarHammer?6:5;damage+=w.augment.damageFactor(bonus+Math.round(1.5f*level));Buff.prolong(enemy,Daze.class,Daze.DURATION);}
        else if(w instanceof RoundShield||w instanceof Greatshield)Buff.prolong(h,RoundShield.GuardTracker.class,Math.max(1,(w instanceof Greatshield?3:5)+level)).hasBlocked=false;
        else if(w instanceof Quarterstaff)Buff.prolong(h,Quarterstaff.DefensiveStance.class,Math.max(1,3+level));
        else if(w instanceof Scimitar)Buff.prolong(h,Scimitar.SwordDance.class,Math.max(1,3+level));
        else if(w instanceof Sickle||w instanceof WarScythe){Buff.affect(enemy,Bleeding.class).set(w.augment.damageFactor(Math.max(1,Math.round(w instanceof WarScythe?30+4.5f*level:15+2.5f*level))));damage=0;}
        else if(w instanceof Spear||w instanceof Glaive){damage+=w.augment.damageFactor(w instanceof Glaive?12+Math.round(2.5f*level):9+2*level);Buff.prolong(enemy,Cripple.class,3);}
        else if(w instanceof RunicBlade)Buff.affect(h,RunicBlade.RunicSlashTracker.class).boost=3f+.5f*level;
        else if(w instanceof Whip){for(Char c:new ArrayList<>(Actor.chars()))if(c!=enemy&&c.isAlive()&&c.alignment==Char.Alignment.ENEMY&&!h.isCharmedBy(c)&&Dungeon.level.distance(h.pos,c.pos)<=reach(h)&&Dungeon.level.heroFOV[c.pos])c.damage(Math.max(1,damage/2),h);}
        else if(w instanceof Crossbow)Buff.affect(h,Crossbow.ChargedShot.class);
        else if(w instanceof SvyatozarGlory)Buff.affect(h,com.shatteredpixel.shatteredpixeldungeon.plants.Swiftthistle.TimeBubble.class).reset(4);
        else if(w instanceof Greataxe){if(h.HP*2<h.HT)damage+=w.augment.damageFactor(15+2*level);}
        else if(w instanceof Flail)damage=Math.round(damage*1.5f);
        else if(w instanceof Sai||w instanceof Gloves||w instanceof Gauntlet){Sai.ComboStrikeTracker tracker=h.buff(Sai.ComboStrikeTracker.class);if(tracker!=null){damage+=w.augment.damageFactor((w instanceof Gauntlet?5:w instanceof Sai?4:3)+level)*tracker.hits;tracker.detach();}}
        else if(w instanceof Sword||w instanceof Shortsword||w instanceof WornShortsword||w instanceof Longsword||w instanceof Greatsword){damage+=w.augment.damageFactor((w instanceof Greatsword?7:w instanceof Longsword?6:w instanceof Sword?5:w instanceof Shortsword?4:3)+level);}
        else damage+=Math.max(1,w.tier+Math.max(0,level));
        for(MeleeWeapon v:allWeapons(h))if(v instanceof SvyatozarGlory){Buff.prolong(h,Bless.class,2);break;}
        ArrayList<MeleeWeapon> all=allWeapons(h);if(s.enchant>=0&&s.enchant<all.size()&&h.buff(MagicImmune.class)==null){MeleeWeapon e=all.get(s.enchant);if(e.enchantment!=null)damage=e.enchantment.proc(e,h,enemy,damage);}
        return damage;
    }
    public static void afterAttack(Hero h,Char enemy,MeleeWeapon w,boolean hit){if(!hit||w==null)return;if(w instanceof Dagger||w instanceof Dirk||w instanceof AssassinsBlade)h.robotState.stealth=Math.max(1,2+w.buffedLvl());if(w instanceof Sword||w instanceof Shortsword||w instanceof WornShortsword||w instanceof Longsword||w instanceof Greatsword||(w instanceof Greataxe&&h.HP*2<h.HT)){if(!enemy.isAlive())h.robotState.lastDelay=0;}if(w instanceof RunicBlade&&h.buff(RunicBlade.RunicSlashTracker.class)!=null)h.buff(RunicBlade.RunicSlashTracker.class).detach();}
    public static int armorProc(Hero h,Char enemy,int damage){for(Armor a:h.robotState.armor)damage=a.proc(enemy,h,damage);return damage;}
    public static int ringBonus(Char c,Class<? extends Ring.RingBuff> type,boolean buffed){int n=0;if(robot(c))for(Ring r:((Hero)c).robotState.rings)if(r.robotBuffType()==type)n+=buffed?r.soloBuffedBonus():r.soloBonus();return n;}
    public static boolean hasRing(Char c,Class<? extends Ring.RingBuff> type){if(robot(c))for(Ring r:((Hero)c).robotState.rings)if(r.robotBuffType()==type)return true;return false;}
    public static int wealthEquipBonus(Char c){int n=0;if(robot(c))for(Ring r:((Hero)c).robotState.rings)if(r instanceof com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfWealth){int level=r.soloBuffedBonus();if(level>n)n=level+Math.min(n,2);else n+=Math.min(level,2);}return n;}
    public static int[] materials(Hero h){int[] n=new int[4];for(Item i:h.belongings)if(i instanceof RobotPart)n[((RobotPart)i).kind()]+=i.quantity();return n;}
    public static int[] cost(Hero h,int op){int n=op==4?h.STR-9:op==5?h.robotState.hp/4+1:op==6?h.robotState.damage+1:op==7?h.robotState.defense+1:1;return MechanicalRules.price(op,n);}
    public static boolean canWeld(Item i,int op){return op==1&&i instanceof MeleeWeapon||op==2&&i instanceof Armor&&!(i instanceof ClassArmor)||op==3&&i instanceof Ring;}
    public static boolean perform(Hero h,int op,Item item){if(!robot(h)||!h.isAlive()||!h.ready||op<0||op>7)return false;if(op>=1&&op<=3&&(!canWeld(item,op)||!h.belongings.contains(item)||item.isEquipped(h)))return false;if(op==0&&h.HP>=h.HT||op==4&&!MechanicalRules.strengthAllowed(h.STR))return false;com.shatteredpixel.shatteredpixeldungeon.items.robot.WeldingBadge badge=op==1?h.belongings.getItem(com.shatteredpixel.shatteredpixeldungeon.items.robot.WeldingBadge.class):null;int[] price=badge==null?cost(h,op):new int[4],have=materials(h);for(int k=0;k<4;k++)if(have[k]<price[k])return false;
        if(op>=1&&op<=3){item=item.detach(h.belongings.backpack);if(item==null)return false;item.identify();if(badge!=null)badge.detach(h.belongings.backpack);if(op==1){h.robotState.weapons.add((MeleeWeapon)item);rotate(h);}else if(op==2)h.robotState.armor.add((Armor)item);else h.robotState.rings.add((Ring)item);}
        for(Item i:new ArrayList<Item>(h.belongings.getAllItems(RobotPart.class))){RobotPart p=(RobotPart)i;int k=p.kind(),n=Math.min(p.quantity(),price[k]);price[k]-=n;for(int j=0;j<n;j++)p.detach(h.belongings.backpack);}
        if(op==0)h.HP=Math.min(h.HT,h.HP+4);else if(op==4)h.STR++;else if(op==5)h.robotState.hp+=4;else if(op==6)h.robotState.damage++;else if(op==7)h.robotState.defense++;
        h.updateHT(op==5);h.sprite.operate(h.pos);h.spendAndNext(1f);return true;
    }
    /** Crown operations share the saved welding ledger, without consuming materials or badges. */
    public static boolean fastWeld(Hero h,MeleeWeapon w){if(!robot(h)||!h.belongings.contains(w)||w.isEquipped(h)||w.tier>2||w instanceof WeldedWeapon)return false;Item removed=w.detach(h.belongings.backpack);if(removed==null)return false;w=(MeleeWeapon)removed;w.identify();h.robotState.weapons.add(w);rotate(h);return true;}
    public static boolean smelt(Hero h,Item i){if(!robot(h))return false;boolean removed=h.robotState.weapons.remove(i)||h.robotState.armor.remove(i)||h.robotState.rings.remove(i);if(!removed)return false;rotate(h);h.updateHT(false);for(int k=0;k<4;k++){Item part=RobotPart.make(k,com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.tainted.Crown33Rules.smeltYield(i.level()));if(!part.collect())Dungeon.level.drop(part,h.pos);}return true;}
    public static Item part(){return RobotPart.make(Random.Int(4),Random.IntRange(1,3));}
    public static boolean unusable(Item i){return i instanceof Potion||i instanceof Scroll||i instanceof Food||(i instanceof Wand&&!(i instanceof com.shatteredpixel.shatteredpixeldungeon.items.dinosaur.FocusedFireWand))||i instanceof Artifact;}
    public static Item replace(Item i){return master(Dungeon.hero)&&unusable(i)&&!(i instanceof PureOil)&&!(i instanceof MiniCan)&&!(i instanceof SteamShard)?part():i;}
    public static void afterGeneration(Level l){if(!robot(Dungeon.hero))return;for(Heap heap:l.heaps.valueList()){ListIterator<Item> it=heap.items.listIterator();while(it.hasNext()){Item i=it.next();Item r=replace(i);if(r!=i)it.set(r);}}if(Dungeon.bossLevel())return;for(int n=0;n<4;n++){int cell=l.randomRespawnCell(Dungeon.hero);if(cell>=0)l.drop(part(),cell);}if(Random.Float()<.7f){int cell=l.randomRespawnCell(Dungeon.hero);if(cell>=0)l.drop(bomb(),cell);}}
    public static Bomb bomb(){switch(Random.Int(10)){case 0:return new Firebomb();case 1:return new FrostBomb();case 2:return new ShrapnelBomb();case 3:return new FlashBangBomb();default:return new Bomb();}}
    public static void loot(Level l,int pos,float chance){if(robot(Dungeon.hero)&&Random.Float()<chance)l.drop(part(),pos);}
    public static void register(){String[] ids={OIL,MINI,GRACE,SHARD},bosses={"tengu","harikoto","yog","you"};int[] icons={ItemSpriteSheet.PURE_OIL,ItemSpriteSheet.MINI_CAN,ItemSpriteSheet.GRACE_ICON,ItemSpriteSheet.STEAM_SHARD};for(int j=0;j<ids.length;j++){MetaGame.registerUnlock(MetaProgress.Unlock.forHeroEvent(ids[j],"boss."+bosses[j],HeroClass.TAINTED_DUELIST.name()));Alpha71.ICONS.put(ids[j],icons[j]);}ContentGame.registerItem("item.pure_oil",Generator.Category.FOOD,PureOil.class,OIL,3,c->true);ContentGame.registerItem("item.mini_can",Generator.Category.FOOD,MiniCan.class,MINI,3,c->true);ContentGame.registerItem("item.steam_shard",Generator.Category.FOOD,SteamShard.class,SHARD,3,c->true);ContentGame.registerCraftedItem("item.soldering_iron",SolderingIron.class);ContentGame.registerCraftedItem("item.robot_cannon",Cannon.class);ContentGame.registerCraftedItem("item.welding_badge",WeldingBadge.class);}
}
