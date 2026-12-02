// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.content;
import java.util.*;
/** Exact multiset matching, independent of game state and UI slot count. */
public final class GreatRecipeMatch {
    private GreatRecipeMatch(){}
    public static boolean matches(Class<?>[] types,int[] quantities,List<Class<?>> actual,List<Integer> counts){
        if(types.length!=quantities.length||actual.size()!=counts.size())return false;
        int[] found=new int[types.length];
        for(int k=0;k<actual.size();k++){
            int n=counts.get(k);if(n<=0)return false;
            int i=0;while(i<types.length&&types[i]!=actual.get(k))i++;
            if(i==types.length||n>quantities[i]-found[i])return false;
            found[i]+=n;
        }
        return Arrays.equals(quantities,found);
    }
}
