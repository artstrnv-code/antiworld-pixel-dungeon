// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.levels;
import java.util.Arrays;
import java.util.Random;
/** Pure connected geometry. No actor, save or rendering dependencies. */
public final class BonusLayout {
    public static final int WIDTH=45,HEIGHT=37, WALL=0,FLOOR=1,SLUDGE=2,BRIDGE=3;
    public static final int ENTRY=4+4*WIDTH, EXIT=41+30*WIDTH;
    private final int[] cells=new int[WIDTH*HEIGHT], rooms=new int[WIDTH*HEIGHT];
    private int roomId;
    private BonusLayout(){}
    private void set(int x,int y,int t){if(x>0&&y>0&&x<WIDTH-1&&y<HEIGHT-1)cells[x+y*WIDTH]=t;}
    private void rect(int x,int y,int w,int h){for(int yy=y;yy<y+h;yy++)for(int xx=x;xx<x+w;xx++){set(xx,yy,FLOOR);if(xx>0&&yy>0&&xx<WIDTH-1&&yy<HEIGHT-1)rooms[xx+yy*WIDTH]=roomId;}}
    private void connect(int x,int y,int xx,int yy){while(x!=xx){set(x,y,FLOOR);x+=Integer.signum(xx-x);}while(y!=yy){set(x,y,FLOOR);y+=Integer.signum(yy-y);}set(x,y,FLOOR);}
    public static final class Result { public final int[] cells,rooms; private Result(int[] c,int[] r){cells=c;rooms=r;} }
    public static int[] create(boolean flesh,long seed){return layout(flesh,seed).cells;}
    public static Result layout(boolean flesh,long seed){
        BonusLayout l=new BonusLayout();Random rng=new Random(seed);
        if(!flesh){
            for(int row=0;row<3;row++)for(int col=0;col<3;col++){
                int x=2+14*col,y=2+11*row;l.roomId++;l.rect(x,y,12,9);
                for(int yy=y+2;yy<y+7;yy++)for(int xx=x+3;xx<x+9;xx++)l.set(xx,yy,yy==y+4?BRIDGE:SLUDGE);
                if(col>0)l.connect(x-3,y+1,x+1,y+1);
                if(row>0)l.connect(x+1,y-3,x+1,y+1);
            }
        }else{
            int px=4,py=4;
            for(int row=0;row<3;row++)for(int step=0;step<4;step++){
                int col=row%2==0?step:3-step;
                int x=2+10*col+rng.nextInt(3),y=2+11*row+rng.nextInt(3);
                int w=8+rng.nextInt(4),h=7+rng.nextInt(4);l.roomId++;
                l.rect(x+1,y,w-2,h);l.rect(x,y+1,w,h-2);
                int cx=x+w/2,cy=y+h/2;l.connect(px,py,cx,cy);px=cx;py=cy;
            }
            l.connect(px,py,41,30);
        }
        l.cells[ENTRY]=FLOOR;l.cells[EXIT]=FLOOR;return new Result(l.cells,l.rooms);
    }
}
