package com.shatteredpixel.shatteredpixeldungeon.items.potions;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
public class PotionOfMana extends Potion {
 {icon=ItemSpriteSheet.Icons.GNOME_MANA;}
 @Override public void apply(Hero hero){identify();for(Wand wand:hero.belongings.getAllItems(Wand.class))wand.gainCharge(1f);}
}
