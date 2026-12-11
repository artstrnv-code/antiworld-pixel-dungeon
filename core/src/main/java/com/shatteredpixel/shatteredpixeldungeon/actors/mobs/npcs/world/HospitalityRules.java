// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.world;
/** No game dependencies: the same rules drive dialogue, property rejection, and the test suite. */
public final class HospitalityRules {
    private HospitalityRules(){}
    public enum Pickup { TAKE_AND_ANGER, WARN, EXPEL }
    public static int meal(boolean inside,boolean previouslyLeft){return !inside?2:previouslyLeft?3:1;}
    public static Pickup pickup(boolean gifted,boolean ate,int previousWarnings){
        if(!gifted||!ate)return Pickup.TAKE_AND_ANGER;
        return previousWarnings>=2?Pickup.EXPEL:Pickup.WARN;
    }
}
