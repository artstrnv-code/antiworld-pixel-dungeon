// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.content;
/** Pure rules, also usable by CLI tests. Coordinates are tile centres. */
public final class JasgRules {
    private JasgRules(){}
    public static int fortHP(int level){return 10<<(Math.max(1,Math.min(3,level))-1);}
    public static final float RADIUS=.36f, STEP=.65f;
    public static int[] cells(float x,float y,int w,int h){
        int[] tmp=new int[4];int n=0;
        for(int yy=(int)Math.floor(y-RADIUS+.5f);yy<=(int)Math.floor(y+RADIUS+.5f);yy++)for(int xx=(int)Math.floor(x-RADIUS+.5f);xx<=(int)Math.floor(x+RADIUS+.5f);xx++)if(xx>=0&&xx<w&&yy>=0&&yy<h)tmp[n++]=xx+yy*w;
        return java.util.Arrays.copyOf(tmp,n);
    }
    public static int chill(int level){return 3+Math.max(0,level);}
    public static int hits(int level){return 5+2*Math.max(0,level);}
}
