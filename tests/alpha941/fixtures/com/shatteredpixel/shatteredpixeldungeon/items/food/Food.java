package com.shatteredpixel.shatteredpixeldungeon.items.food;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import java.util.ArrayList;
public class Food extends Item {
 public static final String AC_EAT="EAT"; public float energy=300;
 { stackable=true; bones=true; defaultAction=AC_EAT; }
 public ArrayList<String> actions(Hero h){ArrayList<String> a=super.actions(h);a.add(AC_EAT);return a;}
 public void execute(Hero h,String a){if(AC_EAT.equals(a))detach(h.belongings.backpack);}
 protected void satisfy(Hero h){}
}
