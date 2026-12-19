package com.shatteredpixel.shatteredpixeldungeon.robots;

/** In-game source templates. Installing one uses the ordinary J$ compiler and action limits. */
public final class RobotPrograms {
    private RobotPrograms() {}

    // Stay adjacent so the robot follows into the doorway before the owner turns a corner.
    public static final String GUARDIAN =
            "% Guardian 1.2\n"
            + "[tools]::std!if`mark<follow> [bigger] [hero]::Distance, 1:\n"
            + "begin\n"
            + "    [robot]::move!([hero]::PositionX,[hero]::PositionY)\n"
            + "end\n"
            + "[tools]::std!if`mark<attack> [equal] [robot]::Acted, false:\n"
            + "begin\n"
            + "    [tools]::std!if`mark<enemy> [unequal] [sensors]::NearestEnemy, null:\n"
            + "    begin\n"
            + "        [combat]::lightning!([sensors]::NearestEnemy)\n"
            + "    end\n"
            + "end\n";
}
