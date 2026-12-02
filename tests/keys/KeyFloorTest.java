import com.shatteredpixel.shatteredpixeldungeon.items.keys.KeyFloor;
import com.shatteredpixel.shatteredpixeldungeon.items.keys.KeyLockTracker;
import java.util.Arrays;
import java.util.HashSet;

/** Standalone regression tests for floor addresses and Skeleton Key tracking. */
public class KeyFloorTest {
    private static int checks;
    private static void check(boolean condition, String name) {
        if (!condition) throw new AssertionError(name);
        checks++;
    }
    public static void main(String[] args) {
        int[] branches = {0, 1, 2, 3, 12, 1000000};
        HashSet<Integer> addresses = new HashSet<>();
        for (int branch : branches) for (int depth = 1; depth <= 26; depth++) {
            check(addresses.add(KeyFloor.id(depth, branch)), "distinct address");
            check(KeyFloor.matches(depth, branch, depth, branch), "same floor");
            check(!KeyFloor.matches(depth, branch, depth + 1, branch), "different depth");
            check(!KeyFloor.matches(depth, branch, depth, branch + 1), "different branch");
        }
        check(KeyFloor.legacyBranch(6, 6, 2, new int[]{1, 5, 2006}) == 2, "recover current Rat City key");
        check(KeyFloor.legacyBranch(6, 11, 0, new int[]{5, 2006, 2007, 11}) == 2, "recover previous alternate key");
        check(KeyFloor.legacyBranch(6, 7, 0, new int[]{5, 6, 7}) == 0, "native key remains native");
        check(KeyFloor.legacyBranch(6, 6, 2, new int[]{6, 2006}) == 2, "ambiguous key current route");
        check(KeyFloor.legacyBranch(6, 6, 0, new int[]{6, 2006}) == 0, "ambiguous native current route");
        check(KeyFloor.legacyBranch(6, 11, 0, new int[]{6, 2006}) == 0, "ambiguous old native fallback");
        check(KeyFloor.legacyBranch(6, 11, 0, new int[]{3006, 2006}) == 2, "deterministic visited alternate fallback");
        check(KeyFloor.legacyBranch(11, 11, 1, new int[]{11, 1011}) == 0, "old mining keys native");
        check(KeyFloor.legacyBranch(6, 6, 2, null) == 2, "current branch fallback for missing generated history");
        check(KeyFloor.legacyBranch(5, 6, 2, null) == 0, "old unspecified key native");
        KeyLockTracker tracker = new KeyLockTracker();
        check(!tracker.tracks(6, 2), "initially untracked");
        tracker.track(6, 0);
        check(!tracker.tracks(6, 2), "same depth different branch not tracked");
        tracker.track(6, 2);
        tracker.track(7, 2);
        check(tracker.tracks(6, 0) && tracker.tracks(6, 2), "both routes tracked separately");
        check(!tracker.tracks(7, 0), "different route remains untracked");
        KeyLockTracker restored = new KeyLockTracker();
        restored.restore(tracker.snapshot());
        check(Arrays.equals(restored.snapshot(), tracker.snapshot()), "save/load roundtrip");
        restored.clear(6, 2);
        check(restored.tracks(6, 0) && !restored.tracks(6, 2) && restored.tracks(7, 2), "regeneration affects one address");
        restored.restore(null);
        check(restored.snapshot().length == 0, "legacy tracker safely resets cache");
        for (int count = 0; count <= 10; count++) {
            check(KeyLockTracker.remaining(count, true) == Math.max(0, count - 1), "opening consumes one lock");
            check(KeyLockTracker.remaining(count, false) == count, "other lock counts unchanged");
        }
        System.out.println("PASS " + checks + " checks");
    }
}
