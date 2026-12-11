package com.shatteredpixel.shatteredpixeldungeon.levels;
import java.util.*;
/** Scatter non-overlapping islands; narrow paths connect a tree plus extra edges. */
public final class SkyIslandGraphAPI {
 public static final int VOID=0,LAND=1,CLOUD=2,AIR=3,LILY=4,SPENT=5;
 public final int w=65,h=65,entry,exit;public final int[] cells=new int[w*h];
 public SkyIslandGraphAPI(long seed){Random r=new Random(seed);ArrayList<Integer> centers=new ArrayList<>();
  int desired=7+r.nextInt(5);for(int i=0;i<2500&&centers.size()<desired;i++){int x=7+r.nextInt(w-14),y=7+r.nextInt(h-14),p=x+y*w;boolean ok=true;for(int c:centers)if(Math.hypot(x-c%w,y-c/w)<13)ok=false;if(ok)centers.add(p);}
  centers.sort(Comparator.comparingInt(p->p/w+p%w));entry=centers.get(0);exit=centers.get(centers.size()-1);
  for(int c:centers){int rx=3+r.nextInt(4),ry=3+r.nextInt(4);for(int dy=-ry;dy<=ry;dy++)for(int dx=-rx;dx<=rx;dx++)if(dx*dx/(double)(rx*rx)+dy*dy/(double)(ry*ry)<1.0+r.nextDouble()*.2)cells[c+dx+dy*w]=LAND;cells[c+1]=AIR;cells[c-1]=LILY;}
  for(int i=1;i<centers.size();i++){int c=centers.get(i),best=0;double d=Double.MAX_VALUE;for(int j=0;j<i;j++){int p=centers.get(j);double n=Math.hypot(c%w-p%w,c/w-p/w);if(n<d){d=n;best=j;}}bridge(c,centers.get(best),r);if(i>1&&r.nextBoolean())bridge(c,centers.get(r.nextInt(i)),r);}
  cells[entry]=LAND;cells[exit]=LAND;
 }
 private void bridge(int a,int b,Random r){int x=a%w,y=a/w,tx=b%w,ty=b/w;while(x!=tx||y!=ty){if(x!=tx&&(y==ty||r.nextBoolean()))x+=Integer.signum(tx-x);else y+=Integer.signum(ty-y);int p=x+y*w;if(cells[p]==VOID)cells[p]=CLOUD;}}
 /** Runtime collapse intentionally ignores graph connectivity; terrain IDs are supplied by the adapter. */
 public static int collapse(int tile,int cloud,int empty){return tile==cloud?empty:tile;}
 public static boolean reachable(int w,int h,int from,int to,boolean[] walk){if(from<0||to<0||from>=walk.length||to>=walk.length||!walk[from]||!walk[to])return false;
  boolean[] seen=new boolean[walk.length];int[] q=new int[walk.length];int head=0,tail=0;q[tail++]=from;seen[from]=true;
  while(head<tail){int p=q[head++];if(p==to)return true;int x=p%w,y=p/w;for(int dy=-1;dy<=1;dy++)for(int dx=-1;dx<=1;dx++){int xx=x+dx,yy=y+dy;if(xx<0||yy<0||xx>=w||yy>=h)continue;int n=xx+yy*w;if(walk[n]&&!seen[n]){seen[n]=true;q[tail++]=n;}}}return false;
 }
}
