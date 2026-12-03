package com.shatteredpixel.shatteredpixeldungeon.content;

import java.util.*;

/** GPL-3.0-or-later. Run-local unlock snapshot and independent deterministic draw streams. */
public final class ContentRun {
    private boolean enabled;
    private long seed;
    private com.shatteredpixel.shatteredpixeldungeon.utils.ExtendedSeed extended;
    public void extended(com.shatteredpixel.shatteredpixeldungeon.utils.ExtendedSeed value){extended=value;}
    private final Set<String> unlocks = new TreeSet<>(), used = new TreeSet<>();
    private final Map<String,Long> counts = new TreeMap<>();
    public void begin(long seed, boolean enabled, Collection<String> unlocked) {
        Set<String> next = checked(unlocked);
        this.seed = seed; this.enabled = enabled; extended=null;
        unlocks.clear(); if (enabled) unlocks.addAll(next);
        used.clear(); counts.clear();
    }
    public boolean enabled() { return enabled; }
    public boolean unlocked(String id) { return enabled && unlocks.contains(id); }
    public boolean used(String id) { return used.contains(id); }
    public boolean consume(String id) { return enabled && used.add(ContentRegistry.id(id)); }
    public String[] unlocks() { return unlocks.toArray(new String[0]); }
    public String[] used() { return used.toArray(new String[0]); }
    public String[] counters() {
        List<String> rows = new ArrayList<>(); counts.forEach((k,v) -> rows.add(k+"="+v)); return rows.toArray(new String[0]);
    }
    public double next(String stream) {
        if (!enabled) throw new IllegalStateException("Content disabled");
        ContentRegistry.id(stream);
        long n = counts.getOrDefault(stream, 0L);
        if (n == Long.MAX_VALUE) throw new IllegalStateException("Content counter exhausted");
        counts.put(stream, n+1); return fixed(stream, n);
    }
    /** Stable roll independent of native RNG, other pools and JVM hash randomization. */
    public double fixed(String stream, long key) {
        ContentRegistry.id(stream);
        long h = 0xcbf29ce484222325L;
        for (int i=0; i<stream.length(); i++) { h ^= stream.charAt(i); h *= 0x100000001b3L; }
        long streamSeed=extended==null?seed:(stream.startsWith("region.")||stream.startsWith("variant.")||stream.startsWith("route.")?extended.regionSeed():extended.contentSeed());
        long z = streamSeed ^ h ^ (key * 0x9e3779b97f4a7c15L);
        z = (z ^ (z >>> 30)) * 0xbf58476d1ce4e5b9L;
        z = (z ^ (z >>> 27)) * 0x94d049bb133111ebL;
        z ^= z >>> 31;
        return (z >>> 11) * 0x1.0p-53;
    }
    public void restore(long seed, boolean enabled, String[] unlocked, String[] consumed, String[] counters) {
        Set<String> u = checked(Arrays.asList(unlocked)), c = checked(Arrays.asList(consumed));
        Map<String,Long> n = new TreeMap<>();
        for (String row : counters) {
            String[] pair = row.split("=", -1);
            if (pair.length != 2) throw new IllegalArgumentException("Invalid counter");
            long count = Long.parseLong(pair[1]);
            if (count <= 0 || n.put(ContentRegistry.id(pair[0]), count) != null) throw new IllegalArgumentException("Invalid counter");
        }
        if (!enabled && (!u.isEmpty() || !c.isEmpty() || !n.isEmpty())) throw new IllegalArgumentException("Disabled content has state");
        begin(seed, enabled, u); used.addAll(c); counts.putAll(n);
    }
    private static Set<String> checked(Collection<String> ids) {
        Set<String> result = new TreeSet<>();
        for (String id : ids) if (!result.add(ContentRegistry.id(id))) throw new IllegalArgumentException("Duplicate content state ID");
        return result;
    }
}
