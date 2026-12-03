// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.content;
import java.util.*;
/** Pure air-column placement. Every eligible cell lies within maxDistance of a column by walkable steps. */
public final class FloodLayout {
    private FloodLayout(){}
    public static List<Integer> columns(int w,int h,boolean[] walk,boolean[] eligible,int entry,int maxDistance){
        if(w<1||h<1||walk.length!=w*h||eligible.length!=walk.length||maxDistance<1)throw new IllegalArgumentException("Invalid map");
        List<Integer> result=new ArrayList<>();int first=-1,best=Integer.MAX_VALUE;
        for(int c=0;c<eligible.length;c++)if(eligible[c]&&walk[c]){int d=Math.max(Math.abs(c%w-entry%w),Math.abs(c/w-entry/w));if(d<best){first=c;best=d;}}
        int[] dist=new int[walk.length];Arrays.fill(dist,Integer.MAX_VALUE);ArrayDeque<Integer> q=new ArrayDeque<>();
        while(first>=0){result.add(first);dist[first]=0;q.add(first);
            while(!q.isEmpty()){int c=q.remove();for(int dy=-1;dy<=1;dy++)for(int dx=-1;dx<=1;dx++){if(dx==0&&dy==0)continue;int x=c%w+dx,y=c/w+dy;if(x<0||y<0||x>=w||y>=h)continue;int n=x+y*w;if(walk[n]&&dist[n]>dist[c]+1){dist[n]=dist[c]+1;q.add(n);}}}
            first=-1;for(int c=0;c<eligible.length;c++)if(eligible[c]&&walk[c]&&dist[c]>maxDistance&&(first<0||dist[c]>dist[first]))first=c;
        }return result;
    }
}
