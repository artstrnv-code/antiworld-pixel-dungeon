package com.shatteredpixel.shatteredpixeldungeon.content;
import com.shatteredpixel.shatteredpixeldungeon.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.*;
import com.shatteredpixel.shatteredpixeldungeon.items.*;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.utils.*;
import java.util.ArrayList;
import com.shatteredpixel.shatteredpixeldungeon.items.dinosaur.*;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.Bomb;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ExoticScroll;
public final class DinosaurRecipes {
 public static void add(ArrayList<Recipe> recipes,ArrayList<Item> input){Recipe b=new Mix(false),f=new Mix(true);if(b.testIngredients(input))recipes.add(b);if(f.testIngredients(input))recipes.add(f);}
 private static class Mix extends Recipe {final boolean fryer;Mix(boolean f){fryer=f;}
 private int[] match(ArrayList<Item> items){int[] used=new int[items.size()];Class<?>[] req=fryer?new Class<?>[]{FlashingBomb.class,ExoticScroll.class}:new Class<?>[]{Bomb.class,RedLightBulb.class,RedLightBulb.class};for(Class<?> c:req){boolean found=false;for(int i=0;i<items.size();i++){Item it=items.get(i);if((c==Bomb.class?it.getClass()==Bomb.class:c.isInstance(it))&&!it.cursed&&it.quantity()>used[i]){used[i]++;found=true;break;}}if(!found)return null;}for(int n:used)if(n==0)return null;return used;}
 @Override public boolean testIngredients(ArrayList<Item> items){return match(items)!=null;}@Override public int cost(ArrayList<Item> items){return 0;}@Override public Item sampleOutput(ArrayList<Item> items){return fryer?new CookerFryer():new FlashingBomb();}@Override public Item brew(ArrayList<Item> items){int[] u=match(items);if(u==null)return null;for(int i=0;i<u.length;i++)items.get(i).quantity(items.get(i).quantity()-u[i]);return sampleOutput(items);}}
}
