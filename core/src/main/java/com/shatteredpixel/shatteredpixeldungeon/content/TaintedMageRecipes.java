package com.shatteredpixel.shatteredpixeldungeon.content;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.*;
import com.shatteredpixel.shatteredpixeldungeon.items.*;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.AlchemistsToolkit;
import com.shatteredpixel.shatteredpixeldungeon.items.food.*;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.*;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.brews.Superfrost;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.*;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.*;
import com.shatteredpixel.shatteredpixeldungeon.items.spells.*;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.Runestone;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.Trinket;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.TrinketCatalyst;
import com.shatteredpixel.shatteredpixeldungeon.meta.MetaGame;
import com.shatteredpixel.shatteredpixeldungeon.plants.Plant;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;
import java.util.*;

/** Talent- and station-gated recipes. Matches counts, not order or distinct stacks. */
public final class TaintedMageRecipes {
    private TaintedMageRecipes(){}
    public static ArrayList<Recipe> find(ArrayList<Item> items,AlchemistsToolkit kit){
        ArrayList<Recipe> out=new ArrayList<>();Hero h=Dungeon.hero;
        if(h==null)return out;
        if(CommanderRewards.opened(CommanderRewards.BLOOD)&&!(TaintedMageAPI.isMage(h)&&h.hasTalent(Talent.MAGIC_BLOOD)))add(out,new Match(0,new MagicBlood().quantity(20),Plant.Seed.class,Plant.Seed.class,Runestone.class,Runestone.class),items);
        if(TaintedMageAPI.isMage(h)){
            if(items.size()==1&&TaintedMageAPI.forbiddenEquipment(h,items.get(0)))add(out,new Match(0,new LiquidMetal().quantity(4),items.get(0).getClass()),items);
            if(h.hasTalent(Talent.MAGIC_BLOOD))add(out,new Match(0,new MagicBlood().quantity(20),Plant.Seed.class,Plant.Seed.class,Runestone.class,Runestone.class),items);
            if(h.hasTalent(Talent.MAGIC_LUNCH))add(out,new Match(0,new MagicLunch(),AstronomersSnack.class,Potion.class),items);
            if(h.hasTalent(Talent.LIQUID_CHARGES))add(out,new LiquidCharges(),items);
            if(TaintedMageAPI.isJeweler(h)&&kit!=null&&kit.isEquipped(h)){
                add(out,new Match(0,new TrinketCatalyst(),ScrollOfTransmutation.class,PotionOfExperience.class,Runestone.class),items);
                if(TaintedMageAPI.primary(kit))add(out,new TransformTrinket(),items);
            }
        }
        if(MetaGame.isUnlocked(TaintedHuntressAPI.MOONSHINE))add(out,new Match(0,new MushroomMoonshine(),ScrollOfTerror.class,ScrollOfMetamorphosis.class,ScrollOfChallenge.class),items);
        if(MetaGame.isUnlocked(TaintedMageAPI.ATOMIC))add(out,new Match(0,new AtomicSpell(),CurseInfusion.class,Superfrost.class,ScrollOfPsionicBlast.class,ScrollOfTerror.class,ExoticScroll.class),items);
        return out;
    }
    private static void add(ArrayList<Recipe> out,Recipe r,ArrayList<Item> items){if(r.testIngredients(items))out.add(r);}
    private static class Match extends Recipe {
        final int energy;final Item output;final Class<?>[] requirements;
        Match(int energy,Item output,Class<?>... requirements){this.energy=energy;this.output=output;this.requirements=requirements;}
        private int[] match(ArrayList<Item> items){
            int[] used=new int[items.size()];
            for(Class<?> type:requirements){boolean found=false;for(int i=0;i<items.size();i++)if(type.isInstance(items.get(i))&&items.get(i).quantity()>used[i]&&!items.get(i).cursed){used[i]++;found=true;break;}if(!found)return null;}
            for(int n:used)if(n==0)return null;return used;
        }
        @Override public boolean testIngredients(ArrayList<Item> items){return match(items)!=null;}
        @Override public int cost(ArrayList<Item> items){return energy;}
        @Override public Item sampleOutput(ArrayList<Item> items){return output.duplicate();}
        @Override public Item brew(ArrayList<Item> items){int[] used=match(items);if(used==null)return null;for(int i=0;i<used.length;i++)items.get(i).quantity(items.get(i).quantity()-used[i]);return sampleOutput(items);}
    }
    private static final Class<?>[] SPELLS={UnstableSpell.class,PhaseShift.class,TelekineticGrab.class,Recycle.class,WildEnergy.class,BeaconOfReturning.class,ReclaimTrap.class,CurseInfusion.class,Alchemize.class};
    private static class LiquidCharges extends Match {
        LiquidCharges(){super(0,new UnstableSpell().quantity(5),ArcaneResin.class,TrinketCatalyst.class,LiquidMetal.class,LiquidMetal.class,LiquidMetal.class,LiquidMetal.class);}
        @Override public Item brew(ArrayList<Item> items){if(super.brew(items)==null)return null;
            for(int i=0;i<4;i++)TaintedMageAPI.give(Dungeon.hero,(Item)Reflection.newInstance(Random.element(SPELLS)));
            return (Item)Reflection.newInstance(Random.element(SPELLS));
        }
    }
    private static class TransformTrinket extends Match {
        TransformTrinket(){super(5,new Trinket.PlaceHolder(),Trinket.class);}
        @Override public Item brew(ArrayList<Item> items){if(!testIngredients(items))return null;Item old=items.get(0);ArrayList<Class<?>> choices=new ArrayList<>();for(Class<?> type:Generator.Category.TRINKET.classes)if(type!=old.getClass())choices.add(type);Item result=(Item)Reflection.newInstance(Random.element(choices));if(result==null)return null;result.level(old.level());old.quantity(old.quantity()-1);return result;}
    }
}
