package com.shatteredpixel.shatteredpixeldungeon.levels;

import java.util.Arrays;
import java.util.Random;
import java.util.ArrayDeque;

/** Pure city generator. The street grid never depends on awakening a door. */
public final class WalkingCityLayout {
    public static final int WALL=0, STREET=1, PLAZA=2, COURT=3, FLOOR=4, DOOR=5, SEALED=6, WATER=7, GRASS=8, ROOF=9;
    public final int w,h,entry,exit;
    public final int[] cells;
    private WalkingCityLayout(long seed){
        Random random=new Random(seed);
        w=43+random.nextInt(2)*10; h=43+random.nextInt(2)*10;
        cells=new int[w*h]; Arrays.fill(cells,WALL);
        for(int y=1;y<h-1;y++) for(int x=1;x<w-1;x++) cells[x+y*w]=STREET;
        // Ten-cell blocks, with two-cell streets between independent buildings.
        for(int by=3;by+7<h-2;by+=10) for(int bx=3;bx+7<w-2;bx+=10){
            int bw=5+random.nextInt(4), bh=5+random.nextInt(4);
            if((bx!=3||by!=3)&&random.nextInt(4)==0){
                for(int y=by;y<by+bh;y++) for(int x=bx;x<bx+bw;x++) cells[x+y*w]=(bx/10+by/10)%2==0?PLAZA:COURT;
                continue;
            }
            for(int y=by;y<by+bh;y++) for(int x=bx;x<bx+bw;x++){
                boolean edge=x==bx||x==bx+bw-1||y==by||y==by+bh-1;
                cells[x+y*w]=edge?WALL:FLOOR;
            }
            int door=bx+1+random.nextInt(bw-2);
            cells[door+by*w]=DOOR;
            cells[bx+1+random.nextInt(bw-2)+(by+bh-1)*w]=random.nextBoolean()?SEALED:DOOR;
            int center=bx+bw/2+(by+bh/2)*w;
            cells[center]=random.nextBoolean()?WATER:GRASS;
            // No paving or courtyard tiles inside houses.
        }
        entry=1+w; exit=(w-2)+(h-2)*w;
        // Guaranteed examples without compromising connectivity (first block is normally a building).
        boolean sealed=false; for(int c:cells) if(c==SEALED) sealed=true;
        if(!sealed) for(int p=0;p<cells.length;p++) if(cells[p]==DOOR && p/w%10!=3){cells[p]=SEALED;break;}
    }
    public static WalkingCityLayout make(long seed){return new WalkingCityLayout(seed);}
    public boolean[] reachable(){
        boolean[] seen=new boolean[cells.length]; ArrayDeque<Integer> queue=new ArrayDeque<>();
        seen[entry]=true; queue.add(entry);
        while(!queue.isEmpty()){
            int p=queue.remove();
            for(int n:new int[]{p-1,p+1,p-w,p+w}) if(n>=0&&n<cells.length&&!seen[n]&&cells[n]!=WALL&&cells[n]!=ROOF&&cells[n]!=SEALED){seen[n]=true;queue.add(n);}
        }
        return seen;
    }
}
