package com.shatteredpixel.shatteredpixeldungeon.robots;

import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.watabou.utils.PathFinder;

import java.util.Arrays;

/** Uses engine terrain flags and pathfinding. Visibility and other actors are supplied by the tests. */
public final class RobotNavigationTest {
    private static final int WIDTH = 11;
    private static int checks;

    private static void check(boolean value, String message) {
        checks++;
        if (!value) throw new AssertionError(message);
    }

    private static boolean allows(int tile, boolean flying) {
        int flags = Terrain.flags[tile];
        return RobotNavigation.canEnter(tile, (flags & Terrain.SOLID) != 0,
                (flags & Terrain.PASSABLE) != 0, (flags & Terrain.AVOID) != 0,
                (flags & Terrain.PIT) != 0, flying);
    }

    private static int at(int x, int y) {
        return WIDTH * y + x;
    }

    public static void main(String[] args) {
        for (boolean flying : new boolean[]{false, true}) {
            check(allows(Terrain.DOOR, flying), "ordinary door");
            check(allows(Terrain.OPEN_DOOR, flying), "open door");
            for (int blocked : new int[]{Terrain.WALL, Terrain.LOCKED_DOOR, Terrain.HERO_LKD_DR,
                    Terrain.SECRET_DOOR, Terrain.CRYSTAL_DOOR, Terrain.RED_DOOR, Terrain.STASIS_DOOR}) {
                check(!allows(blocked, flying), "restricted terrain " + blocked);
            }
        }
        check(!allows(Terrain.CHASM, false) && allows(Terrain.CHASM, true), "flight and pits");
        check(!RobotNavigation.canEnter(Terrain.DOOR, true, false, false, false, false),
                "respect temporary obstruction on an ordinary door");

        PathFinder.setMapSize(WIDTH, 9);
        int[] tiles = new int[WIDTH * 9];
        Arrays.fill(tiles, Terrain.WALL);
        boolean[] pass = new boolean[tiles.length];
        int from = at(3, 5), door = at(4, 2), owner = at(7, 5);
        for (int y = 2; y <= 5; y++) tiles[at(3, y)] = Terrain.EMPTY;
        tiles[door] = Terrain.DOOR;
        for (int i = 0; i < tiles.length; i++) pass[i] = allows(tiles[i], false);
        RobotNavigation nav = new RobotNavigation();
        nav.remember(door);
        nav.remember(owner);
        nav.remember(owner);
        check(nav.snapshot().length == 2, "stationary owner should not erase the door");
        RobotNavigation restored = new RobotNavigation();
        restored.restore(nav.snapshot());
        check(restored.approach(from, owner, WIDTH, pass, tiles) == at(3, 4),
                "move sideways to a door after restoring a save");
        check(restored.approach(at(3, 4), owner, WIDTH, pass, tiles) == at(3, 3), "approach the corner");
        check(restored.approach(at(3, 3), owner, WIDTH, pass, tiles) == door, "enter a closed door");

        restored.restore(null);
        check(restored.approach(from, owner, WIDTH, pass, tiles) == at(3, 4),
                "old saves have no trail but can still use a visible door");
        pass[door] = false;
        nav.remember(door);
        check(nav.approach(from, owner, WIDTH, pass, tiles) == -1, "occupied or hidden door");
        pass[door] = true;
        pass[at(3, 4)] = false;
        check(nav.approach(from, owner, WIDTH, pass, tiles) == -1, "disconnected waypoint");
        for (int i = 0; i < 200; i++) nav.remember(i);
        check(nav.snapshot().length == 32 && nav.snapshot()[31] == 199, "bounded owner trail");
        check(nav.approach(from, owner, WIDTH, pass, tiles) == -1, "ignore out-of-bounds history");
        System.out.println("Robot navigation: " + checks + " checks passed");
    }
}
