// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.levels;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.items.journal.JpmNotePage;
import com.shatteredpixel.shatteredpixeldungeon.journal.Document;
import com.watabou.utils.Random;
import java.util.ArrayList;

/** One missing engineer note on the first floor of each main-dungeon region. */
public final class JpmNotePlacement {
    private JpmNotePlacement() {}
    private static final String[] PAGES = {"io", "basics", "jumps", "pipelines", "events"};

    public static void place(Level level) {
        int depth = Dungeon.depth;
        if (Dungeon.branch != 0 || Dungeon.daily || Dungeon.dailyReplay || Dungeon.debugRun
                || depth < 1 || depth > 21 || (depth - 1) % 5 != 0) return;
        String key = PAGES[(depth - 1) / 5];
        if (Document.JPM_ENGINEER.isPageFound(key)) return;
        // A standard drop cell when possible. On custom maps use the safe entrance vicinity.
        int cell = level instanceof RegularLevel ? ((RegularLevel) level).randomDropCell() : -1;
        if (!safe(level, cell)) {
            ArrayList<Integer> candidates = new ArrayList<>();
            int entrance = level.entrance();
            if (entrance < 0 || entrance >= level.length()) return;
            // Only cells adjoining the entrance: no inaccessible rooms on custom layouts.
            for (int y = -1; y <= 1; y++) for (int x = -1; x <= 1; x++) {
                int px = entrance % level.width() + x, py = entrance / level.width() + y;
                if (px < 0 || py < 0 || px >= level.width() || py >= level.height()) continue;
                int c = px + py * level.width();
                if (safe(level, c)) candidates.add(c);
            }
            if (candidates.isEmpty()) return;
            cell = Random.element(candidates);
        }
        JpmNotePage page = new JpmNotePage();
        page.page(key);
        level.drop(page, cell);
    }

    private static boolean safe(Level l, int c) {
        return c >= 0 && c < l.length() && l.insideMap(c) && l.passable[c]
                && !l.solid[c] && !l.pit[c] && !l.avoid[c] && l.getTransition(c) == null
                && l.heaps.get(c) == null && l.traps.get(c) == null && l.plants.get(c) == null
                && l.findMob(c) == null;
    }
}
