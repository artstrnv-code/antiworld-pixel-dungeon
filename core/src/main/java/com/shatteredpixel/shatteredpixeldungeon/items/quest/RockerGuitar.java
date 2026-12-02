package com.shatteredpixel.shatteredpixeldungeon.items.quest;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
/** Quest object, not an equippable weapon. */
public class RockerGuitar extends Item {
 {image=ItemSpriteSheet.ROCKER_GUITAR;unique=true;}
 @Override public boolean isIdentified(){return true;}
 @Override public boolean isUpgradable(){return false;}
 @Override public int value(){return 0;}
}
