import com.shatteredpixel.shatteredpixeldungeon.levels.builders.*;
import java.util.*;
class StructureCheck {
 static void check(RegionalBuilder.Layout l){
   if(!l.connected()||l.required.size()!=4)throw new AssertionError("invalid layout");
   if(l.entry==l.exit)throw new AssertionError("stairs overlap");
   int[] d=l.distances(l.entry);boolean[] used=new boolean[l.open.length];
   for(var a:l.required){if(d[a.approach]<0||l.open[a.door]||Math.abs(a.door%l.width-a.approach%l.width)+Math.abs(a.door/l.width-a.approach/l.width)!=1)throw new AssertionError("annex access");
   for(int x=a.bounds.x;x<a.bounds.x+a.bounds.w;x++)for(int y=a.bounds.y;y<a.bounds.y+a.bounds.h;y++){int c=l.cell(x,y);if(used[c]||l.open[c])throw new AssertionError("overlap");used[c]=true;}}
   for(int c:l.doors)if(!l.open[c])throw new AssertionError("door closed");
 }
 public static void main(String[] args){int count=0;
   for(var p:RegionalBuilder.Profile.values()){
     int min=999,max=0,roomMin=999,roomMax=0,doors=999;for(int s=0;s<500;s++){Random r=new Random(s);var l=DungeonStructureBuilder.build(p,r::nextInt);try{check(l);}catch(Throwable e){throw new AssertionError(p+" seed "+s,e);}min=Math.min(min,l.width);max=Math.max(max,l.width);roomMin=Math.min(roomMin,l.rooms.size());roomMax=Math.max(roomMax,l.rooms.size());doors=Math.min(doors,l.doors.size());count++;}
     System.out.printf("%s: 500 seeds, width %d..%d, rooms %d..%d, doors >=%d%n",p,min,max,roomMin,roomMax,doors);
   }
   for(boolean spiral:new boolean[]{false,true}){int min=9999,max=0;for(int s=0;s<500;s++){Random r=new Random(s);var l=DungeonStructureBuilder.reactor(r::nextInt,spiral);check(l);if(l.exit!=l.cell(l.width/2,l.height/2))throw new AssertionError("reactor exit");if(l.spiral!=spiral)throw new AssertionError("reactor mode");int d=l.distances(l.entry)[l.exit];min=Math.min(min,d);max=Math.max(max,d);count++;}System.out.println("REACTOR spiral="+spiral+": 500 seeds, distance "+min+".."+max);}System.out.println("Passed: "+count);
 }
}
