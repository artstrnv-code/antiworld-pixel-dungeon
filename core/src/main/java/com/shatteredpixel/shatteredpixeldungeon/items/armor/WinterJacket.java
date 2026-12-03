// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.items.armor;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.items.AlchemistEffects;
public class WinterJacket extends Armor {
    {image=ItemSpriteSheet.WINTER_JACKET;}
    public WinterJacket(){super(4);}
    public static boolean protects(Class effect){return Chill.class.isAssignableFrom(effect)||Frost.class.isAssignableFrom(effect)||AlchemistEffects.BurningCold.class.isAssignableFrom(effect)||AlchemistEffects.ColdTicker.class.isAssignableFrom(effect);}
}
