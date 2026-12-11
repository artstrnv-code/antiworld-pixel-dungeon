package com.shatteredpixel.shatteredpixeldungeon.levels;
import java.util.*;
/** Seeded BSP room graph. Each sibling link crosses its partition exactly once. */
public final class RoomGraphAPI {
 public static final int WALL=0,FLOOR=1,PASSAGE=2,MAGMA=3,WATER=4,WILD_WATER=5,GRASS=6,SLUDGE=7,WILD_SLUDGE=8,DOOR=9;
 public final int w,h;public final int[] cells;public final List<Integer> rooms=new ArrayList<>();public final List<int[]> edges=new ArrayList<>();public int entry,exit;
 private final Random r;private final int kind;private final boolean eulerLayout;private final int[] roomOwner;
 private RoomGraphAPI(int w,int h,long seed,int kind){this.w=w;this.h=h;this.kind=kind;r=new Random(seed);eulerLayout=kind==2&&Math.floorMod(seed,3)==0;cells=new int[w*h];roomOwner=new int[w*h];Arrays.fill(roomOwner,-1);}
 public static RoomGraphAPI make(long seed,int kind){Random sizes=new Random(seed);RoomGraphAPI g=new RoomGraphAPI(43+sizes.nextInt(15),39+sizes.nextInt(15),seed,kind);g.split(1,1,g.w-2,g.h-2,0);g.entry=g.rooms.get(0);g.exit=g.rooms.get(g.rooms.size()-1);if(!g.eulerLayout)g.addLoops();g.decorate();return g;}
 private void put(int x,int y,int v){if(x>0&&y>0&&x<w-1&&y<h-1)cells[x+y*w]=v;}
 private int split(int x,int y,int a,int b,int depth){
  boolean vertical=a>=b;if(a>=24&&b>=24)vertical=r.nextBoolean();else if(a<24)vertical=false;else if(b<24)vertical=true;
  if(depth<5&&(a>=24||b>=24)&&(depth<3||r.nextInt(4)!=0)){
   if(vertical){int cut=11+r.nextInt(a-21);int left=split(x,y,cut,b,depth+1),last=rooms.size()-1;int right=split(x+cut,y,a-cut,b,depth+1);link(eulerLayout?rooms.get(last):left,eulerLayout?rooms.get(last+1):right,true,x+cut);return r.nextBoolean()?left:right;}
   else {int cut=11+r.nextInt(b-21);int top=split(x,y,a,cut,depth+1),last=rooms.size()-1;int bottom=split(x,y+cut,a,b-cut,depth+1);link(eulerLayout?rooms.get(last):top,eulerLayout?rooms.get(last+1):bottom,false,y+cut);return r.nextBoolean()?top:bottom;}
  }
  int x0=x+1+r.nextInt(2),y0=y+1+r.nextInt(2),x1=x+a-2-r.nextInt(2),y1=y+b-2-r.nextInt(2);
  for(int yy=y0;yy<=y1;yy++)for(int xx=x0;xx<=x1;xx++)put(xx,yy,FLOOR);
  int center=(x0+x1)/2+((y0+y1)/2)*w;rooms.add(center);for(int yy=y0;yy<=y1;yy++)for(int xx=x0;xx<=x1;xx++)roomOwner[xx+yy*w]=center;return center;
 }
 private void line(int x,int y,int x2,int y2){int dx=Integer.signum(x2-x),dy=Integer.signum(y2-y);while(true){for(int z=0;z<(kind==0?3:1);z++){int shift=kind==0?z-1:0;int xx=x+(dx==0?shift:0),yy=y+(dy==0?shift:0);if(xx>0&&yy>0&&xx<w-1&&yy<h-1&&cells[xx+yy*w]==WALL)put(xx,yy,PASSAGE);}if(x==x2&&y==y2)break;x+=dx;y+=dy;}}
 private void link(int u,int v,boolean vertical,int cut){int ux=u%w,uy=u/w,vx=v%w,vy=v/w;
  if(vertical){line(ux,uy,cut-2,uy);line(cut-2,uy,cut-2,vy);line(cut-2,vy,vx,vy);}
  else {line(ux,uy,ux,cut-2);line(ux,cut-2,vx,cut-2);line(vx,cut-2,vx,vy);}
  int gate=vertical?cut+vy*w:vx+cut*w;edges.add(new int[]{u,v,gate});
 }
 /** Add a few independent wall-cutting connections, preserving the optional branch topology. */
 private void addLoops(){
  ArrayList<int[]> candidates=new ArrayList<>();
  for(int y=2;y<h-2;y++)for(int x=2;x<w-2;x++){
   int p=x+y*w;if(roomOwner[p]<0)continue;
   for(int d:new int[]{1,w}){int q=p+d;if(cells[q]!=WALL)continue;int n=0;while(q>0&&q<cells.length&&cells[q]==WALL&&n<8){q+=d;n++;}
    if(n<2||n>=8||q>=cells.length||roomOwner[q]<0||roomOwner[p]==roomOwner[q])continue;
    if(d==1&&p/w!=q/w)continue;
    boolean clear=true;int side=d==1?w:1;for(int c=p+d;c!=q;c+=d)if(cells[c]!=WALL||cells[c-side]!=WALL||cells[c+side]!=WALL){clear=false;break;}
    if(clear)candidates.add(new int[]{p,q,d});
   }
  }
  Collections.shuffle(candidates,r);int budget=kind==0?2:1;
  for(int[] c:candidates){if(budget==0)break;int p=c[0],q=c[1],d=c[2];boolean ok=true;for(int k=p+d;k!=q;k+=d)if(cells[k]!=WALL)ok=false;if(!ok)continue;
   int u=roomOwner[p],v=roomOwner[q];boolean duplicate=false;for(int[] e:edges)if(e[0]==u&&e[1]==v||e[0]==v&&e[1]==u)duplicate=true;if(duplicate)continue;
   for(int k=p+d;k!=q;k+=d)cells[k]=PASSAGE;edges.add(new int[]{u,v,p+((q-p)/d/2)*d});budget--;
  }
 }
 /** Euler trail criterion for the abstract room graph. Physical routes remain independently validated. */
 public boolean hasEulerTrail(){Map<Integer,Integer> degree=new HashMap<>();for(int[] e:edges){degree.merge(e[0],1,Integer::sum);degree.merge(e[1],1,Integer::sum);}int odd=0;for(int d:degree.values())if((d&1)==1)odd++;return odd==0||odd==2;}
 private void decorate(){
  if(kind==2){for(int[] edge:edges){int p=edge[2];if(cells[p]==PASSAGE&&r.nextInt(5)!=0){cells[p]=MAGMA;int[] adjacent={p-1,p+1,p-w,p+w};for(int q:adjacent)if(q>0&&q<cells.length&&cells[q]==PASSAGE)cells[q]=MAGMA;}}}
  if(kind==1){for(int[] edge:edges)if(cells[edge[2]]==PASSAGE&&r.nextBoolean())cells[edge[2]]=DOOR;}
  // Correlated, irregular pools made by bounded random walks inside rooms, not rectangles.
  for(int center:rooms){int p=center;int liquid=kind==0&&(center==rooms.get(1)||center!=rooms.get(0)&&r.nextBoolean())?SLUDGE:WATER;
   if(kind==2&&r.nextBoolean())liquid=MAGMA;else if(kind!=0&&r.nextBoolean())liquid=GRASS;
   int count=8+r.nextInt(kind==0?35:16);for(int n=0;n<count;n++){int nx=p%w+r.nextInt(3)-1,ny=p/w+r.nextInt(3)-1;if(nx<=1||ny<=1||nx>=w-2||ny>=h-2)continue;int q=nx+ny*w;if(cells[q]!=FLOOR&&cells[q]!=liquid){p=center;continue;}p=q;
    boolean near=false;for(int d:new int[]{1,-1,w,-w})if(cells[p+d]==PASSAGE||cells[p+d]==DOOR)near=true;
    if(!near&&p!=entry&&p!=exit&&!rooms.contains(p))cells[p]=liquid==WATER&&r.nextInt(6)==0?WILD_WATER:liquid==SLUDGE&&r.nextInt(6)==0?WILD_SLUDGE:liquid;
   }
  }cells[entry]=cells[exit]=FLOOR;
 }
 // Used by tests and generation diagnostics: ordinary traversal versus spent magma crossings.
 public boolean reachable(int from,int to,boolean spent){return reachable(from,to,spent,-1);}
 public boolean reachable(int from,int to,boolean spent,int blocked){return reachableCells(from,spent,blocked)[to];}
 public boolean[] reachableCells(int from,boolean spent,int blocked){boolean[] seen=new boolean[cells.length];if(from==blocked||cells[from]==WALL||(spent&&cells[from]==MAGMA))return seen;ArrayDeque<Integer> q=new ArrayDeque<>();q.add(from);seen[from]=true;while(!q.isEmpty()){int p=q.remove();for(int dy=-1;dy<=1;dy++)for(int dx=-1;dx<=1;dx++){int xx=p%w+dx,yy=p/w+dy;if(xx<=0||yy<=0||xx>=w-1||yy>=h-1)continue;int n=xx+yy*w;if(n==blocked||seen[n]||cells[n]==WALL||(spent&&cells[n]==MAGMA))continue;seen[n]=true;q.add(n);}}return seen;}
}
