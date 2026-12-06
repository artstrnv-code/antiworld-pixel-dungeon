package com.shatteredpixel.shatteredpixeldungeon.content;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;

/** Public preview access; never creates a mark, badge or content unlock. */
public final class InterestingAccess {
    private static final String KEY = "apd_interesting_access";
    private InterestingAccess() {}
    public static boolean enabled() { return SPDSettings.getBoolean(KEY, false); }
    public static void toggle() { SPDSettings.put(KEY, !enabled()); }
    public static boolean allows(String id) {
        return enabled() && !Dungeon.daily && !Dungeon.dailyReplay &&
            (id.equals("feature.hard") || id.equals("feature.mirror_room") ||
             id.equals(TearsContent.UNLOCK) ||
             id.startsWith("hero.") || id.matches("tainted\\.(warrior|mage|rogue|huntress|duelist|cleric)"));
    }
}
