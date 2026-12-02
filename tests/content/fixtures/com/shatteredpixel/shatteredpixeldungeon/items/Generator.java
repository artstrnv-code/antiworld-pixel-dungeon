package com.shatteredpixel.shatteredpixeldungeon.items;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Artifact;
public class Generator {
 public enum Category { WEAPON(Item.class), MISSILE(Item.class), WEP_T1(Item.class), FOOD(com.shatteredpixel.shatteredpixeldungeon.items.food.Food.class), ARTIFACT(Artifact.class);
 public final Class<? extends Item> superClass; public Class<?>[] classes;
 Category(Class<? extends Item> cls){ superClass=cls; classes=new Class<?>[]{cls}; }
 }
}
