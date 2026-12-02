// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.items.keys;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
public class RedKey extends Item {{image=ItemSpriteSheet.RED_KEY;unique=true;stackable=true;} @Override public boolean isIdentified(){return true;} @Override public boolean isUpgradable(){return false;}}
