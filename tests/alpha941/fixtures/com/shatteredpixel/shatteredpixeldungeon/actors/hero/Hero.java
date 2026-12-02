package com.shatteredpixel.shatteredpixeldungeon.actors.hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
public class Hero {
 public int HP=10,HT=100,pos,HTBoost; public float time; public boolean ghostForm;
 public final Hunger hunger=new Hunger(); public final Belongings belongings=new Belongings(); public final Sprite sprite=new Sprite();
 public void spendAndNext(float t){time+=t;} public void updateHT(boolean heal){HT+=5;}
 public static class Sprite {public void operate(int pos){}}
 public static class Backpack {public final java.util.List<Item> items=new java.util.ArrayList<>();}
 public static class Belongings {public final Backpack backpack=new Backpack();public boolean contains(Item i){return backpack.items.contains(i);}}
}
