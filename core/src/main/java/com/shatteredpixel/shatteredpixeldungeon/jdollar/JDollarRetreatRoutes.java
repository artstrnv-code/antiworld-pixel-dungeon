// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.jdollar;

import java.util.*;

/** Generic player-visible route snapshot, not an AI decision. A retreat step must
 * leave the current melee reach of ALL visible enemies. The hero may start inside
 * that reach. Unknown terrain, traps and environmental hazards remain blocked.
 * The caller must refresh the snapshot after every game turn. */
public final class JDollarRetreatRoutes {
    private JDollarRetreatRoutes() {}

    public static List<Map<String,Object>> snapshot(int width, int height,
            boolean[] walkable, boolean[] hazards, int start, int[] visibleEnemies) {
        int n = walkable.length;
        if (width <= 0 || height <= 0 || (long)width * height != n
                || hazards.length != n || start < 0 || start >= n) {
            throw new IllegalArgumentException("invalid retreat map");
        }
        boolean[] safe = walkable.clone();
        for (int c = 0; c < n; c++) if (hazards[c]) safe[c] = false;
        for (int enemy : visibleEnemies) {
            if (enemy < 0 || enemy >= n) throw new IllegalArgumentException("invalid enemy cell");
            int ex = enemy % width, ey = enemy / width;
            for (int dy = -1; dy <= 1; dy++) for (int dx = -1; dx <= 1; dx++) {
                int x = ex + dx, y = ey + dy;
                if (x >= 0 && y >= 0 && x < width && y < height) safe[x + y * width] = false;
            }
        }
        // BFS can leave an unsafe start but cannot re-enter threatened cells.
        safe[start] = true;
        JDollarLootRoutes routes = new JDollarLootRoutes(width,height,safe,new boolean[n],start);
        List<Map<String,Object>> result = new ArrayList<>(n);
        for (int c = 0; c < n; c++) {
            if (routes.distance(c) < 0) { result.add(null); continue; }
            int step = routes.first(c), previous = routes.previous(c);
            Map<String,Object> f = new LinkedHashMap<>();
            f.put("Distance", (long)routes.distance(c));
            f.put("StepX", (long)(step % width)); f.put("StepY", (long)(step / width));
            f.put("PrevX", (long)(previous % width)); f.put("PrevY", (long)(previous / width));
            result.add(Collections.unmodifiableMap(f));
        }
        return Collections.unmodifiableList(result);
    }
}
