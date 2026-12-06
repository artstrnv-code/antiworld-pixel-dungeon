// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.actors.hero;
/** Pure balance calculations for the ALPHA 9.1 alternative Warrior. */
public final class TaintedRules {
    private TaintedRules(){}

    // Kettlebell starts deliberately overweight; native encumbrance remains active.
    public static final int KETTLEBELL_STRENGTH = 20;
    public static final int KETTLEBELL_DAMAGE_MULTIPLIER = 2;
    public static final float KETTLEBELL_ACCURACY = 4f;
    public static final float KETTLEBELL_DELAY = 1f / 3f;

    public static int startingStrength(int nativeStrength, boolean powerEternal) {
        return nativeStrength + (powerEternal ? 1 : 0);
    }

    public static int kettlebellDamage(int nativeDamage) {
        return nativeDamage * KETTLEBELL_DAMAGE_MULTIPLIER;
    }

    public static final float WARRIOR_ACCURACY_MULTIPLIER = 1.25f;
    public static final double TRAINING_START_CHANCE = 0.40;
    public static final double TRAINING_DECAY = 0.80;
    public static final double TRAINING_MIN_CHANCE = 0.05;
    private static final int TRAINING_BASE_STRENGTH = 10;

    // Use permanent STR, not hero level or temporary strength bonuses.
    public static double trainingChance(int strength) {
        double extraStrength = Math.max(0.0, (double) strength - TRAINING_BASE_STRENGTH);
        return Math.max(TRAINING_MIN_CHANCE,
                TRAINING_START_CHANCE * Math.pow(TRAINING_DECAY, extraStrength));
    }
    public static int experience(int nativeExperience){return (int)Math.ceil(nativeExperience*1.15);}
    public static int health(int points){return points<=0?0:points==1?5:15;}
    public static int meal(int points){return points<=0?0:points==1?3:5;}
    public static int weightStrength(int points){return 1+points;}
    public static int weightDuration(int points){return points>=2?400:300;}
    public static float negativeDuration(int points){return 1-.2f*points;}
    public static float crushDamage(int points){return points==1?1.1f:points==2?1.05f:1f;}
    public static int sumoDamage(int strength,int points){return strength*points;}
}
