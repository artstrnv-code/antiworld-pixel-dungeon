package com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
/** Two low-damage hits in one normal-length action (Hero.attack hook). */
public class BarberScissors extends Sai {
 {image=ItemSpriteSheet.BARBER_SCISSORS;DLY=1f;}
 @Override public int min(int lvl){return Math.max(1,2+lvl);}
 @Override public int max(int lvl){return Math.max(1,9+2*lvl);}
}
