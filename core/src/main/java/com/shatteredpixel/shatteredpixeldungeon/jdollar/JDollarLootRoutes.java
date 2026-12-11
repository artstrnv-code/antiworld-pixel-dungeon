// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.jdollar;
import java.util.Arrays;
/** One bounded BFS per snapshot, with a separate physical passability/risk mask. */
public final class JDollarLootRoutes {
    private final int width,height,start;
    private final int[] distance,first,previous;
    public JDollarLootRoutes(int width,int height,boolean[] walk,boolean[] danger,int start){
        int n=walk.length;
        if(width<=0||height<=0||(long)width*height!=n||danger.length!=n||start<0||start>=n)throw new IllegalArgumentException("invalid map");
        this.width=width;this.height=height;this.start=start;
        distance=new int[n];first=new int[n];previous=new int[n];Arrays.fill(distance,-1);Arrays.fill(first,-1);Arrays.fill(previous,-1);
        int[] queue=new int[n];int head=0,tail=0;queue[tail++]=start;distance[start]=0;first[start]=start;previous[start]=start;
        while(head<tail){int from=queue[head++];int x=from%width,y=from/width;
            for(int dy=-1;dy<=1;dy++)for(int dx=-1;dx<=1;dx++){
                if(dx==0&&dy==0)continue;int nx=x+dx,ny=y+dy;if(nx<0||ny<0||nx>=width||ny>=height)continue;
                int c=nx+ny*width;if(distance[c]>=0||!walk[c]||(!danger[from]&&danger[c]))continue;
                distance[c]=distance[from]+1;previous[c]=from;first[c]=from==start?c:first[from];queue[tail++]=c;
            }
        }
    }
    public int distance(int c){return c>=0&&c<distance.length?distance[c]:-1;}
    public int first(int c){return c>=0&&c<first.length?first[c]:-1;}
    /** Previous cell on the shortest known route, or -1 for an unreachable cell. */
    public int previous(int c){return c>=0&&c<previous.length?previous[c]:-1;}
    public int bestApproach(int target){
        if(target<0||target>=distance.length)return -1;int best=-1;
        for(int dy=-1;dy<=1;dy++)for(int dx=-1;dx<=1;dx++){
            int x=target%width+dx,y=target/width+dy;if(x<0||y<0||x>=width||y>=height)continue;
            int c=x+y*width;if(distance[c]>=0&&(best<0||distance[c]<distance[best]))best=c;
        }return best;
    }
    public int nearestSafe(boolean[] danger){int best=-1;for(int c=0;c<distance.length;c++)if(!danger[c]&&distance[c]>=0&&(best<0||distance[c]<distance[best]))best=c;return best;}
}
