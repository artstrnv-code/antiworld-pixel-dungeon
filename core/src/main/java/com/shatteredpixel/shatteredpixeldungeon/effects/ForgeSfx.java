package com.shatteredpixel.shatteredpixeldungeon.effects;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.levels.IndorAttacks;
import com.watabou.noosa.audio.Sample;

/** Audio only: no RNG, no actor timing and no persistent state. */
public final class ForgeSfx {
    private ForgeSfx() {}

    public static void windup() { Sample.INSTANCE.play(Assets.Sounds.FORGE_WINDUP, .48f); }
    public static void heat() { Sample.INSTANCE.play(Assets.Sounds.FORGE_HEAT, .38f); }
    public static void melt() { Sample.INSTANCE.play(Assets.Sounds.FORGE_MELT, .65f); }
    public static void emerge() { Sample.INSTANCE.play(Assets.Sounds.FORGE_EMERGE, .68f); }
    public static void collapse() { Sample.INSTANCE.play(Assets.Sounds.FORGE_COLLAPSE, .68f); }

    /** One sample per resolved attack, not one sample per affected cell. */
    public static void strike(int type) {
        String sample;
        switch (type) {
            case IndorAttacks.HAMMER: sample = Assets.Sounds.FORGE_HAMMER; break;
            case IndorAttacks.SHOCK:
            case IndorAttacks.LASER: sample = Assets.Sounds.FORGE_SHOCK; break;
            case IndorAttacks.FROST: sample = Assets.Sounds.FORGE_FROST; break;
            case IndorAttacks.GAS: sample = Assets.Sounds.FORGE_GAS; break;
            case IndorAttacks.RAIN: sample = Assets.Sounds.FORGE_RAIN; break;
            default: sample = Assets.Sounds.FORGE_FIRE;
        }
        Sample.INSTANCE.play(sample, .64f);
    }
}
