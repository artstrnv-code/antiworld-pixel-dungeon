// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.items.trinkets;
import com.shatteredpixel.shatteredpixeldungeon.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.items.*;
import com.shatteredpixel.shatteredpixeldungeon.sprites.*;
public class HatefulHell extends Trinket {
    { image=ItemSpriteSheet.HATEFUL_HELL; }
    public static int rooms(){ return Math.max(0,Math.min(4,1+trinketLevel(HatefulHell.class))); }
    @Override public String statsDesc(){return com.shatteredpixel.shatteredpixeldungeon.messages.Messages.get(this,"stats_desc");}
    @Override protected int upgradeEnergyCost(){ return 6+2*level(); }
}
