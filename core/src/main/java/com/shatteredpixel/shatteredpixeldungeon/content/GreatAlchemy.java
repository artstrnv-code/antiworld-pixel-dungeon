// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.content;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.items.*;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.*;
import com.shatteredpixel.shatteredpixeldungeon.items.food.*;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.*;
import com.shatteredpixel.shatteredpixeldungeon.items.shards.IndorShard;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.TrinketCatalyst;
import java.util.ArrayList;
import com.watabou.utils.Reflection;
/** Extended alchemy recipes. Only the six-slot context may call these. */
public final class GreatAlchemy {
    private GreatAlchemy(){}
    public static boolean accepts(Item item){return item.getClass()==AlchemistsToolkit.class && !item.cursed && !item.isEquipped(Dungeon.hero) && item.isIdentified();}
    public static ArrayList<Recipe> find(ArrayList<Item> ingredients){
        ArrayList<Recipe> result=new ArrayList<>();if(!Alpha81.opened(Alpha81.CAULDRON))return result;
        Recipe[] list={new Indor(),new Brewer(),new Meal(),new Cape()};
        for(Recipe r:list)if(r.testIngredients(ingredients))result.add(r);return result;
    }
    private abstract static class Exact extends Recipe {
        private final Class<? extends Item> output;private final Class<?>[] types;private final int[] quantities;private final int energy;
        Exact(Class<? extends Item> output,int energy,Class<?>[] types,int... quantities){this.output=output;this.energy=energy;this.types=types;this.quantities=quantities;}
        @Override public boolean testIngredients(ArrayList<Item> list){
            ArrayList<Class<?>> actual=new ArrayList<>();ArrayList<Integer> counts=new ArrayList<>();
            for(Item item:list){if(!item.isIdentified()||item.cursed)return false;actual.add(item.getClass());counts.add(item.quantity());}
            return GreatRecipeMatch.matches(types,quantities,actual,counts);
        }
        @Override public int cost(ArrayList<Item> list){return energy;}
        @Override public Item sampleOutput(ArrayList<Item> list){return Reflection.newInstance(output);}
        @Override public Item brew(ArrayList<Item> list){if(!testIngredients(list))return null;Item result=sampleOutput(list);if(result instanceof SuperBrewer){for(Item i:list)if(i instanceof AlchemistsToolkit){((AlchemistsToolkit)i).transferTo((SuperBrewer)result);result.identify();}}for(Item i:list)i.quantity(0);return result;}
    }
    public static final class Indor extends Exact {public Indor(){super(Amulet.class,50,new Class<?>[]{IndorShard.Freedom.class,IndorShard.Power.class,IndorShard.Mirror.class,IndorShard.Earth.class,IndorShard.WeaponShard.class,IndorShard.Sky.class},1,1,1,1,1,1);}}
    public static final class Brewer extends Exact {public Brewer(){super(SuperBrewer.class,0,new Class<?>[]{AlchemistsToolkit.class,TrinketCatalyst.class},1,1);}}
    public static final class Meal extends Exact {public Meal(){super(SuperFood.class,0,new Class<?>[]{MeatPie.class,AstronomersSnack.class,RatCheese.class,SmallRation.class},1,1,1,1);}}
    public static final class Cape extends Exact {public Cape(){super(CapeOfThorns.class,0,new Class<?>[]{MetalShard.class},2);}@Override public boolean testIngredients(ArrayList<Item> l){return Alpha81.opened(Alpha81.CAPE)&&super.testIngredients(l);}}
}
