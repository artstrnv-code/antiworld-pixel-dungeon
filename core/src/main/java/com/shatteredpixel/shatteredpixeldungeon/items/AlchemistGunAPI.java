package com.shatteredpixel.shatteredpixeldungeon.items;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.*;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.*;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.*;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.ChaoticCenser;
import com.shatteredpixel.shatteredpixeldungeon.plants.*;
import static com.shatteredpixel.shatteredpixeldungeon.items.AlchemistGunRules.Reagent;
import java.util.*;

/** Runtime adapter for the gun. Ingredients are consumed only after the entire selection validates. */
public final class AlchemistGunAPI {
    private AlchemistGunAPI() {}
    public static boolean alchemist(Hero h){return TaintedMageAPI.isMage(h)&&h.subClass==HeroSubClass.ALCHEMIST;}
    public static void onSubclass(Hero h){if(alchemist(h)&&h.belongings.getItem(AlchemistGun.class)==null)give(h,new AlchemistGun());}
    public static void talentUpgraded(Hero h,Talent t){if(alchemist(h)&&t==Talent.GAS_WORKER&&h.pointsInTalent(t)==1)give(h,new ChaoticCenser().identify());}
    private static void give(Hero h,Item i){if(!i.collect(h.belongings.backpack))Dungeon.level.drop(i,h.pos).sprite.drop();}
    public static Reagent reagent(Hero h,Item i){
        boolean seed=i instanceof Plant.Seed;
        if(seed&&h.pointsInTalent(Talent.DEADLY_POTIONS)==0)return null;
        if(i instanceof PotionOfLiquidFlame||i instanceof PotionOfDragonsBreath||i instanceof Firebloom.Seed)return Reagent.FIRE;
        if(i instanceof PotionOfFrost||i instanceof PotionOfSnapFreeze||i instanceof Icecap.Seed)return Reagent.ICE;
        if(i instanceof PotionOfParalyticGas||i instanceof Earthroot.Seed)return Reagent.PARALYSIS;
        if(i instanceof PotionOfCorrosiveGas)return Reagent.CORROSION;
        if(i instanceof PotionOfToxicGas||i instanceof Sorrowmoss.Seed)return Reagent.GAS;
        return null;
    }
    /** A stack may be selected repeatedly only up to its actual quantity. */
    public static boolean canSelect(Hero h,Item item,Item[] slots,int replacing){
        if(item==null||reagent(h,item)==null||!h.belongings.contains(item))return false;
        int used=0;
        for(int i=0;i<slots.length;i++)if(i!=replacing&&slots[i]==item)used++;
        return used<item.quantity();
    }
    public static AlchemistGunRules.Mix preview(Hero h,Item[] slots){
        if(!alchemist(h))return null;
        ArrayList<Reagent> list=new ArrayList<>();IdentityHashMap<Item,Integer> counts=new IdentityHashMap<>();
        for(Item i:slots)if(i!=null){Reagent r=reagent(h,i);if(r==null||!h.belongings.backpack.contains(i))return null;list.add(r);int n=counts.getOrDefault(i,0)+1;if(n>i.quantity())return null;counts.put(i,n);}
        return AlchemistGunRules.mix(h.pointsInTalent(Talent.ALCHEMICAL_TRIAD),list.toArray(new Reagent[0]));
    }
    public static int shots(Hero h,Item[] slots){for(Item i:slots)if(i instanceof Plant.Seed)return AlchemistGunRules.shots(true,h.pointsInTalent(Talent.DEADLY_POTIONS));return 20;}
    public static boolean mix(Hero h,AlchemistGun gun,Item[] slots){
        AlchemistGunRules.Mix m=preview(h,slots);if(m==null||!h.belongings.backpack.contains(gun))return false;
        int shots=shots(h,slots);if(shots<=0)return false;
        for(Item i:slots)if(i!=null)i.detach(h.belongings.backpack);
        gun.load(m,shots);Item.updateQuickslot();return true;
    }
}
