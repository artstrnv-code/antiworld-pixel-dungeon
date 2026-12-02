// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.levels.traps;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.*;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.utils.BArray;
import com.watabou.utils.PathFinder;
/** Three previously reserved trap appearances, now actual hazards. */
public final class ReturnedTraps {
    private ReturnedTraps(){}
    public abstract static class Cloud extends Trap {
        protected abstract Class<? extends Blob> cloud();
        public abstract int variant();
        @Override public void activate(){PathFinder.buildDistanceMap(pos,BArray.not(Dungeon.level.solid,null),2);for(int p=0;p<PathFinder.distance.length;p++)if(PathFinder.distance[p]<Integer.MAX_VALUE)GameScene.add(Blob.seed(p,20,cloud()));}
    }
    public static class Snow extends Cloud {protected Class<? extends Blob> cloud(){return Blizzard.class;}public int variant(){return 0;}}
    public static class Rats extends Cloud {protected Class<? extends Blob> cloud(){return RatGas.class;}public int variant(){return 1;}}
    public static class Rain extends Cloud {protected Class<? extends Blob> cloud(){return StormCloud.class;}public int variant(){return 2;}}
}
