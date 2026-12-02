// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.actors.mobs;

import com.shatteredpixel.shatteredpixeldungeon.content.FrozenContent;
import com.shatteredpixel.shatteredpixeldungeon.sprites.StiffGnollSprite;

public class StiffGnoll extends Gnoll {
    { baseSpeed=FrozenContent.GNOLL_SPEED; spriteClass=StiffGnollSprite.class; }
    @Override public void die(Object cause) {
        super.die(cause);
        DeathExplosion.burst(this,cause,FrozenContent.EXPLOSION_MIN,FrozenContent.EXPLOSION_MAX);
    }
}
