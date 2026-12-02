// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.content;
/** Pure decisions for the mirror region, separate from rendering and actor state. */
public final class MirrorRules {
    private MirrorRules(){}
    public static final int FORMS=6, FORM_TURNS=4;
    public static final int EXTRA_MIN=15, EXTRA_MAX=30, RARE_WEIGHT_BONUS=100;
    public static final int RICH_ROOM_CHANCE=8, RICH_ROOM_MIN=4, RICH_ROOM_MAX=9;
    /** Offset draw in 0..4 gives every other form exactly once. */
    public static int nextForm(int current,int draw){if(current<0||current>=FORMS||draw<0||draw>=FORMS-1)throw new IllegalArgumentException();return (current+1+draw)%FORMS;}
    public static int localDepth(int effectiveDepth){if(effectiveDepth<21||effectiveDepth>25)throw new IllegalArgumentException();return effectiveDepth-20;}
}
