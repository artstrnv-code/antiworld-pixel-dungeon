package com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
public class PotionOfLight extends ExoticPotion {
 {icon=ItemSpriteSheet.Icons.GNOME_LIGHT;}
 @Override public void apply(Hero hero){identify();Buff.prolong(hero,Light.class,800f);}
}
