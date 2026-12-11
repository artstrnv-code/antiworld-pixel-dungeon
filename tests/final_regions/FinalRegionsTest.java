import com.shatteredpixel.shatteredpixeldungeon.levels.*;
import com.shatteredpixel.shatteredpixeldungeon.content.ProphecyCoverageAPI;
import java.util.*;
public class FinalRegionsTest {
 static void require(boolean ok,String what){if(!ok)throw new AssertionError(what);}
 static boolean reachable(int w,int h,int from,int to,boolean[] pass){boolean[] seen=new boolean[pass.length];ArrayDeque<Integer> q=new ArrayDeque<>();q.add(from);seen[from]=true;while(!q.isEmpty()){int p=q.remove();if(p==to)return true;for(int n:new int[]{p-1,p+1,p-w,p+w})if(n>=0&&n<pass.length&&pass[n]&&!seen[n]){seen[n]=true;q.add(n);}}return false;}
 public static void main(String[] args){
  for(int seed=0;seed<100;seed++)for(boolean crypt:new boolean[]{false,true}){
   FinalRegionLayout l=new FinalRegionLayout(seed,crypt);require(l.w==400&&l.h==400,"size");require(l.distance()>0,"route "+seed+" "+crypt);
   FinalRegionLayout same=new FinalRegionLayout(seed,crypt);require(Arrays.equals(l.cells,same.cells)&&Arrays.equals(l.exits,same.exits),"seed");
   require(l.exits.length>=3&&l.exits.length<=4,"exit count");Set<Integer> stairs=new HashSet<>();for(int dest:l.exits){require(stairs.add(dest)&&dest!=l.entry&&l.distance(dest)>0,"reachable exit");}
   if(crypt){require(l.chambers.length>=480&&l.chambers.length<=500,"treasury candidates");for(int c:l.chambers)require(l.walk(c),"treasury floor");}else require(l.chambers.length==0,"desert changed");
   for(int i=0;i<400;i++)require(!l.walk(i)&&!l.walk(i+399*400)&&!l.walk(i*400)&&!l.walk(i*400+399),"border");
  }
  for(int seed=0;seed<2000;seed++){
   Set<Integer> ids=new HashSet<>();for(int f=38;f<=39;f++)for(int id:ProphecyCoverageAPI.selection(seed,f))require(ids.add(id)&&id>=0&&id<68,"record");require(ids.size()==60,"count");for(int i=0;i<54;i++)require(ids.contains(i),"coverage");
  }
  int w=11,h=11,p=60;boolean[] walk=new boolean[w*h];Arrays.fill(walk,true);
  require(!FinalHazardRules.escape(w,h,p,1,walk,FinalHazardRules.square(w,h,p,1)),"too short");
  require(FinalHazardRules.escape(w,h,p,2,walk,FinalHazardRules.square(w,h,p,1)),"escape");
  Arrays.fill(walk,false);walk[p]=true;require(!FinalHazardRules.escape(w,h,p,5,walk,new int[]{p}),"trapped");
  for(int dx=-1;dx<=1;dx++)for(int dy=-1;dy<=1;dy++)if(dx!=0||dy!=0)for(int c:FinalHazardRules.band(w,h,p,dx,dy,25,1))require(c%w>0&&c%w<w-1&&c/w>0&&c/w<h-1,"clip");
  // Palace geometry has initial routes and voids; no runtime cloud protection is asserted.
  int[] palace=FinalRegionLayout.betrayerArena();boolean[] pass=new boolean[palace.length];int clouds=0,walls=0,voids=0;for(int i=0;i<palace.length;i++){pass[i]=palace[i]==1||palace[i]==2;if(palace[i]==2)clouds++;if(palace[i]==3)walls++;if(palace[i]==0)voids++;}require(clouds==20&&walls>190&&voids>500,"palace structure");require(reachable(49,49,24+3*49,24+24*49,pass)&&reachable(49,49,24+24*49,24+45*49,pass),"palace route");
  // Every interior cell progresses monotonically and reaches the final state.
  for(int size:new int[]{51,101})for(int y=1;y<size-1;y++)for(int x=1;x<size-1;x++){int cell=x+y*size,last=0;for(int t=0;t<=2*size;t++){int next=FinalHazardRules.sandStage(size,size,cell,t);require(next>=last&&next<=3,"sand monotonic");last=next;}require(last==3,"sand completes");}
  for(int y=1;y<50;y++)for(int x=1;x<50;x++){int center=x+y*51;for(int t=0;t<8;t++){int[] vortex=FinalHazardRules.orbit(51,51,center,t);require(vortex.length<=4,"vortex count");for(int c:vortex)require(c%51>0&&c%51<50&&c/51>0&&c/51<50&&c!=center,"orbit clipping");}}
  System.out.println("PASS 200 large maps, 3–4 exits each, 2000 corpus selections, palace topology, 19208 orbit frames, burial progression (51/101), escape and clipping");
 }
}
