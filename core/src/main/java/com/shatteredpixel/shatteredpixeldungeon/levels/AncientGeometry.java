package com.shatteredpixel.shatteredpixeldungeon.levels;
import java.util.Arrays;
/** Bounded geometric operations shared by the liquid and attack systems. */
public final class AncientGeometry {
    private AncientGeometry(){}
    public static int[] neighbors8(int w,int h,int cell){
        int[] result=new int[8];int count=0,x=cell%w,y=cell/w;
        for(int dy=-1;dy<=1;dy++)for(int dx=-1;dx<=1;dx++){
            int xx=x+dx,yy=y+dy;
            if((dx!=0||dy!=0)&&xx>0&&yy>0&&xx<w-1&&yy<h-1)result[count++]=xx+yy*w;
        }
        return Arrays.copyOf(result,count);
    }
    /** Digital straight line in any direction; stops at solid terrain or the map edge. */
    public static int[] ray(int w,int h,boolean[] solid,int from,int target,int range){
        int x=from%w,y=from/w,dx=target%w-x,dy=target/w-y;
        int norm=Math.max(Math.abs(dx),Math.abs(dy));if(norm==0||range<=0)return new int[0];
        int[] cells=new int[range];int count=0;
        for(int n=1;n<=range;n++){
            int xx=x+Math.round(n*dx/(float)norm),yy=y+Math.round(n*dy/(float)norm);
            if(xx<=0||yy<=0||xx>=w-1||yy>=h-1)break;
            int c=xx+yy*w;if(solid[c])break;cells[count++]=c;
        }
        return Arrays.copyOf(cells,count);
    }
}
