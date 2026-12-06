// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.items.scrolls;
public class ScrollOfSanctification extends Scroll {
    @Override public void doRead(){com.shatteredpixel.shatteredpixeldungeon.content.GuardianItemScroll.select(this,curUser,false);}
}
