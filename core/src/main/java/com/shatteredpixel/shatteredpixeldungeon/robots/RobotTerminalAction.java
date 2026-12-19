package com.shatteredpixel.shatteredpixeldungeon.robots;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroAction;
import com.shatteredpixel.shatteredpixeldungeon.jdollar.ProgrammingChallenge;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndRobotTerminal;

/** Interaction used by the robot-menu gesture. It approaches without swapping places. */
public final class RobotTerminalAction extends HeroAction.Interact {

    private final RobotMob robot;

    private RobotTerminalAction(RobotMob robot) {
        super(robot);
        this.robot = robot;
    }

    public static RobotMob visibleAt(int cell) {
        if (Dungeon.level == null || cell < 0 || cell >= Dungeon.level.length()
                || !Dungeon.level.heroFOV[cell]) return null;
        Char target = Actor.findChar(cell);
        return target instanceof RobotMob
                && target.alignment == Char.Alignment.ALLY
                && target.isAlive() ? (RobotMob) target : null;
    }

    public static void request(RobotMob robot) {
        Hero hero = Dungeon.hero;
        if (hero == null || !hero.ready || !hero.isAlive() || !manualAllowed()) return;

        RobotTerminalAction action = new RobotTerminalAction(robot);
        if (!action.available()) return;
        if (action.inReach(hero)) {
            action.perform(hero);
        } else {
            hero.curAction = action;
            hero.next();
        }
    }

    private static boolean manualAllowed() {
        return ProgrammingChallenge.manualAllowed();
    }

    @Override public boolean available() {
        return manualAllowed()
                && Dungeon.level != null
                && Dungeon.level.mobs.contains(robot)
                && robot.isAlive();
    }

    @Override public boolean inReach(Char actor) {
        return Dungeon.level != null && Dungeon.level.adjacent(actor.pos, robot.pos);
    }

    @Override public boolean perform(Char actor) {
        WndRobotTerminal.open(robot);
        return false;
    }
}
