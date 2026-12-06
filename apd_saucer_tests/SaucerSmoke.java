import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.content.AlienContent;
import com.shatteredpixel.shatteredpixeldungeon.levels.*;
import com.shatteredpixel.shatteredpixeldungeon.routes.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.SaucerMobs;
import com.watabou.utils.Random;
import java.lang.reflect.Method;
import java.util.*;
public class SaucerSmoke {
 public static void main(String[] args) throws Exception {
  AlienContent.register();
  if(RouteGame.floor(21,64)==null||RouteGame.floor(25,64)==null||!RouteGame.floor(25,64).boss)throw new AssertionError("route");
  if(RouteGame.floor(25,63)==null||!RouteGame.floor(25,63).boss)throw new AssertionError("guardian");
  if((Terrain.flags[Terrain.SAUCER_GLASS]&Terrain.LOS_BLOCKING)!=0 || (Terrain.flags[Terrain.SAUCER_METAL]&Terrain.LOS_BLOCKING)==0)throw new AssertionError("transparency");
  Method build=SaucerLevel.class.getDeclaredMethod("build");build.setAccessible(true);
  int count=0;
  for(int seed=0;seed<40;seed++)for(int depth=21;depth<=25;depth++){
   Dungeon.branch=64;Dungeon.depth=depth;Random.pushGenerator(seed);
   try{SaucerLevel l=(SaucerLevel)RouteGame.floor(depth,64).create();l.transitions=new ArrayList<>();l.blobs=new HashMap<>();if(!Boolean.TRUE.equals(build.invoke(l)))throw new AssertionError("build");l.buildFlagMaps();RouteGame.validateLevel(l);
    Set<Integer> seen=new HashSet<>();ArrayDeque<Integer> q=new ArrayDeque<>();q.add(l.entrance());seen.add(l.entrance());while(!q.isEmpty()){int p=q.remove();for(int o:new int[]{1,-1,l.width(),-l.width()}){int v=p+o;if(l.insideMap(v)&&l.passable[v]&&!l.solid[v]&&seen.add(v))q.add(v);}}
    if(!seen.contains(l.exit()))throw new AssertionError("unreachable exit");count++;
   }finally{Random.popGenerator();}
  }
  if(new SaucerMobs.Commander().HT!=1200)throw new AssertionError("commander HP");
  System.out.println("PASS: route registration, transparency, commander HP, "+count+" generated maps and accessible exits");
 }
}
