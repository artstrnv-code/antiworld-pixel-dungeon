import com.shatteredpixel.shatteredpixeldungeon.content.RewardClassId;
import com.shatteredpixel.shatteredpixeldungeon.meta.MetaProgress;
import java.util.Locale;

public final class RewardClassIdTest {
    static final class VampireArmors { static final class StalngornPlate {} }
    static final class MinerTrinkets { static final class VLCFA {} }
    static final class BetrayerMissiles { static final class Aurelia {} }
    static final class TarotCard { static final class ReversedWheelOfFortune {} }

    private static void check(String expected, String prefix, Class<?> type) {
        String actual = prefix + RewardClassId.leaf(type);
        if (!expected.equals(actual)) throw new AssertionError(expected + " != " + actual);
        // Run the actual validator and verify the profile can grant this ID.
        MetaProgress profile = new MetaProgress();
        profile.registerUnlock(MetaProgress.Unlock.forHeroEvent(actual, "boss.test", "warrior"));
        if (!profile.grant(actual) || !profile.isUnlocked(actual)) throw new AssertionError(actual);
    }

    public static void main(String[] args) {
        Locale previous = Locale.getDefault();
        try {
            Locale.setDefault(new Locale("tr", "TR"));
            check("item.stalngornplate", "item.", VampireArmors.StalngornPlate.class);
            // A legal top-level class with '$' reproduces getSimpleName() without
            // member-class metadata, the exact shape seen in the Android log.
            if (!VampireArmors$StalngornPlate.class.getSimpleName().equals("VampireArmors$StalngornPlate")) throw new AssertionError("fixture");
            check("item.stalngornplate", "item.", VampireArmors$StalngornPlate.class);
            check("item.vlcfa", "item.", MinerTrinkets.VLCFA.class);
            check("item.betrayer_aurelia", "item.betrayer_", BetrayerMissiles.Aurelia.class);
            check("item.tarot_reversedwheeloffortune", "item.tarot_", TarotCard.ReversedWheelOfFortune.class);
            check("item.rewardclassidtest", "item.", RewardClassIdTest.class);
            System.out.println("RewardClassIdTest: 6 stable IDs and metadata-loss fixture passed");
        } finally { Locale.setDefault(previous); }
    }
}

final class VampireArmors$StalngornPlate {}
