// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.jdollar;
import java.util.Arrays;
/** Relative move pathfinding uses only caller-supplied known walkable cells. */
public final class JDollarPath {
    private JDollarPath(){}
    /** A closed normal door is solid for sight/projectiles, not for walking. */
    public static boolean walkable(boolean inside, boolean passable, boolean solid,
                                   boolean pit, boolean ordinaryDoor){
        return inside && passable && !pit && (!solid || ordinaryDoor);
    }
    public static int next(int width,int height,boolean[] walk,int start,int goal){
        int n=walk.length;if(width<=0||height<=0||(long)width*height!=n||start<0||goal<0||start>=n||goal>=n||start==goal||!walk[goal])return -1;
        int[] queue=new int[n],first=new int[n];Arrays.fill(first,-1);first[start]=start;int head=0,tail=0;queue[tail++]=start;
        int[][] delta={{0,-1},{1,0},{0,1},{-1,0},{1,-1},{1,1},{-1,1},{-1,-1}};
        while(head<tail){int cell=queue[head++],x=cell%width,y=cell/width;for(int[] d:delta){int nx=x+d[0],ny=y+d[1];if(nx<0||ny<0||nx>=width||ny>=height)continue;int dest=nx+ny*width;if(!walk[dest]||first[dest]>=0)continue;first[dest]=cell==start?dest:first[cell];if(dest==goal)return first[dest];queue[tail++]=dest;}}
        return -1;
    }
}
