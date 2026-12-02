// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.items.trinkets;

import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

public class CriminalShadowTrinket extends Trinket {
    { image=ItemSpriteSheet.CRIMINAL_SHADOW; }
    public static int carriedLevel() { return trinketLevel(CriminalShadowTrinket.class); }
    public static int minDamage(int level) { return 2*(1+Math.max(0,Math.min(3,level))); }
    @Override protected int upgradeEnergyCost() { return 6+2*level(); }
    @Override public String statsDesc() { int min=minDamage(buffedLvl()); return Messages.get(this,"stats_desc",min,min*2); }
}
