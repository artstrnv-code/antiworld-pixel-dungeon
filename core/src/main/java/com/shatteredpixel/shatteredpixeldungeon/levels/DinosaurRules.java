package com.shatteredpixel.shatteredpixeldungeon.levels;
/** Pure balance and geometry, independently testable. */
public final class DinosaurRules {
 private DinosaurRules(){} public static int phaseFloor(int max,int completed){return completed==0?(max*3+3)/4:completed==1?(max+3)/4:0;}
 public static int[] arc(int p,int width,int dx,int dy){int[] x={1,1,0,-1,-1,-1,0,1},y={0,1,1,1,0,-1,-1,-1};for(int i=0;i<8;i++)if(x[i]==dx&&y[i]==dy){int a=(i+7)%8,b=(i+1)%8;return new int[]{p+x[a]+width*y[a],p+dx+width*dy,p+x[b]+width*y[b]};}return new int[0];}
 public static int questPoints(int count,boolean boss){return Math.min(6,Math.max(0,count))*300+(boss?600:0);}
}
