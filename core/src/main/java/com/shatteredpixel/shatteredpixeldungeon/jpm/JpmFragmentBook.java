// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.jpm;

import java.util.*;

/** Immutable registry of full hashes and independently searchable fragment descriptors.
 * No plaintext address or selected salt is stored here. No game dependencies. */
public final class JpmFragmentBook {
    private JpmFragmentBook() {}

    static final class Entry {
        final String hash, descriptor;
        Entry(String hash, String descriptor) { this.hash = hash; this.descriptor = descriptor; }
    }

    static final class Builder {
        final Map<String, Entry> entries = new LinkedHashMap<>();
        final Set<String> hashes = new HashSet<>();
        void add(String key, String hash, String descriptor) {
            if (!hash.matches("[0-9a-f]{128}") || !hashes.add(hash)
                    || entries.putIfAbsent(key, new Entry(hash, descriptor)) != null) {
                throw new IllegalStateException("Duplicate or invalid JPM2 key: " + key);
            }
        }
    }

    private static final Map<String, Entry> ENTRIES = load();
    private static Map<String, Entry> load() {
        Builder b = new Builder();
        JpmAddressData.load(b);
        return Collections.unmodifiableMap(b.entries);
    }

    public static String hash(String key) {
        Entry e = ENTRIES.get(key);
        return e == null ? null : e.hash;
    }
    public static Set<String> keys() { return ENTRIES.keySet(); }
    static Entry entry(String key) {
        Entry e = ENTRIES.get(key);
        if (e == null) throw new IllegalArgumentException("Unknown JPM2 key: " + key);
        return e;
    }
}
