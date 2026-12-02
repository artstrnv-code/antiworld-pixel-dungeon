// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.levels;
/** Shared geometry, independent of rendering and the actor scheduler. */
public final class TearsLayout {
    public static final int SIZE=39;
    private TearsLayout(){}
    public static boolean open(int x,int y,boolean arena){
        if(x<3||x>35||y<3||y>35)return false;
        if(arena)return true;
        int a=(x-3)%12,b=(y-3)%12;
        return (a<9&&b<9)||(a>=9&&b>=3&&b<=5)||(b>=9&&a>=3&&a<=5);
    }
    public static int entry(){return 7+7*SIZE;}
    public static int exit(){return 31+31*SIZE;}
}
