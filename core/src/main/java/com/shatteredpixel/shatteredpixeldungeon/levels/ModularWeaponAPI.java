package com.shatteredpixel.shatteredpixeldungeon.levels;
/** Pure slot geometry and timing. 24 distinct positions around the perimeter of the 13x13 body. */
public final class ModularWeaponAPI {
 public static final int COUNT=24, SIZE=13, REFLECTIONS=12, WARNING=3;
 public static final int CANNON=0, FLAME=1, PISTOL=2, ARM=3, BALLISTA=4;
 private ModularWeaponAPI(){}
 public static int kind(int module){return module==0?BALLISTA:module%7==0?ARM:module%3;}
 public static int x(int slot){int s=slot%6;switch(slot/6){case 0:return 1+2*s;case 1:return 12;case 2:return 11-2*s;default:return 0;}}
 public static int y(int slot){int s=slot%6;switch(slot/6){case 0:return 0;case 1:return 1+2*s;case 2:return 12;default:return 11-2*s;}}
 public static int slot(int module,int rotation){return (module+rotation)%COUNT;}
 public static int cell(int width,int center,int slot){return center+(x(slot)-6)+(y(slot)-6)*width;}
 public static int reflect(int reflected, boolean wall){return wall?Math.min(REFLECTIONS,reflected+1):reflected;}
 public static boolean victorious(int reflected){return reflected>=REFLECTIONS;}
 public static int remaining(int reflected){return Math.max(0,REFLECTIONS-reflected);}
}
