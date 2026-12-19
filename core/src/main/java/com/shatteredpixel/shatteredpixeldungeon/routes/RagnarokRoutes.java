// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.routes;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.difficulty.DifficultyAPI;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.RagnarokExtraLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.watabou.utils.Bundle;
import java.util.ArrayList;
import java.util.List;

/** Run-specific route overlay. Existing story floors, their gates and save IDs are untouched. */
public final class RagnarokRoutes {
    private static final String EXPANDED = "ragnarok_expanded_routes";
    private static boolean expanded;
    private RagnarokRoutes() {}
    public static void begin() { expanded = DifficultyAPI.ragnarok(); }
    public static void store(Bundle b) { b.put(EXPANDED, expanded); }
    // Do not reinterpret a running, pre-overlay Ragnarok save as a newly generated map.
    public static void restore(Bundle b) { expanded = b.getBoolean(EXPANDED) && DifficultyAPI.ragnarok(); }
    public static boolean active() { return expanded && DifficultyAPI.ragnarok(); }
    public static boolean extra(int depth) { return active() && RagnarokDepthRules.extra(depth); }
    public static int base(int depth) { return RagnarokDepthRules.base(depth); }
    /** Native room weights are indexed by effective dungeon depth, never the save ID. */
    public static int roomDepth(int depth) { return extra(depth) ? Math.max(1, Math.min(26, base(depth))) : depth; }
    public static boolean hasExtra(RouteRegistry.Floor<Level> f) {
        if (!active() || f == null || f.address.depth <= 0 || f.address.branch == 999
                || f.region.equals("amulet_chamber") || f.address.branch == 1) return false;
        // A single-floor story/bonus destination is not a multi-floor region.
        int count = 0;
        for (RouteRegistry.Floor<Level> other : RouteGame.floors()) {
            if (other.region.equals(f.region) && other.address.branch == f.address.branch) count++;
        }
        return count > 1;
    }
    public static RouteRegistry.Floor<Level> extraFloor(int depth, int branch) {
        if (!extra(depth)) return null;
        RouteRegistry.Floor<Level> original = RouteGame.floor(base(depth), branch);
        if (!hasExtra(original)) return null;
        return new RouteRegistry.Floor<>("ragnarok.extra." + original.id, original.region,
                new RouteRegistry.Address(depth, branch), false, false, RagnarokExtraLevel::new);
    }
    public static List<RouteRegistry.Floor<Level>> travelFloors() {
        List<RouteRegistry.Floor<Level>> result = new ArrayList<>();
        for (RouteRegistry.Floor<Level> f : RouteGame.floors()) {
            if (f.address.branch == com.shatteredpixel.shatteredpixeldungeon.content.ArchaeologyQuest.BRANCH || f.address.branch==998) continue;
            if (hasExtra(f)) result.add(extraFloor(RagnarokDepthRules.before(f.address.depth), f.address.branch));
            result.add(f);
        }
        return result;
    }
    private static boolean firstInRegion(RouteRegistry.Floor<Level> f) {
        if (f == null) return false;
        for (RouteRegistry.Floor<Level> other : RouteGame.floors()) {
            if (other.region.equals(f.region) && other.address.branch == f.address.branch && other.address.depth < f.address.depth) return false;
        }
        return true;
    }
    public static boolean firstInRegion(int depth, int branch) { return firstInRegion(RouteGame.floor(base(depth), branch)); }
    public static int startingDepth() { return active() ? RagnarokDepthRules.before(1) : 1; }
    /** Insertion is only on ordinary progression edges, never on arbitrary teleport/return edges. */
    public static int destination(int from, int branch, LevelTransition t, boolean ascending) {
        if (!active() || extra(from) || extra(t.destDepth)) return t.destDepth;
        RouteRegistry.Floor<Level> origin = RouteGame.floor(from, branch);
        RouteRegistry.Floor<Level> target = RouteGame.floor(t.destDepth, t.destBranch);
        if (ascending) {
            if (hasExtra(origin) && (RagnarokDepthRules.linear(from,branch,t.destDepth,t.destBranch,true)
                    || (branch != t.destBranch && firstInRegion(origin)))) return RagnarokDepthRules.before(from);
        } else if (hasExtra(target) && (RagnarokDepthRules.linear(from,branch,t.destDepth,t.destBranch,false)
                || (branch != t.destBranch && (firstInRegion(target) || t.destDepth == from + 1)))) {
            return RagnarokDepthRules.before(t.destDepth);
        }
        return t.destDepth;
    }
    public static int destinationBranch(int from, int branch, LevelTransition t, boolean ascending) {
        int d = destination(from, branch, t, ascending);
        return ascending && extra(d) && !extra(t.destDepth) ? branch : t.destBranch;
    }
    public static int below(int depth, int branch) {
        if (!active()) return depth + 1;
        if (extra(depth)) return base(depth);
        RouteRegistry.Floor<Level> next = RouteGame.floor(depth + 1, branch);
        return hasExtra(next) ? RagnarokDepthRules.before(depth + 1) : depth + 1;
    }
    public static int display(int depth, int branch) {
        if (!active()) return depth;
        RouteRegistry.Floor<Level> f = RouteGame.floor(base(depth), branch);
        if (f != null && f.region.equals("amulet_chamber")) return depth * 2 - 1;
        if (!hasExtra(f)) return depth;
        return RagnarokDepthRules.visible(depth, 1);
    }
    /** An original route's arrival hook must still receive the original route ID. */
    public static LevelTransition arrivalSource(LevelTransition t) {
        if (t.ragnarokRoute == null) return t;
        LevelTransition copy = new LevelTransition();
        copy.type = t.ragnarokType == null ? t.type : t.ragnarokType;
        copy.destType = t.destType; copy.destDepth = t.destDepth; copy.destBranch = t.destBranch;
        copy.forkRoute = t.ragnarokRoute;
        return copy;
    }
    public static RouteRegistry.Route routeBetween(int depth, int branch, int toDepth, int toBranch, boolean ascend) {
        RouteRegistry.Floor<Level> from = RouteGame.floor(depth, branch), to = RouteGame.floor(toDepth, toBranch);
        if (from == null || to == null) return null;
        for (RouteRegistry.Route route : RouteGame.routesFrom(from.id)) {
            if (route.to.equals(to.id) && (route.direction == RouteRegistry.Direction.ASCEND) == ascend) return route;
        }
        return null;
    }
    /** The same intermediate map can be entered from different routes (e.g. Rat City or Prison). */
    public static void configure(Level l, int fromDepth, int fromBranch, LevelTransition t, boolean ascending) {
        if (l instanceof RagnarokExtraLevel) ((RagnarokExtraLevel)l).configure(fromDepth, fromBranch, t, ascending);
    }
}
