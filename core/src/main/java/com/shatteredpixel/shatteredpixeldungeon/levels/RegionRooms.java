// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.levels;
import java.util.function.IntUnaryOperator;
import java.util.*;
import java.util.function.Supplier;

/** Reusable per-region room pool. Sampling without replacement avoids duplicate special rooms. */
public final class RegionRooms {
    private RegionRooms() {}
    public static <T> void add(List<T> target, int count, List<Supplier<? extends T>> pool, IntUnaryOperator index) {
        ArrayList<Supplier<? extends T>> remaining = new ArrayList<>(pool);
        while (count-- > 0 && !remaining.isEmpty()) {
            target.add(remaining.remove(index.applyAsInt(remaining.size())).get());
        }
    }
}
