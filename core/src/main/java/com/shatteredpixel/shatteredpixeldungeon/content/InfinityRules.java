package com.shatteredpixel.shatteredpixeldungeon.content;
/** Saturating arithmetic: no negative HP or integer wrap even after hundreds of cycles. */
public final class InfinityRules {
 public static int scale(int base,int cycle){if(base<=0)return base;long n=base;for(int i=0;i<cycle;i++){n*=5;if(n>=100000000)return 100000000;}return (int)n;}
 public static int next(int n){return n==Integer.MAX_VALUE?n:n+1;}
}
