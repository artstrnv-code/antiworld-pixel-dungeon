// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.content;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.HardMobs.GnollConvict;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.watabou.utils.PathFinder;
import java.util.ArrayList;
import java.util.Comparator;

/** A saved chain ID + ordered slots; no transient references between members. */
public final class LinkedMobAPI {
    private LinkedMobAPI() {}
    public static ArrayList<GnollConvict> members(GnollConvict m){
        ArrayList<GnollConvict> out=new ArrayList<>();
        if(m.chain==0){out.add(m);return out;}
        for(Mob candidate:Dungeon.level.mobs)if(candidate instanceof GnollConvict&&((GnollConvict)candidate).chain==m.chain&&candidate.isAlive())out.add((GnollConvict)candidate);
        out.sort(Comparator.comparingInt(a->a.slot));return out;
    }
    /** Atomically validate two adjoining free cells before adding the group. */
    public static boolean complete(Level l,GnollConvict leader,boolean live){
        if(leader.chain!=0)return true;
        for(int o:PathFinder.NEIGHBOURS8){int b=leader.pos+o;if(!HardBestiary.free(l,b,live))continue;
            for(int t:PathFinder.NEIGHBOURS8){int c=b+t;if(c==leader.pos||!HardBestiary.free(l,c,live))continue;
                leader.chain=leader.id();leader.slot=0;
                GnollConvict mid=new GnollConvict(),tail=new GnollConvict();mid.chain=tail.chain=leader.chain;mid.slot=1;tail.slot=2;mid.previousId=leader.id();tail.previousId=mid.id();
                HardBestiary.add(l,mid,b,live);HardBestiary.add(l,tail,c,live);return true;
            }
        }
        return false;
    }
    public static void berserk(GnollConvict m){for(GnollConvict g:members(m)){g.HP=Math.max(1,g.HP);g.lastTurn=true;}}
}
