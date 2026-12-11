import java.util.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.*;
import com.shatteredpixel.shatteredpixeldungeon.routes.RouteRegistry;
/** No engine or GL dependencies; exercises the exact layout, footprint and slot functions used by the game. */
public class ExpansionIII {
 static long checks;
 static void check(boolean b,String why){checks++;if(!b)throw new AssertionError(why);}
 static boolean connected(SkyIslandGraphAPI g,boolean[] walk,int p){return SkyIslandGraphAPI.reachable(g.w,g.h,p,g.exit,walk);}
 public static void main(String[] args){
  for(int seed=0;seed<1000;seed++){
   SkyIslandGraphAPI g=new SkyIslandGraphAPI(seed);boolean[] walk=new boolean[g.cells.length];ArrayList<Integer> clouds=new ArrayList<>();
   for(int p=0;p<walk.length;p++){walk[p]=g.cells[p]!=SkyIslandGraphAPI.VOID;if(g.cells[p]==SkyIslandGraphAPI.CLOUD)clouds.add(p);}
   check(connected(g,walk,g.entry),"initial sky route");check(clouds.size()>20,"missing cloud bridges");
   for(int p=0;p<walk.length;p++)if(walk[p]&&p%31==0)check(connected(g,walk,p),"isolated island sample");
   Collections.shuffle(clouds,new Random(seed));
   // Cloud loss is unconditional now: the old connectivity veto is intentionally gone.
   for(int i=0;i<Math.min(50,clouds.size());i++){int p=clouds.get(i);g.cells[p]=SkyIslandGraphAPI.collapse(g.cells[p],SkyIslandGraphAPI.CLOUD,SkyIslandGraphAPI.VOID);walk[p]=g.cells[p]!=SkyIslandGraphAPI.VOID;check(!walk[p],"cloud deletion must not be reverted");}

  }
  // Walk across an isolated bridge: the last route behind the hero disappears, but every step works.
  int[] bridge={SkyIslandGraphAPI.LAND,SkyIslandGraphAPI.CLOUD,SkyIslandGraphAPI.CLOUD,SkyIslandGraphAPI.CLOUD,SkyIslandGraphAPI.LAND};
  for(int pos=0;pos<4;pos++){check(bridge[pos+1]!=SkyIslandGraphAPI.VOID,"next bridge cell is passable");bridge[pos]=SkyIslandGraphAPI.collapse(bridge[pos],SkyIslandGraphAPI.CLOUD,SkyIslandGraphAPI.VOID);}
  for(int pos=1;pos<4;pos++)check(bridge[pos]==SkyIslandGraphAPI.VOID,"bridge vanished behind hero");
  int n=81;
  for(int y=0;y<n;y++)for(int x=0;x<n;x++){
   int[] fp=AncientEncounterRules.footprint(n,n,x+y*n,13);boolean valid=x>=7&&y>=7&&x<=73&&y<=73;
   check(fp.length==(valid?169:0),"footprint bounds");
   if(valid){Set<Integer> cells=new HashSet<>();for(int p:fp)cells.add(p);check(cells.size()==169,"duplicate body cell");}
  }
  int center=40+40*n;Set<Integer> body=new HashSet<>();for(int p:AncientEncounterRules.footprint(n,n,center,13))body.add(p);
  for(int rot=0;rot<24;rot++){Set<Integer> slots=new HashSet<>();for(int i=0;i<24;i++){int p=ModularWeaponAPI.cell(n,center,ModularWeaponAPI.slot(i,rot));check(body.contains(p)&&slots.add(p),"bad module slot");}}
  int reflected=0;for(int i=0;i<12;i++){check(!ModularWeaponAPI.victorious(reflected),"early victory");check(ModularWeaponAPI.reflect(reflected,false)==reflected,"miss counted");reflected=ModularWeaponAPI.reflect(reflected,true);check(ModularWeaponAPI.remaining(reflected)==11-i,"bad HP display");}
  check(ModularWeaponAPI.victorious(reflected)&&ModularWeaponAPI.reflect(reflected,true)==12,"victory counter");
  check(ModularWeaponAPI.WARNING==3,"wrong warning duration");
  check(RouteRegistry.validAddress(40,66)&&!RouteRegistry.validAddress(41,66)&&!RouteRegistry.validAddress(30,67)&&!RouteRegistry.validAddress(27,0),"route caps");
  System.out.println("Ancient Expanses III: 1000 island maps, 50000 unconditional simulated removals, 6561 castle anchors, 576 weapon slots; "+checks+" checks passed");
 }
}
