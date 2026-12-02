package com.shatteredpixel.shatteredpixeldungeon.items;
import java.util.ArrayList;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.watabou.utils.Bundle;
/** Minimal item lifecycle fixture for the actual Kombucha class. */
public class Item {
 public int image; public boolean stackable, bones; public String defaultAction;
 public Item random(){return this;}
 public String status(){return null;}
 public ArrayList<String> actions(Hero h){return new ArrayList<>(java.util.List.of("DROP","THROW"));}
 public void execute(Hero h,String a){}
 public void detach(Hero.Backpack b){b.items.remove(this);}
 public static void updateQuickslot(){}
 public void storeInBundle(Bundle b){} public void restoreFromBundle(Bundle b){}
}
