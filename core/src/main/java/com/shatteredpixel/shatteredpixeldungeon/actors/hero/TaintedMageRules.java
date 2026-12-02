package com.shatteredpixel.shatteredpixeldungeon.actors.hero;

/** Numeric rules for the mage, independently testable without the game engine. */
public final class TaintedMageRules {
    private TaintedMageRules() {}
    public static final float ENERGY_PERIOD = 50f; // provisional: one energy per 50 spent turns
    public static final float MOVE_SPEED = 1.15f;
    public static final float ATTACK_SPEED = 1.20f;
    public static final float ACCURACY = 1.10f;
    public static final float POISON_DURATION = 3f;
    public static final float CHILL_DURATION = 3f;
    public enum BloodEffect { BURN, POISON, CHILL, NONE }

    /** Uniform draw in [0, 10): three equally probable effects, 10% no effect. */
    public static BloodEffect bloodEffect(int roll) {
        if (roll < 0 || roll >= 10) throw new IllegalArgumentException("Blood roll out of range");
        if (roll < 3) return BloodEffect.BURN;
        if (roll < 6) return BloodEffect.POISON;
        if (roll < 9) return BloodEffect.CHILL;
        return BloodEffect.NONE;
    }
    public static int slots(boolean jeweler) { return jeweler ? 3 : 2; }
    public static float crossCharge(int points) { return points == 1 ? .5f : points == 2 ? 1f : points >= 3 ? 1.33f : 0; }
    public static float recharge(int count, int points) { return points >= 2 ? 1f + .1f * count : 1f; }
    public static float damage(int count, int points) { return points >= 1 ? 1f + .1f * count : 1f; }
    public static float resinChance(int energy) { return Math.min(1f, .01f * (1 + Math.max(0, energy))); }
    public static int trinketCap(boolean unlocked) { return unlocked ? 4 : 3; }
    public static float potionBonus(int points) { return .1f * Math.max(0, Math.min(2, points)); }
    public static float hourglassSpeed(boolean primary) { return primary ? 2f : 1.5f; }
    public static boolean safePrick(int hp, int needed) { return hp >= Math.ceil(needed * .5); }
}
