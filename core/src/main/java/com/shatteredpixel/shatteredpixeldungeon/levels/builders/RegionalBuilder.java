// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.levels.builders;

import java.util.*;
import java.util.function.IntUnaryOperator;

/** Pure geometry generator for non-RegularLevel regions. Randomness is injected by the
 * level's seeded RNG; no Dungeon, graphics, actor or terrain state is accessed here. */
public final class RegionalBuilder {
    public enum Profile {
        ALIEN(65,65,5,9,9,20,3,8), SAUCER(59,59,6,9,8,16,3,8),
        TEARS(49,49,7,10,7,13,3,3), GARDEN(49,49,7,10,7,13,2,3), RESIN(45,41,6,6,7,12,2,3);
        final int w,h,minCount,maxCount,minRoom,maxRoom,corridor,margin;
        Profile(int w,int h,int a,int b,int c,int d,int e,int f){this.w=w;this.h=h;minCount=a;maxCount=b;minRoom=c;maxRoom=d;corridor=e;margin=f;}
    }
    /** Inclusive rectangular bounds. */
    public static final class Chamber {
        public final int x,y,w,h;
        public Chamber(int x,int y,int w,int h){this.x=x;this.y=y;this.w=w;this.h=h;}
        public int cx(){return x+w/2;} public int cy(){return y+h/2;}
        public int center(int width){return cx()+cy()*width;}
    }
    public static final class Layout {
        public final int width,height;
        public final boolean[] open;
        private final boolean[] reserved;
        public final ArrayList<Chamber> rooms=new ArrayList<>();
        public int entry,exit;
        public boolean spiral;
        // Structural doors and annexes are planned before the game painter runs.
        public final ArrayList<Integer> doors=new ArrayList<>();
        public final ArrayList<Annex> required=new ArrayList<>();
        public final Set<Integer> approaches=new HashSet<>();
        public final Set<Integer> cover=new HashSet<>();
        public final Set<Integer> gardenPools=new HashSet<>(), gardenHedges=new HashSet<>(), gardenPaths=new HashSet<>();
        public final ArrayList<Integer> supplyCells=new ArrayList<>();
        public boolean protectedCell(int c){return reserved[c]||approaches.contains(c)||doors.contains(c)||c==entry||c==exit;}
        public boolean close(int c){
            if(!open[c]||protectedCell(c))return false;
            open[c]=false;if(connected()){cover.add(c);return true;}open[c]=true;return false;
        }
        public Layout(int w,int h){width=w;height=h;open=new boolean[w*h];reserved=new boolean[w*h];}
        public int cell(int x,int y){return x+y*width;}
        public void carve(int x,int y){if(x>0&&y>0&&x<width-1&&y<height-1)open[cell(x,y)]=true;}
        public void fill(Chamber c){for(int y=c.y;y<c.y+c.h;y++)for(int x=c.x;x<c.x+c.w;x++)carve(x,y);}
        /** Orthogonal connection with a constant width and no holes at the elbow. */
        public void line(int x,int y,int xx,int yy,int width){
            if(x!=xx&&y!=yy)throw new IllegalArgumentException("diagonal segment");
            for(int j=Math.min(y,yy);j<=Math.max(y,yy);j++)for(int i=Math.min(x,xx);i<=Math.max(x,xx);i++)
                for(int dy=-(width-1)/2;dy<=width/2;dy++)for(int dx=-(width-1)/2;dx<=width/2;dx++)carve(i+dx,j+dy);
        }
        public int[] distances(int from){
            int[] d=new int[open.length];Arrays.fill(d,-1);int[] queue=new int[open.length];int head=0,tail=0;
            if(from<0||from>=open.length||!open[from])return d;
            d[from]=0;queue[tail++]=from;
            while(head<tail){int c=queue[head++];for(int n:new int[]{c-1,c+1,c-width,c+width})if(n>=0&&n<open.length&&open[n]&&d[n]<0){d[n]=d[c]+1;queue[tail++]=n;}}
            return d;
        }
        public void reserveCell(int c){reserved[c]=true;}
        public boolean connected(){int[] d=distances(entry);if(exit<0||d[exit]<0)return false;for(int i=0;i<open.length;i++)if(open[i]&&d[i]<0)return false;return true;}
        /** Locate an optional dead-end annex. The interior and all four walls must
         * be untouched, and the door must border a previously accessible tile. */
        public Annex annex(int size,IntUnaryOperator rng){
            ArrayList<Annex> candidates=new ArrayList<>();
            for(int y=2;y+size<height-1;y++)for(int x=2;x+size<width-1;x++){
                boolean clear=true;for(int j=y;j<y+size&&clear;j++)for(int i=x;i<x+size;i++)if(open[cell(i,j)]||reserved[cell(i,j)]){clear=false;break;}
                if(!clear)continue;
                int m=size/2;
                int[][] doors={{x+m,y,x+m,y-1},{x+m,y+size-1,x+m,y+size},{x,y+m,x-1,y+m},{x+size-1,y+m,x+size,y+m}};
                for(int[] a:doors)if(open[cell(a[2],a[3])]&&!this.doors.contains(cell(a[2],a[3])))candidates.add(new Annex(new Chamber(x,y,size,size),cell(a[0],a[1]),cell(a[2],a[3])));
            }
            if(candidates.isEmpty())return null;
            Annex a=candidates.get(rng.applyAsInt(candidates.size()));
            // Reserve the full shell, not just the floor, against subsequent annexes.
            for(int y=a.bounds.y;y<a.bounds.y+size;y++)for(int x=a.bounds.x;x<a.bounds.x+size;x++)reserved[cell(x,y)]=true;
            approaches.add(a.approach);return a;
        }
    }
    public static final class Annex {public final Chamber bounds;public final int door,approach;Annex(Chamber b,int d,int a){bounds=b;door=d;approach=a;}}
    private RegionalBuilder(){}
    static int between(IntUnaryOperator r,int a,int b){return a+r.applyAsInt(b-a+1);}
    public static Layout build(Profile p,IntUnaryOperator r){
        Layout l=new Layout(p.w,p.h);ArrayList<Chamber> leaves=new ArrayList<>();
        leaves.add(new Chamber(p.margin,p.margin,p.w-2*p.margin,p.h-2*p.margin));
        int target=between(r,p.minCount,p.maxCount),min=p.minRoom+2;
        while(leaves.size()<target){
            ArrayList<Chamber> choices=new ArrayList<>();for(Chamber c:leaves)if(c.w>=2*min||c.h>=2*min)choices.add(c);
            if(choices.isEmpty())break;
            // Prefer larger splittable leaves, but vary which axis and split position.
            choices.sort((a,b)->Integer.compare(b.w*b.h,a.w*a.h));Chamber c=choices.get(r.applyAsInt(Math.min(2,choices.size())));leaves.remove(c);
            boolean vertical=c.w>=2*min&&(c.h<2*min||r.applyAsInt(2)==0);
            if(vertical){int n=between(r,min,c.w-min);leaves.add(new Chamber(c.x,c.y,n,c.h));leaves.add(new Chamber(c.x+n,c.y,c.w-n,c.h));}
            else{int n=between(r,min,c.h-min);leaves.add(new Chamber(c.x,c.y,c.w,n));leaves.add(new Chamber(c.x,c.y+n,c.w,c.h-n));}
        }
        for(Chamber c:leaves){int w=between(r,p.minRoom,Math.min(p.maxRoom,c.w-2)),h=between(r,p.minRoom,Math.min(p.maxRoom,c.h-2));
            Chamber room=new Chamber(c.x+between(r,1,c.w-w-1),c.y+between(r,1,c.h-h-1),w,h);l.rooms.add(room);l.fill(room);}
        // Prim's spanning tree: every chamber is connected; one extra edge gives alternate routes.
        HashSet<Long> tree=new HashSet<>();
        ArrayList<Chamber> done=new ArrayList<>(),remaining=new ArrayList<>(l.rooms);done.add(remaining.remove(r.applyAsInt(remaining.size())));
        while(!remaining.isEmpty()){Chamber a=null,b=null;int best=Integer.MAX_VALUE;
            for(Chamber x:done)for(Chamber y:remaining){int d=Math.abs(x.cx()-y.cx())+Math.abs(x.cy()-y.cy());if(d<best){best=d;a=x;b=y;}}
            connect(l,a,b,p.corridor,r);tree.add(edge(l,a,b));done.add(b);remaining.remove(b);}
        // Prefer two short non-tree edges; avoid the previous self-loop and duplicate-edge cases.
        ArrayList<Chamber[]> extra=new ArrayList<>();
        for(int i=0;i<l.rooms.size();i++)for(int j=i+1;j<l.rooms.size();j++){
            Chamber a=l.rooms.get(i),b=l.rooms.get(j);if(!tree.contains(edge(l,a,b)))extra.add(new Chamber[]{a,b});
        }
        extra.sort(Comparator.comparingInt(ab->Math.abs(ab[0].cx()-ab[1].cx())+Math.abs(ab[0].cy()-ab[1].cy())));
        for(int i=0;i<2&&!extra.isEmpty();i++){Chamber[] ab=extra.remove(r.applyAsInt(Math.min(4,extra.size())));connect(l,ab[0],ab[1],Math.max(1,p.corridor-1),r);}
        l.entry=l.rooms.get(r.applyAsInt(l.rooms.size())).center(l.width);int[] d=l.distances(l.entry);l.exit=l.entry;
        for(Chamber c:l.rooms){int n=c.center(l.width);if(d[n]>d[l.exit])l.exit=n;}
        if(!l.connected())throw new IllegalStateException("disconnected regional layout");return l;
    }
    private static long edge(Layout l,Chamber a,Chamber b){int x=l.rooms.indexOf(a),y=l.rooms.indexOf(b);return ((long)Math.min(x,y)<<32)|Math.max(x,y);}
    private static void connect(Layout l,Chamber a,Chamber b,int w,IntUnaryOperator r){
        if(r.applyAsInt(2)==0){l.line(a.cx(),a.cy(),b.cx(),a.cy(),w);l.line(b.cx(),a.cy(),b.cx(),b.cy(),w);}
        else{l.line(a.cx(),a.cy(),a.cx(),b.cy(),w);l.line(a.cx(),b.cy(),b.cx(),b.cy(),w);}
    }
}
