package com.shatteredpixel.shatteredpixeldungeon.levels;
import java.util.*;
/** Conservative escape check: a reachable refuge outside the entire fixed hazard footprint. */
public final class FinalHazardRules {
 private FinalHazardRules(){}
 public static boolean escape(int w,int h,int start,int steps,boolean[] walk,int[] danger){
  if(start<0||start>=walk.length)return false;Set<Integer> hot=new HashSet<>();for(int p:danger)hot.add(p);
  Set<Integer> seen=new HashSet<>();ArrayDeque<Integer> q=new ArrayDeque<>();seen.add(start);q.add(start);
  for(int t=0;t<=steps&&!q.isEmpty();t++){int count=q.size();while(count-->0){int p=q.remove();if(!hot.contains(p))return true;if(t==steps)continue;int x=p%w,y=p/w;for(int dy=-1;dy<=1;dy++)for(int dx=-1;dx<=1;dx++){int xx=x+dx,yy=y+dy;if(xx<=0||yy<=0||xx>=w-1||yy>=h-1)continue;int n=xx+yy*w;if(walk[n]&&seen.add(n))q.add(n);}}}return false;
 }
 public static int[] band(int w,int h,int center,int dx,int dy,int length,int radius){LinkedHashSet<Integer> cells=new LinkedHashSet<>();for(int i=0;i<length;i++)for(int j=-radius;j<=radius;j++){int x=center%w+i*dx-j*dy,y=center/w+i*dy+j*dx;if(x>0&&y>0&&x<w-1&&y<h-1)cells.add(x+y*w);}return cells.stream().mapToInt(Integer::intValue).toArray();}
 public static int[] union(int[]... sets){LinkedHashSet<Integer> s=new LinkedHashSet<>();for(int[] a:sets)for(int p:a)s.add(p);return s.stream().mapToInt(Integer::intValue).toArray();}
 public static int[] square(int w,int h,int p,int radius){ArrayList<Integer> a=new ArrayList<>();for(int dy=-radius;dy<=radius;dy++)for(int dx=-radius;dx<=radius;dx++){int x=p%w+dx,y=p/w+dy;if(x>0&&y>0&&x<w-1&&y<h-1)a.add(x+y*w);}return a.stream().mapToInt(Integer::intValue).toArray();}

 /** Four moving whirlwinds with gaps; the announced anchor remains fixed. */
 public static int[] orbit(int w,int h,int center,int turn){
  int radius=Math.max(3,7-turn/2);LinkedHashSet<Integer> out=new LinkedHashSet<>();
  for(int i=0;i<4;i++){double a=(turn*.63+i*Math.PI/2);int x=center%w+(int)Math.round(radius*Math.cos(a)),y=center/w+(int)Math.round(radius*Math.sin(a));if(x>0&&y>0&&x<w-1&&y<h-1)out.add(x+y*w);}
  return out.stream().mapToInt(Integer::intValue).toArray();
 }
 /** 0 = untouched, 1 = shallow, 2 = deep, 3 = buried. */
 public static int sandStage(int w,int h,int cell,int tick){int x=cell%w,y=cell/w,edge=Math.min(Math.min(x,w-1-x),Math.min(y,h-1-y));if(edge==0)return 0;int age=tick-1-(edge-1)*4;return age<0?0:Math.min(3,age+1);}
}
