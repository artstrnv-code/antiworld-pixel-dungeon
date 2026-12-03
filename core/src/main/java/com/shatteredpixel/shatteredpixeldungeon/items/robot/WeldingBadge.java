package com.shatteredpixel.shatteredpixeldungeon.items.robot;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
/** One free weapon weld through the existing soldering ledger. */
public class WeldingBadge extends Item {
    {image=ItemSpriteSheet.WELDING_BADGE;stackable=true;bones=false;}
    @Override public boolean isIdentified(){return true;}
    @Override public boolean isUpgradable(){return false;}
}
