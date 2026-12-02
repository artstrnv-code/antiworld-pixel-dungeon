// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.levels;
/** Local environment rules, independent of the selected route. */
public final class GehennaRules {
 private GehennaRules(){}
 public static boolean applies(Level level){return level instanceof GehennaLevel||level instanceof GehennaBossLevel;}
 public static int bossDamage(int damage,int reductionPercent){return GehennaBalance.bossDamage(damage,reductionPercent);}
}
