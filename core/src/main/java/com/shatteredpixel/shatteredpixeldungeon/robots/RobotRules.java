package com.shatteredpixel.shatteredpixeldungeon.robots;

/** Stable component IDs and balance; deliberately independent of the game engine. */
public final class RobotRules {
    private RobotRules() {}
    public static final int HP=50, DR=5, SENSOR_RANGE=8, BUDGET=4000;
    public static final float PART_DROP=.75f, MODULE_DROP=.50f, RECOVERY=.30f;
    public enum Part {
        BODY, WALK, JUMP, SWIM, FLY, BATTERY,
        MANIPULATOR(1,5,12,1), ELECTRODE(6,8,16,3), LASER(8,10,20,4),
        MACHINEGUN(6,3,6,3), FLAMETHROWER(3,4,8,4), MORTAR(7,12,24,6), FREEZER(5,3,7,4),
        ARMOR, HULL, REPAIR(1,0,0,6), RADAR, SHIELD(0,0,0,8), ACCELERATOR;
        public final int range,min,max,cooldown;
        Part(){this(0,0,0,0);}
        Part(int range,int min,int max,int cooldown){this.range=range;this.min=min;this.max=max;this.cooldown=cooldown;}
        /** Each component has its own stable JPM2 key, despite sharing an item class. */
        public String jpmKey(){return "robotpart:"+name();}
        public boolean walking(){return this==WALK||this==JUMP||this==SWIM||this==FLY;}
        public boolean module(){return ordinal()>=MANIPULATOR.ordinal();}
        public boolean weapon(){return min>0;}
    }
}
