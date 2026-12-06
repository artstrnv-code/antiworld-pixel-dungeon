// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.world;
import java.util.Calendar;
import java.util.TimeZone;
/** Approximate full-moon calendar, epoch 2024-03-25 07:00 UTC. Night belongs to its evening date. */
public final class WorldCalendar {
    private WorldCalendar(){}
    public static final long FULL_MOON=1711350000000L;
    public static final double MONTH=29.53059*86400000d;
    public static boolean moonNight(long now,TimeZone zone){
        Calendar night=Calendar.getInstance(zone);night.setTimeInMillis(now);int hour=night.get(Calendar.HOUR_OF_DAY);
        if(hour>=4&&hour<20)return false;if(hour<4)night.add(Calendar.DATE,-1);
        int y=night.get(Calendar.YEAR),d=night.get(Calendar.DAY_OF_YEAR);
        long full=FULL_MOON+Math.round(Math.rint((now-FULL_MOON)/MONTH)*MONTH);
        Calendar phase=Calendar.getInstance(zone);phase.setTimeInMillis(full);
        return phase.get(Calendar.YEAR)==y&&phase.get(Calendar.DAY_OF_YEAR)==d;
    }
    public static boolean moonNight(){return moonNight(System.currentTimeMillis(),TimeZone.getDefault());}
}
