// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.actors.hero;

/** Pure rules, independent of the engine and the visual interface. */
public final class ArchaeologistRules {
    private ArchaeologistRules() {}
    public static int capacity(boolean petrified, int bewitchment, int basin) {
        return (petrified ? 32 : 8) + Math.max(0, Math.min(4,bewitchment)) + 2*Math.max(0,Math.min(2,basin));
    }
    public static boolean damageTriggers(boolean petrified, boolean perfected, int damage, int maxHP) {
        return !petrified && damage > 0 && (perfected || 4L*damage >= maxHP);
    }
    public static int retention(int count,int points) {return count*(points<=0?0:5+5*Math.min(3,points))/100;}
    public static boolean atLimit(int size,int capacity){return size>=capacity;}
    public static int demonismChance(int points){return 10*Math.max(0,Math.min(2,points));}
    public static int trialChance(int points){return 10*Math.max(0,Math.min(3,points));}
}
