package com.shatteredpixel.shatteredpixeldungeon.levels;
/** Pure layout rules, shared by generation, flood ordering, and tests. */
public final class ForgeRules {
 public static final int W=45,C=22,R=12;
 public static final int BOSS_W=55;
 private ForgeRules(){}
 public enum ArenaPart { WALL, FLOOR, FURNACE }
 public static ArenaPart arenaPart(int x,int y,int width){
     if(x<2||y<2||x>=width-2||y>=width-2)return ArenaPart.WALL;
     return hole(x,y,width)&&!island(x,y,width)&&!bridge(x,y,width)?ArenaPart.FURNACE:ArenaPart.FLOOR;
 }
 public static int radius(int width){return width>=BOSS_W?15:R;}
 public static boolean hole(int x,int y,int width){int dx=x-width/2,dy=y-width/2,r=radius(width);return dx*dx+dy*dy<=r*r;}
 public static boolean island(int x,int y,int width){int dx=x-width/2,dy=y-width/2,r=width>=BOSS_W?4:3;return dx*dx+dy*dy<=r*r;}
 public static boolean bridge(int x,int y,int width){int dx=x-width/2,dy=y-width/2;return hole(x,y,width)&&(Math.abs(dx)<=1||Math.abs(dy)<=1||(dx>0&&dy>0&&Math.abs(dx-dy)<=1));}
 public static int ring(int x,int y,int width){return Math.max(Math.abs(x-width/2),Math.abs(y-width/2));}
 public static boolean hole(int x,int y){int dx=x-C,dy=y-C;return dx*dx+dy*dy<=R*R;}
 public static boolean island(int x,int y){int dx=x-C,dy=y-C;return dx*dx+dy*dy<=9;}
 public static boolean bridge(int x,int y){int dx=x-C,dy=y-C;return hole(x,y)&&(dx==0||dy==0||(dx==dy&&dx>0));}
 public static int ring(int x,int y){return Math.max(Math.abs(x-C),Math.abs(y-C));}
 public static boolean second(int hp,int ht){return 2L*hp<=ht;}
 public static boolean warn(int hp,int ht){return 4L*hp<3L*ht;}
}
