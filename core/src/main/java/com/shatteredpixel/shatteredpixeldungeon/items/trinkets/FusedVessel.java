// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.items.trinkets;

import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

/** A carried trinket; upgrades raise the relative chance of drawing mod items. */
public class FusedVessel extends Trinket {
    { image = ItemSpriteSheet.FUSED_VESSEL; }
    @Override protected int upgradeEnergyCost() { return 6 + 2 * level(); }
    public static int bonusPercent() {
        int level = trinketLevel(FusedVessel.class);
        return level < 0 ? 0 : 10 * (Math.min(level, 3) + 1);
    }
    @Override public String statsDesc() {
        return Messages.get(this, "stats_desc", 10 * (Math.min(Math.max(0, buffedLvl()), 3) + 1));
    }
}
