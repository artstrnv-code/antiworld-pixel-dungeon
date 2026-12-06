package com.shatteredpixel.shatteredpixeldungeon.scenes;

/** Recognizes repeated physical taps on one map cell, including a third tap. */
public final class HazardTapTracker {
    public static final long WINDOW_NS = 350_000_000L;
    private int cell = -1;
    private long time;

    public boolean tap(int target, long now, boolean canStart) {
        long elapsed = now - time;
        boolean repeated = target >= 0 && target == cell && elapsed >= 0 && elapsed <= WINDOW_NS;
        if (target >= 0 && (canStart || repeated)) {
            cell = target;
            time = now;
        } else reset();
        return repeated;
    }

    public void reset() { cell = -1; }
}
