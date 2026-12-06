import com.shatteredpixel.shatteredpixeldungeon.levels.builders.*;
import java.util.*;
class GeometryCheck {
 public static void main(String[] args){
  for(RegionalBuilder.Profile p:RegionalBuilder.Profile.values()){
   int min=999,max=0,annex=0,shortest=999;Set<String> signatures=new HashSet<>();
   for(int s=0;s<1000;s++){Random r=new Random(new Random(s).nextLong());RegionalBuilder.Layout l=RegionalBuilder.build(p,r::nextInt);if(!l.connected())throw new AssertionError();min=Math.min(min,l.rooms.size());max=Math.max(max,l.rooms.size());shortest=Math.min(shortest,l.distances(l.entry)[l.exit]);signatures.add(Arrays.toString(l.open));if(l.annex(9,r::nextInt)!=null)annex++;}
   System.out.println(p+" rooms "+min+".."+max+", annex available "+annex+"/1000, shortest "+shortest+", unique "+signatures.size());
  }
  for(boolean spiral:new boolean[]{false,true}){int min=999,max=0;for(int s=0;s<1000;s++){Random r=new Random(new Random(s).nextLong());RegionalBuilder.Layout l=ReactorBuilder.build(r::nextInt,spiral);if(!l.connected())throw new AssertionError();int d=l.distances(l.entry)[l.exit];min=Math.min(min,d);max=Math.max(max,d);if(l.exit!=l.cell(l.width/2,l.height/2))throw new AssertionError();}System.out.println("Reactor spiral="+spiral+" shortest path "+min+".."+max);}
 }
}
