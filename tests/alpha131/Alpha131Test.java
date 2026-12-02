import java.util.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.GnomeOpticsRules;
import com.shatteredpixel.shatteredpixeldungeon.content.MusicStudioRules;
public final class Alpha131Test {
 static int checks;static void check(boolean b){checks++;if(!b)throw new AssertionError("check "+checks);}
 static int p(int x,int y){return x+y*25;}
 public static void main(String[] args){
  int w=25,h=25,origin=p(12,7),hero=p(12,21),mirror=p(17,14),prism=p(12,12);
  boolean[] solid=new boolean[w*h],occupied=new boolean[w*h];int[] optic=new int[w*h];double[] normal=new double[w*h];
  Arrays.fill(solid,true);for(int y=2;y<=22;y++)for(int x=2;x<=22;x++)solid[p(x,y)]=false;
  for(int x:new int[]{5,19})for(int y:new int[]{5,19})for(int dx=-1;dx<=0;dx++)for(int dy=-1;dy<=1;dy++)solid[p(x+dx,y+dy)]=true;
  optic[prism]=2;optic[mirror]=1;occupied[origin]=occupied[hero]=true;
  double incoming=GnomeOpticsRules.angle(origin,mirror,w),outgoing=GnomeOpticsRules.angle(mirror,hero,w);
  normal[mirror]=GnomeOpticsRules.aimNormal(incoming,outgoing);
  var trace=GnomeOpticsRules.trace(w,h,origin,incoming,false,solid,optic,normal,occupied);
  check(trace.hits.contains(hero));check(trace.segments.size()>=2);check(trace.cells.contains(mirror));
  var split=GnomeOpticsRules.trace(w,h,origin,90,false,solid,optic,normal,occupied);check(split.segments.size()>=3);check(split.cells.contains(prism));
  for(int a=0;a<360;a++)for(int b=0;b<360;b++){double n=GnomeOpticsRules.aimNormal(a,b);double error=Math.abs((GnomeOpticsRules.reflect(a,n,false)-b+540)%360-180);check(error<1e-8);}
  String[] ids=args;check(ids.length==47);check(new HashSet<>(Arrays.asList(ids)).size()==ids.length);
  Random rng=new Random(131);for(int run=0;run<100;run++){Set<String> owned=new HashSet<>();for(int i=0;i<ids.length;i++){List<Integer> candidates=MusicStudioRules.remaining(ids,owned);check(candidates.size()==ids.length-i);int selected=candidates.get(rng.nextInt(candidates.size()));check(owned.add(ids[selected]));owned=new HashSet<>(owned);}check(MusicStudioRules.remaining(ids,owned).isEmpty());}
  check(MusicStudioRules.COMPLETE_GOLD==800);System.out.println("ALPHA13.1: "+checks+" optics and studio checks passed");
 }
}
