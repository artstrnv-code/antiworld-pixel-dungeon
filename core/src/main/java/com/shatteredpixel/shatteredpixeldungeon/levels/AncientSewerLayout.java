package com.shatteredpixel.shatteredpixeldungeon.levels;
import java.util.Random;
/** Independent geometry: all coordinates are bounded and all halls share dry corridors. */
public final class AncientSewerLayout {
    public static final int WALL=0,FLOOR=1,BANK_H=2,BANK_V=3,WALKWAY=4,STILL_WATER=5,WILD_WATER=6,STILL_SLUDGE=7,WILD_SLUDGE=8;
    public final int width,height,entry,exit,boss; public final int[] cells;
    private AncientSewerLayout(int w,int h,int entry,int exit,int boss){width=w;height=h;this.entry=entry;this.exit=exit;this.boss=boss;cells=new int[w*h];}
    private void put(int x,int y,int t){if(x>0&&y>0&&x<width-1&&y<height-1)cells[x+y*width]=t;}
    private void rect(int x,int y,int w,int h,int t){for(int yy=y;yy<y+h;yy++)for(int xx=x;xx<x+w;xx++)put(xx,yy,t);}
    private void pool(int x,int y,int w,int h,Random r,boolean poison){
        rect(x-1,y-1,w+2,h+2,BANK_H);rect(x-1,y,1,h,BANK_V);rect(x+w,y,1,h,BANK_V);
        int centerX=x+w/2,centerY=y+h/2;
        for(int yy=y;yy<y+h;yy++)for(int xx=x;xx<x+w;xx++){
            boolean inner=Math.abs(xx-centerX)+Math.abs(yy-centerY)<Math.max(w,h)/2;
            if(inner||r.nextInt(4)!=0)put(xx,yy,(poison?STILL_SLUDGE:STILL_WATER)+(r.nextInt(5)==0?1:0));
            else put(xx,yy,FLOOR);
        }
    }
    public static AncientSewerLayout make(long seed,boolean arena){
        Random r=new Random(seed);
        if(arena){
            AncientSewerLayout l=new AncientSewerLayout(35,35,17+3*35,17+31*35,17+18*35);
            l.rect(15,2,5,7,FLOOR);l.rect(4,8,27,20,FLOOR);l.rect(15,27,5,6,FLOOR);
            l.pool(8,11,4,5,r,true);l.pool(23,11,4,5,r,false);l.pool(8,20,4,5,r,false);l.pool(23,20,4,5,r,true);
            l.rect(15,8,5,20,WALKWAY);return l;
        }
        RoomGraphAPI g=RoomGraphAPI.make(seed,0);
        AncientSewerLayout l=new AncientSewerLayout(g.w,g.h,g.entry,g.exit,-1);
        int[] types={WALL,FLOOR,WALKWAY,FLOOR,STILL_WATER,WILD_WATER,FLOOR,STILL_SLUDGE,WILD_SLUDGE,FLOOR};
        for(int i=0;i<l.cells.length;i++)l.cells[i]=types[g.cells[i]];
        return l;
    }
}
