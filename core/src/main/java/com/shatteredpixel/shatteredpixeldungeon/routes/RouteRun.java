package com.shatteredpixel.shatteredpixeldungeon.routes;

import java.util.*;
import java.util.function.Predicate;

/** GPL-3.0-or-later. Slot-local facts, independent of persistent completion marks. */
public final class RouteRun implements RouteRegistry.Context {
    private final Set<String> events = new TreeSet<>(), visits = new TreeSet<>();
    private final Predicate<String> unlocks;
    private String ending;
    public RouteRun(Predicate<String> unlocks) { this.unlocks = Objects.requireNonNull(unlocks); }
    public void reset() { events.clear(); visits.clear(); ending = null; }
    public void record(String id) { events.add(RouteRegistry.id(id)); }
    public void visit(String id) { visits.add(RouteRegistry.id(id)); }
    @Override public boolean event(String id) { return events.contains(id); }
    @Override public boolean visited(String id) { return visits.contains(id); }
    @Override public boolean unlocked(String id) { return unlocks.test(id); }
    public String ending() { return ending; }
    public boolean finish(RouteRegistry.Ending definition) {
        if (ending != null || definition == null || !definition.allowed(this)) return false;
        ending = definition.id; record("ending." + ending); return true;
    }
    public String[] events() { return events.toArray(new String[0]); }
    public String[] visits() { return visits.toArray(new String[0]); }
    public void restore(String[] eventRows, String[] visitRows, String endingId) {
        Set<String> e = checked(eventRows), v = checked(visitRows);
        String nextEnding = endingId == null || endingId.isEmpty() ? null : RouteRegistry.id(endingId);
        if (nextEnding != null && !e.contains("ending." + nextEnding)) throw new IllegalArgumentException("Missing ending event");
        reset(); events.addAll(e); visits.addAll(v); ending = nextEnding;
    }
    private static Set<String> checked(String[] rows) {
        Set<String> result = new TreeSet<>();
        for (String row : Objects.requireNonNull(rows)) if (!result.add(RouteRegistry.id(row)))
            throw new IllegalArgumentException("Duplicate run fact: " + row);
        return result;
    }
}
