// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.levels;
import java.util.Arrays;
/** Pure, deterministic placement plan. Each input maps to one retained container. */
public final class LootPackingPlan {
    private LootPackingPlan(){}
    private static int distance(int a,int b,int w){return Math.max(Math.abs(a%w-b%w),Math.abs(a/w-b/w));}
    public static int[] plan(int[] positions,int[] sizes,int[] ranks,int width){
        int n=positions.length;int[] result=new int[n],loads=sizes.clone();Arrays.fill(result,-1);if(n==0)return result;
        int count=(n+3)/4;
        // Choose spaced-apart existing piles, preferring room cells. Every destination is an input.
        for(int k=0;k<count;k++){
            int best=-1,bestRank=Integer.MAX_VALUE,bestDistance=-1;
            for(int i=0;i<n;i++)if(result[i]<0){int nearest=Integer.MAX_VALUE;for(int j=0;j<n;j++)if(result[j]==j)nearest=Math.min(nearest,distance(positions[i],positions[j],width));
                if(ranks[i]<bestRank||ranks[i]==bestRank&&nearest>bestDistance){best=i;bestRank=ranks[i];bestDistance=nearest;}}
            result[best]=best;
        }
        for(int i=0;i<n;i++)if(result[i]<0){int best=-1,score=Integer.MAX_VALUE;for(int j=0;j<n;j++)if(result[j]==j){int s=5*loads[j]+distance(positions[i],positions[j],width);if(s<score){score=s;best=j;}}
            result[i]=best;loads[best]+=sizes[i];}
        return result;
    }
}
