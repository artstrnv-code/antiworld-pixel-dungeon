// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.actors.mobs;

import com.shatteredpixel.shatteredpixeldungeon.content.FrozenContent;
import com.shatteredpixel.shatteredpixeldungeon.sprites.FrozenSlimeSprite;

public class FrozenSlime extends Slime {
    { HP=HT=FrozenContent.SLIME_HP; spriteClass=FrozenSlimeSprite.class; properties.add(Property.IMMOVABLE); }
    @Override protected boolean getCloser(int target) { return false; }
    @Override protected boolean getFurther(int target) { return false; }
}
