// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.actors.blobs;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
/** Fixed-area variant of the original Blizzard. Each seeded cell freezes for its own exact duration. */
public class SuperfrostBlizzard extends Blizzard {
    @Override protected void evolve(){
        Fire fire=(Fire)Dungeon.level.blobs.get(Fire.class);
        Freezing freeze=(Freezing)Dungeon.level.blobs.get(Freezing.class);
        Inferno inferno=(Inferno)Dungeon.level.blobs.get(Inferno.class);
        for(int p=0;p<cur.length;p++){
            off[p]=0;
            if(cur[p]<=0||Dungeon.level.solid[p])continue;
            if(fire!=null)fire.clear(p);if(freeze!=null)freeze.clear(p);
            if(inferno!=null&&inferno.volume>0&&inferno.cur[p]>0){inferno.clear(p);continue;}
            Freezing.freeze(p);Freezing.freeze(p);off[p]=cur[p]-1;volume+=off[p];
        }
    }
}
