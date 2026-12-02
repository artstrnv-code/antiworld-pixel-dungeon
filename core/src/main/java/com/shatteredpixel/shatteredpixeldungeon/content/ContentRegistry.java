package com.shatteredpixel.shatteredpixeldungeon.content;

import java.util.*;
import java.util.function.Predicate;

/** GPL-3.0-or-later. Typed, ordered extension pools; zero entries means exact native fallback. */
public final class ContentRegistry<T, C> {
    public static final int NATIVE_WEIGHT = 100;
    public static String id(String value) {
        if (value == null || !value.matches("[a-zA-Z0-9_.-]+"))
            throw new IllegalArgumentException("Invalid content ID: " + value);
        return value;
    }
    public static final class Entry<T,C> {
        public final String id, pool, unlock;
        public final int weight;
        public final T value;
        private final Predicate<C> condition;
        public Entry(String id, String pool, String unlock, int weight, T value, Predicate<C> condition) {
            this.id = id(id); this.pool = id(pool); this.unlock = unlock == null ? null : id(unlock);
            if (weight <= 0 || weight > 1_000_000) throw new IllegalArgumentException("Invalid weight");
            this.weight = weight; this.value = Objects.requireNonNull(value);
            this.condition = Objects.requireNonNull(condition);
        }
        public boolean allowed(C context, Predicate<String> unlocked) {
            return (unlock == null || unlocked.test(unlock)) && condition.test(context);
        }
    }
    private final Map<String,Entry<T,C>> entries = new LinkedHashMap<>();
    public void register(Entry<T,C> entry) {
        if (entries.putIfAbsent(entry.id, entry) != null) throw new IllegalArgumentException("Duplicate content: " + entry.id);
    }
    public Collection<Entry<T,C>> entries() { return Collections.unmodifiableCollection(entries.values()); }
    public Entry<T,C> entry(String id) { return entries.get(id); }
    public List<Entry<T,C>> eligible(String pool, C context, Predicate<String> unlocked, Predicate<Entry<T,C>> filter) {
        List<Entry<T,C>> result = new ArrayList<>();
        for (Entry<T,C> e : entries.values()) if (e.pool.equals(pool) && filter.test(e) && e.allowed(context, unlocked)) result.add(e);
        // Registration order must not affect seeded selection.
        result.sort(Comparator.comparing(e -> e.id));
        return Collections.unmodifiableList(result);
    }
    /** Null means native content. The caller must not consume a random draw for empty pools. */
    public static <T,C> Entry<T,C> choose(List<Entry<T,C>> entries, int nativeWeight, double roll) {
        return choose(entries, nativeWeight, roll, 0);
    }
    /** Relative bonus to total custom probability (not to weights). Native weight remains unchanged. */
    public static <T,C> Entry<T,C> choose(List<Entry<T,C>> entries, int nativeWeight, double roll, int bonusPercent) {
        if (nativeWeight < 0 || bonusPercent < 0 || !(roll >= 0 && roll < 1)) throw new IllegalArgumentException("Invalid draw");
        if (entries.isEmpty()) return null;
        long total = nativeWeight;
        for (Entry<T,C> e : entries) total += e.weight;
        double ticket;
        if (bonusPercent > 0) {
            long customWeight = total - nativeWeight;
            double boosted = Math.min(1.0, customWeight / (double) total * (1.0 + bonusPercent / 100.0));
            double threshold = 1.0 - boosted;
            if (roll < threshold) return null;
            // Remap only the custom interval; avoid boundary roundoff into native weight.
            ticket = (roll - threshold) / boosted * customWeight;
        } else {
            ticket = roll * total;
            if (ticket < nativeWeight) return null;
            ticket -= nativeWeight;
        }
        for (Entry<T,C> e : entries) { if (ticket < e.weight) return e; ticket -= e.weight; }
        return entries.get(entries.size()-1); // floating-point boundary only
    }
}
