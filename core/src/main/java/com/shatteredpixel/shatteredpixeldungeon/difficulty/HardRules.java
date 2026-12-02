// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.difficulty;
import java.util.*;
/** Pure balance policy, independent of the engine. */
public final class HardRules {
    private HardRules() {}
    public static final float STAT = 1.1f;
    public static final float GENERATION = 1.2f;
    public static final int CATALYST_CHANCE = 35, CATALYST_PRICE = 300;
    public static final int CORE_HP = 45, CORE_WAVE_INTERVAL = 3;
    public static final int TENGU_JUMP_INTERVAL = 4, HARIKOTO_DASH_INTERVAL = 3;
    public static final int DM_ATTACK_INTERVAL = 5, RAT_DEATH_SWARM = 12;
    public static int count(int base, boolean hard){return hard ? Math.round(base * GENERATION) : base;}
    public static int stat(int base, boolean hard){return hard ? Math.round(base * STAT) : base;}
    public static int miniDamage(int amount){return Math.min(5, Math.max(0, amount));}
    /** Choose 2 or 3 distinct main-route non-boss floors per resource, reproducible after reload. */
    public static Set<Integer> extraFloors(long seed, boolean strength){
        Random r = new Random(seed ^ (strength ? 0x4f674d3L : 0x73e4561L));
        List<Integer> floors = new ArrayList<>();
        for(int d=2;d<25;d++) if(d%5!=0) floors.add(d);
        Collections.shuffle(floors,r);
        return new HashSet<>(floors.subList(0,2+r.nextInt(2)));
    }
    public static int extraChallenges(int current, int[] masks, long seed){
        List<Integer> available=new ArrayList<>();
        for(int mask:masks)if((current&mask)==0)available.add(mask);
        Collections.shuffle(available,new Random(seed));
        for(int i=0;i<Math.min(3,available.size());i++)current|=available.get(i);
        return current;
    }
}
