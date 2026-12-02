package com.shatteredpixel.shatteredpixeldungeon.levels;

/** Pure rules shared by the server-room actors and arena. No engine dependency. */
public final class ServerRules {
    private ServerRules(){}
    public static final int POWER_RADIUS=5;
    public static boolean powersRobot(boolean active,boolean living,boolean sameAlignment,boolean dwarf,int distance){
        return active && living && sameAlignment && dwarf && distance>=0 && distance<=POWER_RADIUS;
    }
    public static boolean canRevealLead(boolean serverDead){return !serverDead;}
    public static boolean canComplete(boolean serverDead,boolean teamLeadDead){return serverDead && !teamLeadDead;}
    public static boolean canExit(boolean teamLeadDead){return teamLeadDead;}
    public static int gateCell(int width){return 21*width+7;}
    public static int leadCell(int width){return 23*width+7;}
}
