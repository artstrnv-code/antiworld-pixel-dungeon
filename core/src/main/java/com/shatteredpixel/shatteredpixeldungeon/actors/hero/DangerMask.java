package com.shatteredpixel.shatteredpixeldungeon.actors.hero;

/** Temporary, hero-only navigation restrictions. Never changes level terrain. */
public final class DangerMask {
    private final int width, height, goal;
    private final boolean[] blocked;

    public DangerMask(int width, int height, int goal) {
        this.width = width;
        this.height = height;
        this.goal = goal;
        blocked = new boolean[width * height];
    }

    public boolean contains(int cell) {
        return cell >= 0 && cell < blocked.length;
    }

    public void mark(int cell) {
        // Record actual danger even at the destination; routing decides whether to allow it.
        if (contains(cell)) blocked[cell] = true;
    }

    public void radius(int center, int range) {
        if (!contains(center) || range < 0) return;
        int x = center % width, y = center / width;
        for (int row = Math.max(0, y-range); row <= Math.min(height-1, y+range); row++) {
            for (int col = Math.max(0, x-range); col <= Math.min(width-1, x+range); col++) {
                mark(row*width+col);
            }
        }
    }

    public void enemy(int center) {
        if (!contains(center) || !contains(goal)) return;
        // Approaching this enemy (or a cell next to it) is intentional.
        // Other enemies and independent environmental hazards remain blocked.
        int distance = Math.max(Math.abs(center%width-goal%width), Math.abs(center/width-goal/width));
        if (distance > 1) radius(center, 1);
    }

    /** Snapshot including danger at the destination, for the escape/override policy. */
    public boolean[] hazards() { return blocked.clone(); }

    public boolean[] apply(boolean[] original) {
        if (original.length != blocked.length) throw new IllegalArgumentException("map size mismatch");
        boolean[] result = original.clone();
        for (int cell = 0; cell < result.length; cell++) {
            if (blocked[cell] && cell != goal) result[cell] = false;
        }
        return result;
    }
}
