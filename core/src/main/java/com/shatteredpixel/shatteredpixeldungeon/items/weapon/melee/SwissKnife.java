package com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee;

import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

public class SwissKnife extends MeleeWeapon {
 {tier=4;RCH=4;image=ItemSpriteSheet.WHIP;}
 @Override public int max(int lvl){return 32+6*lvl;}
}
