package com.shatteredpixel.shatteredpixeldungeon.levels;
import java.util.*;
/** Pure grid ray tracer. Angles are measured clockwise from east; mirror normals are oriented lines. */
public final class GnomeOpticsRules {
 private GnomeOpticsRules() {}
 public static final int NONE=0, MIRROR=1, PRISM=2;
 public static double angle(int from,int to,int w){return Math.toDegrees(Math.atan2(to/w-from/w,to%w-from%w));}
 public static double norm(double a){return ((a%360)+360)%360;}
 public static double reflect(double incoming,double normal,boolean disintegrate){
  // Select the normal on the incident side, then reflect away from it.
  double n=norm(normal), back=norm(incoming+180), delta=((back-n+540)%360)-180;
  if(Math.abs(delta)>90){n=norm(n+180);delta=((back-n+540)%360)-180;}
  return norm(n-delta/(disintegrate?2:1));
 }
 /** Normal bisects the direction toward the emitter and desired outgoing ray. */
 public static double aimNormal(double incoming,double outgoing){double back=norm(incoming+180);double delta=((norm(outgoing)-back+540)%360)-180;return norm(back+delta/2);}
 public static double[] split(double a,boolean d){double half=d?45:15;return new double[]{norm(a-half),norm(a+half)};}
 public static boolean phaseTwo(int hp,int ht){return (long)hp*5<= (long)ht*2;}
 public static final class Segment {public final int from,to; Segment(int f,int t){from=f;to=t;}}
 public static final class Trace {public final List<Segment> segments=new ArrayList<>();public final Set<Integer> hits=new LinkedHashSet<>();public final Set<Integer> indirectHits=new LinkedHashSet<>();public final Set<Integer> cells=new LinkedHashSet<>();}
 private static final class Ray {int cell; double angle;int bounces;Ray(int c,double a){this(c,a,0);}Ray(int c,double a,int n){cell=c;angle=a;bounces=n;}}
 /** DDA grid traversal with bounded optical loops, no approximation to eight directions. */
 public static Trace trace(int w,int h,int origin,double angle,boolean dis,boolean[] solid,int[] optics,double[] normals,boolean[] occupied){
  Trace out=new Trace();ArrayDeque<Ray> pending=new ArrayDeque<>();pending.add(new Ray(origin,angle));Set<String> visited=new HashSet<>();int budget= Math.min(12000,w*h*12);
  while(!pending.isEmpty()&&budget>0){Ray ray=pending.removeFirst();String key=ray.cell+":"+Math.round(norm(ray.angle)*100);if(!visited.add(key))continue;
   double rad=Math.toRadians(ray.angle),dx=Math.cos(rad),dy=Math.sin(rad);int sx=dx>1e-9?1:dx< -1e-9?-1:0,sy=dy>1e-9?1:dy< -1e-9?-1:0;
   double tx=sx==0?Double.POSITIVE_INFINITY:.5/Math.abs(dx),ty=sy==0?Double.POSITIVE_INFINITY:.5/Math.abs(dy), ix=sx==0?Double.POSITIVE_INFINITY:1/Math.abs(dx),iy=sy==0?Double.POSITIVE_INFINITY:1/Math.abs(dy);
   int x=ray.cell%w,y=ray.cell/w,last=ray.cell;
   while(budget-->0){if(Math.abs(tx-ty)<1e-8){x+=sx;y+=sy;tx+=ix;ty+=iy;}else if(tx<ty){x+=sx;tx+=ix;}else{y+=sy;ty+=iy;}
    if(x<0||y<0||x>=w||y>=h)break;int p=x+y*w;out.cells.add(p);last=p;
    if(optics[p]!=NONE){if(optics[p]==MIRROR)pending.add(new Ray(p,reflect(ray.angle,normals[p],dis),ray.bounces+1));else for(double a:split(ray.angle,dis))pending.add(new Ray(p,a,ray.bounces+1));break;}
    if(solid[p])break;
    if(occupied[p]){out.hits.add(p);if(ray.bounces>0)out.indirectHits.add(p);if(!dis)break;}
   }
   if(last!=ray.cell)out.segments.add(new Segment(ray.cell,last));
  }return out;
 }
 /** Placement may not disconnect entry/exit or any currently reachable combatant. */
 public static boolean connected(int w,int h,boolean[] blocked,int start,int end){
  if(start<0||end<0||start>=blocked.length||end>=blocked.length||blocked[start]||blocked[end])return false;
  boolean[] seen=new boolean[blocked.length];ArrayDeque<Integer> q=new ArrayDeque<>();q.add(start);seen[start]=true;
  while(!q.isEmpty()){int p=q.removeFirst();if(p==end)return true;for(int dy=-1;dy<=1;dy++)for(int dx=-1;dx<=1;dx++){if(dx==0&&dy==0)continue;int x=p%w+dx,y=p/w+dy;if(x<0||x>=w||y<0||y>=h)continue;int n=x+y*w;if(!blocked[n]&&!seen[n]){seen[n]=true;q.add(n);}}}return false;
 }
 /** All free cells must remain accessible from the entry. */
 public static boolean allConnected(int w,int h,boolean[] blocked,int start){
  if(start<0||start>=blocked.length||blocked[start])return false;boolean[] seen=new boolean[blocked.length];ArrayDeque<Integer> q=new ArrayDeque<>();q.add(start);seen[start]=true;
  while(!q.isEmpty()){int p=q.removeFirst();for(int dy=-1;dy<=1;dy++)for(int dx=-1;dx<=1;dx++){int x=p%w+dx,y=p/w+dy;if(x<0||x>=w||y<0||y>=h)continue;int n=x+y*w;if(!blocked[n]&&!seen[n]){seen[n]=true;q.add(n);}}}for(int p=0;p<blocked.length;p++)if(!blocked[p]&&!seen[p])return false;return true;
 }
}
