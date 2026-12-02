package com.shatteredpixel.shatteredpixeldungeon.items.trinkets;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.items.*;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Food;
import com.watabou.utils.Random;
public class MeatCube extends Trinket {
 {image=ItemSpriteSheet.MEAT_CUBE;}
 private static final int[] CHANCES={5,15,30,50,75};
 public static int chance(int l){return l<0?0:CHANCES[Math.min(l,4)];}
 @Override protected int upgradeEnergyCost(){return 6+2*level();}
 @Override public String statsDesc(){return Messages.get(this,"stats_desc",chance(buffedLvl()));}
 public static Item replace(Item i){if(i==null||i.unique||i instanceof Food||i instanceof com.shatteredpixel.shatteredpixeldungeon.items.keys.Key)return i;return Random.Int(100)<chance(trinketLevel(MeatCube.class))?Generator.random(Generator.Category.FOOD):i;}
}
