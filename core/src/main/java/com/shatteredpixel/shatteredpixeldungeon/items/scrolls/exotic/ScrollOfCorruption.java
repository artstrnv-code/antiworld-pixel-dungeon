// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic;
public class ScrollOfCorruption extends ExoticScroll {
    @Override public void doRead(){com.shatteredpixel.shatteredpixeldungeon.content.GuardianItemScroll.select(this,curUser,true);}
}
