// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.actors.buffs;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.utils.Bundle;
public final class Alpha25Buffs {
    private Alpha25Buffs(){}
    public static class Shiny extends FlavourBuff {{type=buffType.POSITIVE;} @Override public int icon(){return BuffIndicator.HASTE;}}
    public static class KettlebellStrength extends FlavourBuff {{type=buffType.POSITIVE;} @Override public int icon(){return BuffIndicator.UPGRADE;}}
    public static class FleshDefense extends Buff {public int bonus;{type=buffType.POSITIVE;revivePersists=true;}@Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("bonus",bonus);}@Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);bonus=b.getInt("bonus");}}
}
