package com.shatteredpixel.shatteredpixeldungeon.robots;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.quest.vault.*;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Random;

/** The language used by a machine is a lore property, not a permission to run cheat code. */
public final class MachineDiagnostics {
    private MachineDiagnostics(){}
    public static int generation(Char c){
        if(c instanceof DM201||c instanceof VaultDM100||c instanceof VaultDM200||c instanceof ServerMobs.Robot||c instanceof HardMobs.BackedUpAutomaton)return 2;
        if(c instanceof DM50||c instanceof DM100||c instanceof DM200||c instanceof DM300)return 1;
        return 0;
    }
    private static final String[] OLD={"[J+-] register status: OK", "[J+-] warn: voltage unstable", "[J+-] executing combat instruction", "[J+-] sensor bus timeout"};
    private static final String[] NEW={"[J$] runtime: combat protocol active", "[J$] warn: target reference lost", "[J$] sensor.read!: retry", "[J$] runtime: actuator online"};
    public static void tick(Mob m){int g=generation(m);if(g==0||Dungeon.level==null||!Dungeon.level.heroFOV[m.pos]||Random.Int(70)!=0)return;String[] lines=g==1?OLD:NEW;GLog.i("%s: %s",m.name(),lines[Random.Int(lines.length)]);}
    public static void death(Mob m){int g=generation(m);if(g==0||Dungeon.level==null)return;
        if(Dungeon.level.heroFOV[m.pos]&&Random.Int(2)==0)GLog.n("%s: %s",m.name(),g==1?"[J+-] fault 4004: execution halted":"runtime error: 4004 i die(");
        if(m.alignment!=Char.Alignment.ENEMY)return;
        if(Random.Float()<RobotRules.PART_DROP){RobotRules.Part[] basic={RobotRules.Part.BODY,RobotRules.Part.BATTERY,RobotRules.Part.WALK,RobotRules.Part.JUMP,RobotRules.Part.SWIM,RobotRules.Part.FLY};int pick=Random.Int(9);RobotRules.Part p=basic[pick<6?pick:pick-6];drop(m,p);}
        if(Random.Float()<RobotRules.MODULE_DROP){RobotRules.Part[] all=RobotRules.Part.values();drop(m,all[Random.IntRange(RobotRules.Part.MANIPULATOR.ordinal(),all.length-1)]);}
    }
    private static void drop(Mob m,RobotRules.Part kind){Dungeon.level.drop(new RobotPart(kind),m.pos).sprite.drop();}
}
