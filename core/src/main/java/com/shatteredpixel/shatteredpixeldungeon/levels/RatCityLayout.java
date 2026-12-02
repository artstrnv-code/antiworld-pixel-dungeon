// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.levels;
import java.util.*;
/** Engine-independent deterministic layout. Only this class chooses island geometry. */
public final class RatCityLayout {
    public static final int WALL=0, CHASM=1, WOOD=2, STONE=3, SHELF=4;
    public final int width,height,entry,exit,future,boss;
    public final int[] tiles;
    private RatCityLayout(int size,int entry,int exit,int future,int boss){
        width=height=size;tiles=new int[size*size];this.entry=entry;this.exit=exit;this.future=future;this.boss=boss;
        rect(1,1,size-2,size-2,CHASM);
    }
    private int p(int x,int y){return x+y*width;}
    private void rect(int x1,int y1,int x2,int y2,int type){for(int y=y1;y<=y2;y++)for(int x=x1;x<=x2;x++)tiles[p(x,y)]=type;}
    private void bridge(int x1,int y1,int x2,int y2){rect(Math.min(x1,x2),Math.min(y1,y2),Math.max(x1,x2),Math.max(y1,y2),WOOD);}
    private static int root(int[] parents,int p){while(parents[p]!=p)p=parents[p];return p;}
    public static RatCityLayout normal(long seed){
        Random r=new Random(seed);RatCityLayout m=new RatCityLayout(31,5+5*31,25+25*31,-1,-1);
        int[] xs={5,15,25},ys={5,15,25};
        for(int i=0;i<9;i++){
            int x=xs[i%3],y=ys[i/3];
            m.rect(x-2-r.nextInt(2),y-2-r.nextInt(2),x+2+r.nextInt(2),y+2+r.nextInt(2),WOOD);
            if(r.nextInt(4)==0)m.rect(x-1,y-1,x+1,y+1,STONE);
            if(r.nextInt(3)==0)m.tiles[m.p(x-1,y-1)]=SHELF;
        }
        ArrayList<int[]> edges=new ArrayList<>();
        for(int i=0;i<9;i++){if(i%3<2)edges.add(new int[]{i,i+1});if(i/3<2)edges.add(new int[]{i,i+3});}
        Collections.shuffle(edges,r);int[] parents={0,1,2,3,4,5,6,7,8};
        for(int[] e:edges){int p=e[0],q=e[1],a=root(parents,p),b=root(parents,q);
            if(a!=b||r.nextInt(4)==0){parents[a]=b;m.bridge(xs[p%3],ys[p/3],xs[q%3],ys[q/3]);}}
        return m;
    }
    public static RatCityLayout arena(){
        RatCityLayout m=new RatCityLayout(25,12+22*25,22+12*25,12+3*25,12+11*25);
        m.rect(7,7,17,17,WOOD);m.rect(9,1,15,5,WOOD);m.rect(1,9,5,15,WOOD);
        m.rect(19,9,23,15,WOOD);m.rect(9,19,15,23,WOOD);
        m.bridge(12,5,12,7);m.bridge(5,12,7,12);m.bridge(17,12,19,12);m.bridge(12,17,12,19);
        for(int x:new int[]{8,16})for(int y:new int[]{8,16}){m.tiles[m.p(x,y)]=WALL;m.tiles[m.p(x+1,y)]=STONE;}
        return m;
    }
    public boolean walkable(int cell){return tiles[cell]==WOOD||tiles[cell]==STONE;}
}
