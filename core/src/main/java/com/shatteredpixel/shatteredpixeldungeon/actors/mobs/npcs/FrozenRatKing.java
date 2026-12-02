// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.sprites.FrozenRatKingSprite;
public class FrozenRatKing extends NPC {
    {spriteClass=FrozenRatKingSprite.class;properties.add(Property.IMMOVABLE);properties.add(Property.STATIC);}
    @Override protected boolean act(){spend(TICK);return true;}
    @Override public void damage(int n,Object src){}
    @Override public boolean add(Buff b){return false;}
    @Override public boolean interact(Char c){return true;}
    @Override public boolean reset(){return true;}
}
