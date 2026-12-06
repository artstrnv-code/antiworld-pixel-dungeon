package com.shatteredpixel.shatteredpixeldungeon.actors.hero;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mimic;
import com.shatteredpixel.shatteredpixeldungeon.items.*;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.*;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.food.*;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.Potion;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.Ring;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.Scroll;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ExoticScroll;
import com.watabou.utils.Reflection;
import com.shatteredpixel.shatteredpixeldungeon.items.spells.*;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.TrinketCatalyst;
import com.shatteredpixel.shatteredpixeldungeon.content.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.meta.*;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.watabou.utils.Random;
import java.util.*;

/** Alternative mage lifecycle, typed slots, economy and talents. */
public final class TaintedMageAPI {
    private TaintedMageAPI() {}
    public static final String ATOMIC="tainted.mage.atomic", FLUTE="tainted.mage.flute", BUTUR="tainted.mage.butur", SHARD=DefiledShardLoot.UNLOCK;
    public static boolean isMage(Hero h){return h!=null&&h.heroClass==HeroClass.TAINTED_MAGE;}
    public static boolean isJeweler(Hero h){return isMage(h)&&h.subClass==HeroSubClass.JEWELER;}
    public static boolean forbiddenEquipment(Hero h,Item i){return isMage(h)&&(i instanceof KindOfWeapon||i instanceof Armor);}
    public static boolean blocks(Item i){return isMage(Dungeon.hero)&&i instanceof Wand&&!(i instanceof com.shatteredpixel.shatteredpixeldungeon.items.dinosaur.FocusedFireWand);}
    public static boolean unlockedFlute(){return MetaGame.isUnlocked(FLUTE);}
    public static int trinketCap(Hero h){return TaintedMageRules.trinketCap(h!=null&&(isMage(h)||h.heroClass==HeroClass.MAGE)&&MetaGame.isUnlocked(BUTUR));}
    public static void init(Hero h){
        // The native per-run identification tables already exist at hero initialization.
        // Exotic potions and scrolls use the same tables as their regular counterparts.
        Potion.knowAllForRun();
        Scroll.knowAllForRun();
        SuperBrewer brewer=new SuperBrewer();brewer.identify();h.belongings.mageBrewer=brewer;brewer.activate(h);
        Dungeon.quickslot.setSlot(0,brewer);
        new Waterskin().collect();
        Food f=new Food();if(!Challenges.isItemBlocked(f))f.collect();
        for(int i=0;i<3;i++){Item potion=Generator.randomUsingDefaults(Generator.Category.POTION);if(!Challenges.isItemBlocked(potion))potion.collect();}
        Generator.randomUsingDefaults(Generator.Category.SCROLL).collect();
        // One additional exotic scroll, drawn uniformly from the native exotic types.
        Class<? extends ExoticScroll> exotic = Random.element(ExoticScroll.regToExo.values());
        if (exotic != null) give(h, Reflection.newInstance(exotic));

        // Use the standard ring pool; normalize the random item to a safe +0 starter.
        Ring starter = (Ring) Generator.randomUsingDefaults(Generator.Category.RING);
        starter.level(0);
        starter.setCursed(false);
        starter.identify();
        h.belongings.ring = starter;
        starter.activate(h);
        // Ring of Might can increase the initial maximum HP.
        h.updateHT(true);
    }
    public static int slotIcon(Hero h,int index){int n=TaintedMageRules.slots(isJeweler(h));return index<n?ItemSpriteSheet.ARTIFACT_HOLDER:index<n+2?ItemSpriteSheet.RING_HOLDER:ItemSpriteSheet.SUPER_BREWER;}
    public static void classTalents(ArrayList<LinkedHashMap<Talent,Integer>> tiers){
        for(Talent t:new Talent[]{Talent.MAGIC_BLOOD,Talent.MAGIC_LUNCH,Talent.CONSTANT_SUPPLY})tiers.get(0).put(t,0);
        for(Talent t:new Talent[]{Talent.IMPROVED_SNACK,Talent.MIRACLE_SPELLS,Talent.MAGIC_SMOLDER,Talent.RESIN_BREWING,Talent.LIQUID_CHARGES})tiers.get(1).put(t,0);
    }
    public static void give(Hero h,Item i){if(i!=null&&!i.collect()&&Dungeon.level!=null)Dungeon.level.drop(i,h.pos);}
    public static void spend(Hero h,float time){
        if(!isMage(h)||Dungeon.level==null||time<=0)return;
        h.mageEnergyTime+=time;
        while(h.mageEnergyTime>=TaintedMageRules.ENERGY_PERIOD){h.mageEnergyTime-=TaintedMageRules.ENERGY_PERIOD;Dungeon.energy++;}
    }
    public static Item component(){
        switch(Random.Int(4)){
            case 0:return new ArcaneResin().quantity(Random.IntRange(2,4));
            case 1:return new LiquidMetal().quantity(Random.IntRange(4,8));
            case 2:return Generator.randomUsingDefaults(Generator.Category.SEED).quantity(2);
            default:return Generator.randomUsingDefaults(Generator.Category.STONE).quantity(2);
        }
    }
    public static Item chestLoot(Item i){return isMage(Dungeon.hero)&&((i instanceof Wand&&!(i instanceof com.shatteredpixel.shatteredpixeldungeon.items.dinosaur.FocusedFireWand))||i instanceof KindOfWeapon||i instanceof Armor)?component():i;}
    public static void afterGeneration(Level l){
        if(!isMage(Dungeon.hero))return;
        int potions=0;
        for(Heap heap:l.heaps.valueList()){
            boolean chest=heap.type==Heap.Type.CHEST||heap.type==Heap.Type.LOCKED_CHEST||heap.type==Heap.Type.CRYSTAL_CHEST;
            java.util.ListIterator<Item> it=heap.items.listIterator();
            while(it.hasNext()){
                Item i=it.next();if((i instanceof Wand&&!(i instanceof com.shatteredpixel.shatteredpixeldungeon.items.dinosaur.FocusedFireWand))||chest&&(i instanceof KindOfWeapon||i instanceof Armor))it.set(component());
                if(i instanceof com.shatteredpixel.shatteredpixeldungeon.items.potions.Potion)potions+=i.quantity();
            }
        }
        float bonus=potions*TaintedMageRules.potionBonus(Dungeon.hero.pointsInTalent(Talent.CONSTANT_SUPPLY));
        int count=(int)bonus+(Random.Float()<bonus-(int)bonus?1:0);
        for(int i=0;i<count;i++){
            int cell=l.randomRespawnCell(Dungeon.hero);if(cell>=0)l.drop(Generator.random(Generator.Category.POTION),cell);
        }
    }
    public static ArrayList<Artifact> artifacts(Hero h){
        ArrayList<Artifact> a=new ArrayList<>();if(!isMage(h))return a;
        for(Item i:h.belongings.mageSlots())if(i instanceof Artifact&&h.belongings.mageEquipped(i))a.add((Artifact)i);return a;
    }
    public static boolean primary(Artifact a){return isJeweler(Dungeon.hero)&&Dungeon.hero.pointsInTalent(Talent.ARTIFACT_POWER)>=3&&Dungeon.hero.belongings.artifact()==a;}
    public static boolean enhanced(Artifact a){return isJeweler(Dungeon.hero)&&a.isEquipped(Dungeon.hero);}
    public static int virtualLevel(Artifact a){return enhanced(a)&&Dungeon.hero.pointsInTalent(Talent.POWER_FROM_ARTIFACT)>=3?1:0;}
    public static float damageFactor(Hero h){return isJeweler(h)?TaintedMageRules.damage(artifacts(h).size(),h.pointsInTalent(Talent.POWER_FROM_ARTIFACT)):1;}
    public static float speedFactor(Hero h) {
        return isMage(h) ? TaintedMageRules.MOVE_SPEED : 1f;
    }
    public static float attackSpeedFactor(Hero h) {
        return isMage(h) ? TaintedMageRules.ATTACK_SPEED : 1f;
    }
    public static float accuracyFactor(Hero h) {
        return isMage(h) ? TaintedMageRules.ACCURACY : 1f;
    }

