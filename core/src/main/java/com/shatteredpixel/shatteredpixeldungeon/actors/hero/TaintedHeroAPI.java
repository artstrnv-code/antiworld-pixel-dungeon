// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.actors.hero;
import com.shatteredpixel.shatteredpixeldungeon.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.items.*;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.VelvetPouch;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.*;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.*;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfUpgrade;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Kettlebell;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.Ring;
import com.shatteredpixel.shatteredpixeldungeon.items.food.*;
import com.shatteredpixel.shatteredpixeldungeon.meta.*;
import com.shatteredpixel.shatteredpixeldungeon.content.*;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.watabou.utils.*;
import java.util.*;
/** Entry point for alternative hero rules. Native hero identities remain unchanged. */
public final class TaintedHeroAPI {
    private TaintedHeroAPI(){}
    public static final String POWER_ETERNAL="tainted.warrior.power_eternal";
    public static boolean warrior(Hero h){return h!=null && h.heroClass==HeroClass.TAINTED_WARRIOR;}
    public static void init(Hero h){
        // Use the native starting strength; the permanent reward still grants +1.
        h.STR = TaintedRules.startingStrength(Hero.STARTING_STR, MetaGame.isUnlocked(POWER_ETERNAL));
        Buff.prolong(h,StartingAccuracy.class,750f);
        h.belongings.weapon=new Kettlebell();h.belongings.weapon.identify();
        new VelvetPouch().collect();Dungeon.LimitedDrops.VELVET_POUCH.drop();new Waterskin().collect();
    }
    public static void classTalents(ArrayList<LinkedHashMap<Talent,Integer>> tiers){
        for(Talent t:new Talent[]{Talent.HEAL_MEAL,Talent.COOL_HEALTH,Talent.WARRIOR_INTUITION})tiers.get(0).put(t,0);
        for(Talent t:new Talent[]{Talent.TAINTED_IRON_STOMACH,Talent.HEAVY_CRUSH,Talent.POWER_THROW,Talent.LIQUID_ARMOR})tiers.get(1).put(t,0);
    }
    public static boolean blocked(Item i){return (warrior(Dungeon.hero)&&(i instanceof PotionOfStrength||i instanceof ScrollOfUpgrade)) || TaintedMageAPI.blocks(i);}
    public static boolean strengthPotion(Hero h){return !warrior(h)||h.pointsInTalent(Talent.ETERNAL_STRENGTH)>=1;}
    /** Multiplicative accuracy bonus, without changing weapon or evasion rules. */
    public static float accuracyFactor(Hero h) {
        return warrior(h) ? TaintedRules.WARRIOR_ACCURACY_MULTIPLIER * (h.buff(StartingAccuracy.class)!=null ? TaintedRules.KETTLEBELL_ACCURACY : 1f) : 1f;
    }
    public static class StartingAccuracy extends FlavourBuff {
        {type=buffType.POSITIVE;}
        @Override public int icon(){return com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator.BLESS;}
    }
    public static void train(Hero h){
        if(!warrior(h)||com.watabou.utils.Random.Float()>=TaintedRules.trainingChance(h.STR))return;
        ArrayList<Item> choices=new ArrayList<>();choices.add(null);
        if(h.belongings.weapon()!=null)choices.add(h.belongings.weapon());
        if(h.belongings.armor()!=null)choices.add(h.belongings.armor());
        if(h.belongings.ring()!=null)choices.add(h.belongings.ring());
        if(h.belongings.misc() instanceof Ring)choices.add(h.belongings.misc());
        Item i=choices.get(com.watabou.utils.Random.Int(choices.size()));if(i==null){
            h.STR++;
            com.shatteredpixel.shatteredpixeldungeon.utils.GLog.p(com.shatteredpixel.shatteredpixeldungeon.messages.Messages.get(TaintedHeroAPI.class,"trained_strength"));
        }else{
            i.upgrade();
            com.shatteredpixel.shatteredpixeldungeon.utils.GLog.p(com.shatteredpixel.shatteredpixeldungeon.messages.Messages.get(TaintedHeroAPI.class,"trained_equipment"));
        }
    }
    public static int health(Hero h){int n=h.pointsInTalent(Talent.COOL_HEALTH);return TaintedRules.health(n);}
    public static void food(Hero h){int n=h.pointsInTalent(Talent.HEAL_MEAL);if(n>0)h.HP=Math.min(h.HT,h.HP+TaintedRules.meal(n));}
    public static int strengthBonus(Hero h){int n=0;for(GhostStrength b:h.buffs(GhostStrength.class))n+=b.amount;for(WineStrength b:h.buffs(WineStrength.class))n++;if(h.pointsInTalent(Talent.ETERNAL_STRENGTH)>=2&&h.belongings.weapon() instanceof Weapon&&((Weapon)h.belongings.weapon()).STRReq()>=18)n+=2;return n;}
    public static float damageFactor(Hero h){int crush=h.pointsInTalent(Talent.HEAVY_CRUSH);float f=TaintedRules.crushDamage(crush);f*=1+.1f*h.pointsInTalent(Talent.MASS);if(h.pointsInTalent(Talent.REAL_WEIGHT)>=3)f*=1+.02f*h.STR();if(h.pointsInTalent(Talent.COOL_WEIGHTS)>=3&&h.buff(GhostStrength.class)!=null)f*=1.1f;return f*TaintedMageAPI.damageFactor(h)*TaintedRogueAPI.damage(h);}
    public static float speedFactor(Hero h){float f=1-.05f*h.pointsInTalent(Talent.MASS);if(h.pointsInTalent(Talent.REAL_WEIGHT)>=3)f*=Math.max(.05f,1-.002f*h.STR());return f*TaintedMageAPI.speedFactor(h);}
    public static float attackDelay(Hero h){return (h.pointsInTalent(Talent.HEAVY_CRUSH)==1?1/.9f:1f)*(h.pointsInTalent(Talent.REAL_WEIGHT)>=3?1/Math.max(.05f,1-.002f*h.STR()):1f);}
    public static void moved(Hero h){int n=h.pointsInTalent(Talent.OVERWHELMING_FORCE);if(n==0)return;for(Char ch:new ArrayList<>(Actor.chars()))if(ch!=h&&ch.alignment==Char.Alignment.ENEMY&&Dungeon.level.distance(h.pos,ch.pos)==1)ch.damage(TaintedRules.sumoDamage(h.STR(),n),h);}
    public static void thrown(Hero h,Char enemy){int n=h.pointsInTalent(Talent.POWER_THROW);if(n==0||enemy==null||!enemy.isAlive()||enemy.alignment!=Char.Alignment.ENEMY||h.buff(ThrowCooldown.class)!=null)return;enemy.damage(Dungeon.depth+(n==2?5:0),h);Buff.affect(h,ThrowCooldown.class,n==1?30:25);}
    public static void potion(Hero h,Potion p,boolean useful,boolean full){
        if(h.subClass==HeroSubClass.WEIGHTLIFTER&&useful){Item i=new GhostKettlebell();if(!i.collect())Dungeon.level.drop(i,h.pos);}
        if(h.pointsInTalent(Talent.ETERNAL_STRENGTH)>=3&&(p instanceof PotionOfExperience||p instanceof PotionOfDivineInspiration))h.STR++;
        int n=h.pointsInTalent(Talent.LIQUID_ARMOR);if((n>=1&&p instanceof PotionOfHealing&&full)||(n>=2&&p instanceof PotionOfShielding))Buff.affect(h,Barrier.class).incShield(Math.round(h.HT*.25f));
    }
    public static boolean negativeTimed(Class c){return c==Blindness.class||c==Cripple.class||c==Roots.class||c==Slow.class||c==Vertigo.class||c==Weakness.class||c==Vulnerable.class||c==Paralysis.class||c==Drowsy.class||c==Hex.class;}
    public static class GhostStrength extends FlavourBuff {@Override public int icon(){return com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator.GHOST_STRENGTH;}public int amount;{type=buffType.POSITIVE;}@Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("amount",amount);}@Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);amount=b.getInt("amount");}}
    public static class WineStrength extends FlavourBuff {@Override public int icon(){return com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator.WINE_STRENGTH;}{type=buffType.POSITIVE;}}
    public static class ThrowCooldown extends FlavourBuff {@Override public int icon(){return com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator.THROW_COOLDOWN;}{type=buffType.NEUTRAL;}}
    public static class EatingGuard extends FlavourBuff {{type=buffType.POSITIVE;}}
    public static void register(){
        TaintedMageAPI.register();
        TaintedRogueAPI.register();
        TaintedHuntressAPI.register();
        MechanicalHunterAPI.register();
        HereticAPI.register();
        String[] ids={"tainted.warrior.ale","tainted.warrior.wine","tainted.warrior.shard",POWER_ETERNAL};String[] bosses={"tengu","harikoto","yog","you"};int[] icons={ItemSpriteSheet.SPOILED_ALE,ItemSpriteSheet.WINE,ItemSpriteSheet.CURSED_FREEDOM_SHARD,ItemSpriteSheet.POWER_ETERNAL};
        for(int i=0;i<ids.length;i++){MetaGame.registerUnlock(MetaProgress.Unlock.forHeroEvent(ids[i],"boss."+bosses[i],HeroClass.TAINTED_WARRIOR.name()));Alpha71.ICONS.put(ids[i],icons[i]);}
        ContentGame.registerItem("item.spoiled_ale",Generator.Category.FOOD,SpoiledAle.class,ids[0],3,ctx->true);
        ContentGame.registerItem("item.wine",Generator.Category.FOOD,Wine.class,ids[1],3,ctx->true);
        ContentGame.registerItem("item.cursed_freedom_shard",Generator.Category.FOOD,CursedFreedomShard.class,ids[2],3,ctx->true);
        ContentGame.registerCraftedItem("item.kettlebell",Kettlebell.class);ContentGame.registerCraftedItem("item.ghost_kettlebell",GhostKettlebell.class);
    }
}
