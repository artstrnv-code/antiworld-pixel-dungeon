// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ChainedSkeletonSprite;
public class ChainedSkeleton extends Ghost {
    {spriteClass=ChainedSkeletonSprite.class;flying=false;state=PASSIVE;properties.add(Property.IMMOVABLE);properties.add(Property.STATIC);}
    @Override protected boolean act(){spend(TICK);return true;}
    @Override public boolean interact(Char c){return super.interact(c);}
}
