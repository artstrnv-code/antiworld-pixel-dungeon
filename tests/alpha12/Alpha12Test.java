import com.shatteredpixel.shatteredpixeldungeon.levels.ShadowRules;

/** Exhaustive small-domain checks of the same rules used by the game. */
public final class Alpha12Test {
    private static int checks;
    private static void check(boolean condition) {
        checks++;
        if (!condition) throw new AssertionError("Check " + checks);
    }
    public static void main(String[] args) {
        for (int max = 1; max <= 150; max++) {
            for (int hp = 0; hp <= max+1; hp++) {
                int heal = ShadowRules.healAmount(hp, max);
                check(heal >= 0 && heal <= ShadowRules.HEAL_AMOUNT);
                check(heal == (hp > 0 && hp < max ? Math.min(10, max-hp) : 0));
                if (hp > 0 && hp <= max) check(hp + heal <= max);
            }
        }
        for (int bits = 0; bits < 16; bits++) {
            boolean self = (bits & 1) != 0, living = (bits & 2) != 0;
            boolean aligned = (bits & 4) != 0, visible = (bits & 8) != 0;
            for (int d = -1; d <= 10; d++) {
                for (int hp = 0; hp <= 12; hp++) {
                    check(ShadowRules.canHeal(self, living, aligned, visible, d, hp, 10)
                            == (!self && living && aligned && visible && d >= 0 && d <= 6 && hp > 0 && hp < 10));
                }
            }
        }
        int hp = 1;
        for (int t = 0; t < 10; t++) hp += ShadowRules.healAmount(hp, 45);
        check(hp == 45); // Repeatable healing, not max-health growth.
        for (int d = 0; d <= 20; d++) check(ShadowRules.darkView(d) == Math.max(1, Math.min(2, d)));
        check(ShadowRules.INCUBUS_HP < 80);
        check(ShadowRules.BOLT_MIN > 0 && ShadowRules.BOLT_MAX < 30);
        check(ShadowRules.LEAP_STEALTH == 1f);
        System.out.println("ALPHA12 pure rules: " + checks + " assertions passed");
    }
}
