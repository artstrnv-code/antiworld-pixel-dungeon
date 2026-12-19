package com.shatteredpixel.shatteredpixeldungeon.scenes;

import com.shatteredpixel.shatteredpixeldungeon.robots.RobotMob;

/** Delays a single touch on a robot until a possible second tap is ruled out. */
final class RobotTapTracker {
    static final long WINDOW_NS = 350_000_000L;

    private RobotMob robot;
    private int cell = -1;
    private int heroCell = -1;
    private long time;

    void reset() {
        robot = null;
        cell = -1;
        heroCell = -1;
    }

    boolean pending() {
        return robot != null;
    }

    int cell() {
        return cell;
    }

    boolean tap(RobotMob target, int targetCell, int ownerCell, long now) {
        boolean second = target == robot
                && targetCell == cell
                && ownerCell == heroCell
                && now - time >= 0
                && now - time <= WINDOW_NS;
        if (second) {
            reset();
            return true;
        }
        robot = target;
        cell = targetCell;
        heroCell = ownerCell;
        time = now;
        return false;
    }

    int poll(RobotMob target, int ownerCell, long now) {
        if (target != robot || ownerCell != heroCell) {
            reset();
            return -1;
        }
        if (now - time <= WINDOW_NS) return -1;
        int result = cell;
        reset();
        return result;
    }
}