    /** Called only by the native successful-hit path; never by thrown weapons. */
    public static void unstableBlood(Hero h, Char enemy) {
        if (!isMage(h) || h.belongings.attackingWeapon() != null || enemy == null
                || enemy == h || !enemy.isAlive() || enemy.alignment == h.alignment) return;
        switch (TaintedMageRules.bloodEffect(Random.Int(10))) {
            case BURN:
                // Native Burning also ignites flammable terrain and respects normal rules.
                Buff.affect(enemy, Burning.class).reignite(enemy);
                break;
            case POISON:
                Buff.affect(enemy, Poison.class).set(TaintedMageRules.POISON_DURATION);
                break;
            case CHILL:
                Buff.prolong(enemy, Chill.class, TaintedMageRules.CHILL_DURATION);
                break;
            case NONE:
                break;
        }
    }
    public static float rechargeFactor(Char c){if(!(c instanceof Hero)||!isJeweler((Hero)c))return 1;Hero h=(Hero)c;return TaintedMageRules.recharge(h.belongings.getAllItems(Artifact.class).size(),h.pointsInTalent(Talent.POWER_FROM_ARTIFACT));}
    public static void talentUpgraded(Hero h,Talent t){
        if(!isMage(h))return;int n=h.pointsInTalent(t);
        if(t==Talent.MAGIC_SMOLDER){if(n==1)give(h,new TrinketCatalyst());}
        if(t==Talent.ARTIFACT_POWER&&n>=2){Artifact a=Generator.randomArtifact();if(a==null){ // pool exhausted: use a fresh native artifact
                java.util.ArrayList<Class<?>> pool=new java.util.ArrayList<>();for(Class<?> c:Generator.Category.ARTIFACT.classes)if(Artifact.class.isAssignableFrom(c)&&h.belongings.getItem(c.asSubclass(Artifact.class))==null)pool.add(c);
                if(pool.isEmpty())return;a=(Artifact)com.watabou.utils.Reflection.newInstance(Random.element(pool));if(a==null)return;}
            a.setCursed(false);give(h,a.identify());}
    }
    public static void artifactUsed(Hero h){if(isJeweler(h)&&h.pointsInTalent(Talent.ARTIFACT_POWER)>=1)Buff.prolong(h,Adrenaline.class,5f);}
    public static int potionCost(Hero h,int cost,Item output){return com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.tainted.Crown33Rules.potionCost(cost,isMage(h)&&h.pointsInTalent(Talent.MAGIC_SMOLDER)>=2&&output instanceof com.shatteredpixel.shatteredpixeldungeon.items.potions.Potion);}
    public static void crafted(Hero h,int cost){if(isMage(h)&&h.hasTalent(Talent.RESIN_BREWING)&&Random.Float()<TaintedMageRules.resinChance(cost))give(h,new ArcaneResin());}
    public static void clearDamageDebuffs(Char h){for(Buff b:h.buffs())if(b instanceof Burning||b instanceof Bleeding||b instanceof Poison||b instanceof Corrosion)b.detach();}
    public static void cleanseOne(Hero h){ArrayList<Buff> list=new ArrayList<>();for(Buff b:h.buffs())if(b.type==Buff.buffType.NEGATIVE&&!(b instanceof LostInventory))list.add(b);if(!list.isEmpty())Random.element(list).detach();}
    public static void register(){
        String[] ids={ATOMIC,FLUTE,BUTUR,SHARD};String[] bosses={"tengu","harikoto","yog","you"};int[] icons={ItemSpriteSheet.ATOMIC_SPELL,ItemSpriteSheet.ENCHANTED_FLUTE,ItemSpriteSheet.EXPLOSIVE_BUTUR,ItemSpriteSheet.DEFILED_SHARD};
        for(int i=0;i<ids.length;i++){MetaGame.registerUnlock(MetaProgress.Unlock.forHeroEvent(ids[i],"boss."+bosses[i],HeroClass.TAINTED_MAGE.name()));Alpha71.ICONS.put(ids[i],icons[i]);}
        ContentGame.registerCraftedItem("item.atomic_spell",AtomicSpell.class);ContentGame.registerCraftedItem("item.magic_blood",MagicBlood.class);
        ContentGame.registerCraftedItem("item.magic_lunch",MagicLunch.class);
        ContentGame.registerCraftedItem("item.enchanted_flute",EnchantedFlute.class);
        ContentGame.registerCraftedItem("item.alchemist_gun",com.shatteredpixel.shatteredpixeldungeon.items.AlchemistGun.class);
        DefiledShardLoot.register();
    }
}
