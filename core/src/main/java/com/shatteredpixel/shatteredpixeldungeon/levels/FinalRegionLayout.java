package com.shatteredpixel.shatteredpixeldungeon.levels;
import java.util.*;
/** Pure, seeded large map generation; terrain codes deliberately independent of the game. */
public final class FinalRegionLayout {
 public static final int WALL=0,SAND=1,DUNE=2,MIRAGE=3,FLOOR=4,DRIFT=5;
 public final int w,h,entry,exit;public final int[] cells,exits,chambers;
 public FinalRegionLayout(long seed,boolean crypt){
  w=h=400;cells=new int[w*h];Random r=new Random(seed);int start,end;ArrayList<Integer> rooms=new ArrayList<>();
  if(!crypt){
   for(int y=1;y<h-1;y++)for(int x=1;x<w-1;x++)cells[x+y*w]=SAND;
   // Curved elongated dune chains separated by broad empty expanses.
   for(int i=0;i<135;i++){int cx=10+r.nextInt(w-20),cy=10+r.nextInt(h-20),length=10+r.nextInt(32);double angle=r.nextDouble()*Math.PI;
    for(int t=-length;t<=length;t++){int x=cx+(int)Math.round(t*Math.cos(angle)),y=cy+(int)Math.round(t*Math.sin(angle)+3*Math.sin(t*.14));for(int b=-2;b<=2;b++){int xx=x+(int)Math.round(-b*Math.sin(angle)),yy=y+(int)Math.round(b*Math.cos(angle));if(xx>1&&yy>1&&xx<w-2&&yy<h-2)cells[xx+yy*w]=DUNE;}}}
   for(int i=0;i<75;i++){int p=1+r.nextInt(cells.length-2);if(cells[p]==SAND)cells[p]=MIRAGE;}
   start=(15+r.nextInt(35))+(15+r.nextInt(35))*w;end=(w-50+r.nextInt(35))+(h-50+r.nextInt(35))*w;
  }else{
   // A randomized depth-first spanning maze, then cross-links, chambers and sand.
   int n=199,total=n*n;boolean[] seen=new boolean[total];int[] stack=new int[total];int top=0;stack[top++]=0;seen[0]=true;cells[1+w]=FLOOR;
   while(top>0){int a=stack[top-1],x=a%n,y=a/n;int[] options=new int[4];int k=0;if(x>0&&!seen[a-1])options[k++]=a-1;if(x<n-1&&!seen[a+1])options[k++]=a+1;if(y>0&&!seen[a-n])options[k++]=a-n;if(y<n-1&&!seen[a+n])options[k++]=a+n;
    if(k==0){top--;continue;}int b=options[r.nextInt(k)];seen[b]=true;stack[top++]=b;int pa=1+2*x+(1+2*y)*w,pb=1+2*(b%n)+(1+2*(b/n))*w;cells[pb]=cells[(pa+pb)/2]=FLOOR;}
   for(int i=0;i<6500;i++){int x=2+r.nextInt(w-4),y=2+r.nextInt(h-4),p=x+y*w;if(cells[p]==WALL&&((cells[p-1]==FLOOR&&cells[p+1]==FLOOR)||(cells[p-w]==FLOOR&&cells[p+w]==FLOOR)))cells[p]=FLOOR;}
   for(int i=0;i<500;i++){int cx=6+r.nextInt(w-12),cy=6+r.nextInt(h-12),rx=2+r.nextInt(4),ry=2+r.nextInt(4);rooms.add(cx+cy*w);for(int y=cy-ry;y<=cy+ry;y++)for(int x=cx-rx;x<=cx+rx;x++)cells[x+y*w]=FLOOR;}
   // Widen only local stretches, leaving the bulk of the maze narrow.
   for(int i=0;i<300;i++){int x=6+r.nextInt(w-12),y=6+r.nextInt(h-12);boolean horizontal=r.nextBoolean();int width=2+r.nextInt(3),len=4+r.nextInt(9);for(int t=0;t<len;t++)for(int b=0;b<width;b++){int xx=x+(horizontal?t:b),yy=y+(horizontal?b:t);if(xx<w-1&&yy<h-1)cells[xx+yy*w]=FLOOR;}}
   for(int p=0;p<cells.length;p++)if(cells[p]==FLOOR&&r.nextInt(7)==0)cells[p]=DRIFT;
   start=1+w;end=397+397*w;
  }
  entry=start;exit=end;cells[start]=cells[end]=crypt?FLOOR:SAND;
  chambers=rooms.stream().mapToInt(Integer::intValue).distinct().toArray();
  // All stairs target the same next-floor arrival; spread them over the far quadrants.
  ArrayList<Integer> stairs=new ArrayList<>();stairs.add(end);int[][] centers={{310,90},{90,310},{210,210}};
  int count=2+r.nextInt(2);for(int i=0;i<count;i++){int cx=centers[i][0]+r.nextInt(41)-20,cy=centers[i][1]+r.nextInt(41)-20;int best=-1,dist=Integer.MAX_VALUE;for(int y=cy-15;y<=cy+15;y++)for(int x=cx-15;x<=cx+15;x++){int q=x+y*w,d=(x-cx)*(x-cx)+(y-cy)*(y-cy);if((cells[q]==(crypt?FLOOR:SAND)||crypt&&cells[q]==DRIFT)&&d<dist){best=q;dist=d;}}if(best<0){best= cx+cy*w;if(crypt&&cells[best]==WALL){int x=cx|1,y=cy|1;best=x+y*w;}}stairs.add(best);cells[best]=crypt?FLOOR:SAND;}
  exits=stairs.stream().mapToInt(Integer::intValue).toArray();
 }
 /** Palace geometry. Codes: 0 void, 1 hall, 2 cloud, 3 wall. */
 public static int[] betrayerArena(){int n=49;int[] a=new int[n*n];int[][] halls={{17,2,31,13},{13,17,35,32},{2,17,10,32},{38,17,46,32},{17,36,31,46}};
  for(int[] r:halls)for(int y=r[1];y<=r[3];y++)for(int x=r[0];x<=r[2];x++)a[x+y*n]=1;
  for(int x=0;x<n;x++){a[x]=3;a[x+(n-1)*n]=3;}for(int y=0;y<n;y++){a[y*n]=3;a[n-1+y*n]=3;}
  for(int x:new int[]{20,28}){for(int y=14;y<=16;y++)a[x+y*n]=2;for(int y=33;y<=35;y++)a[x+y*n]=2;}
  for(int y:new int[]{21,28}){for(int x=11;x<=12;x++)a[x+y*n]=2;for(int x=36;x<=37;x++)a[x+y*n]=2;}
  for(int y:new int[]{20,29})for(int x:new int[]{16,21,27,32})a[x+y*n]=3;
  for(int y=5;y<=10;y+=5)for(int x:new int[]{19,29})a[x+y*n]=3;return a;
 }
 public boolean walk(int p){return p>=0&&p<cells.length&&cells[p]!=WALL;}
 public int distance(){return distance(exit);}
 public int distance(int destination){int[] q=new int[cells.length],dist=new int[cells.length];Arrays.fill(dist,-1);int head=0,tail=0;q[tail++]=entry;dist[entry]=0;while(head<tail){int p=q[head++];if(p==destination)return dist[p];for(int v:new int[]{p-1,p+1,p-w,p+w})if(walk(v)&&dist[v]<0){dist[v]=dist[p]+1;q[tail++]=v;}}return -1;}
}
