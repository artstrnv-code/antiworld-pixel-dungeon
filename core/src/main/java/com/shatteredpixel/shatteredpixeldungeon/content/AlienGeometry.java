// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.content;
import java.util.*;
/** Grid geometry independent of the game and rendering. */
public final class AlienGeometry {
    private AlienGeometry(){}
    public static int[] square(int center,int radius,int w,int h){int x=center%w,y=center/w;if(x-radius<0||x+radius>=w||y-radius<0||y+radius>=h)return new int[0];int[] out=new int[(2*radius+1)*(2*radius+1)];int i=0;for(int dy=-radius;dy<=radius;dy++)for(int dx=-radius;dx<=radius;dx++)out[i++]=(y+dy)*w+x+dx;return out;}
    /** Eight-direction laser, three parallel lanes for a thick beam. A shelf is not a wall. */
    public static int[] beam(int center,int dx,int dy,int radius,int halfWidth,int w,int h,java.util.function.IntPredicate wall){
        if(Math.abs(dx)>1||Math.abs(dy)>1||(dx==0&&dy==0))throw new IllegalArgumentException("direction");
        LinkedHashSet<Integer> cells=new LinkedHashSet<>();int x=center%w,y=center/w;
        // For diagonal rays, parallel offsets are one tile horizontally, preventing a checkerboard of gaps.
        int sx=dy==0?0:1,sy=dy==0?1:0;
        for(int lane=-halfWidth;lane<=halfWidth;lane++)for(int step=radius+1;step<=Math.max(w,h);step++){
            int nx=x+dx*step+sx*lane,ny=y+dy*step+sy*lane;
            if(nx<=0||ny<=0||nx>=w-1||ny>=h-1)break;int p=nx+ny*w;if(wall.test(p))break;cells.add(p);
        }
        return cells.stream().mapToInt(Integer::intValue).toArray();
    }
    /** Three raster lanes at any angle. The ray crosses the whole body before
     * entering the arena, so even the first exterior tile can be hit. */
    public static int[] aimedBeam(int center,int dx,int dy,int radius,int halfWidth,int w,int h,java.util.function.IntPredicate wall){
        if(dx==0&&dy==0)throw new IllegalArgumentException("direction");
        int x=center%w,y=center/w,steps=Math.max(Math.abs(dx),Math.abs(dy));
        boolean horizontal=Math.abs(dx)>=Math.abs(dy);
        LinkedHashSet<Integer> cells=new LinkedHashSet<>();
        for(int lane=-halfWidth;lane<=halfWidth;lane++){
            for(int step=0;step<=Math.max(w,h);step++){
                int nx=x+(int)Math.round(step*(double)dx/steps)+(horizontal?0:lane);
                int ny=y+(int)Math.round(step*(double)dy/steps)+(horizontal?lane:0);
                if(nx<=0||ny<=0||nx>=w-1||ny>=h-1)break;
                if(Math.abs(nx-x)<=radius&&Math.abs(ny-y)<=radius)continue;
                int p=nx+ny*w;
                if(wall.test(p))break;
                cells.add(p);
            }
        }
        return cells.stream().mapToInt(Integer::intValue).toArray();
    }
}
