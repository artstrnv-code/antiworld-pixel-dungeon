// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.meta;
/** Pure, reusable event counter / reward threshold policy. */
public final class BossMilestones {
    private BossMilestones(){}
    public static int advance(int wins, boolean eligible, boolean firstInRun){
        if(!eligible || !firstInRun || wins==Integer.MAX_VALUE)return wins;
        return wins+1;
    }
    public static boolean reached(int wins,int threshold){return wins>=threshold;}
    public static boolean applyDwarfRewards(MetaProgress profile,int wins){
        boolean changed=false;
        if(reached(wins,1))changed|=profile.grant("item.excalibur");
        if(reached(wins,5))changed|=profile.grant("feature.hard");
        if(reached(wins,10))changed|=profile.grant("mob.destroyer");
        return changed;
    }
}
