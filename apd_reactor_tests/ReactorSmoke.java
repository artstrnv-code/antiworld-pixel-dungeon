import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.content.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.*;
import com.shatteredpixel.shatteredpixeldungeon.routes.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.*;
import com.shatteredpixel.shatteredpixeldungeon.meta.MetaProgress;
import com.watabou.utils.Random;
import java.lang.reflect.Method;
import java.util.*;
public class ReactorSmoke {
 static void check(boolean b,String text){if(!b)throw new AssertionError(text);}
 public static void main(String[] args) throws Exception {
  AlienContent.register();
  check(RouteGame.floor(21,65)!=null&&RouteGame.floor(25,65).boss,"reactor route");
  Method build=ReactorLevel.class.getDeclaredMethod("build");build.setAccessible(true);
  int count=0;
  for(int seed=0;seed<40;seed++)for(int depth=21;depth<=25;depth++){
   Dungeon.branch=65;Dungeon.depth=depth;Random.pushGenerator(seed);
   try{ReactorLevel l=(ReactorLevel)RouteGame.floor(depth,65).create();l.transitions=new ArrayList<>();l.blobs=new HashMap<>();l.mobs=new HashSet<>();
    check(Boolean.TRUE.equals(build.invoke(l)),"build");l.buildFlagMaps();RouteGame.validateLevel(l);
    Set<Integer> seen=new HashSet<>();ArrayDeque<Integer> q=new ArrayDeque<>();q.add(l.entrance());seen.add(l.entrance());while(!q.isEmpty()){int p=q.remove();for(int o:new int[]{1,-1,l.width(),-l.width()}){int v=p+o;if(l.insideMap(v)&&l.passable[v]&&!l.solid[v]&&seen.add(v))q.add(v);}}
    check(seen.contains(l.exit()),"unreachable exit");
    for(int p=0;p<l.length();p++)if(l.insideMap(p)&&l.passable[p])check(seen.contains(p),"isolated floor cell seed="+seed+", depth="+depth+", cell="+p);
    count++;
   }finally{Random.popGenerator();}
  }
  Dungeon.branch=65;Dungeon.depth=25;ReactorLevel.Arena a=new ReactorLevel.Arena();a.transitions=new ArrayList<>();a.blobs=new HashMap<>();a.mobs=new HashSet<>();a.traps=new com.watabou.utils.SparseArray<>();build.invoke(a);a.buildFlagMaps();Dungeon.level=a;Dungeon.hero=new Hero();Dungeon.hero.pos=a.entrance();
  ReactorMobs.Survivor b=new ReactorMobs.Survivor();b.pos=17+9*a.width();a.mobs.add(b);b.HP=1200;a.balanceParts();check(a.stage()==1&&a.parts().size()==2&&a.totalHealth()==1200,"first split");
  for(ReactorMobs.Survivor part:a.parts())part.HP=300;a.balanceParts();check(a.stage()==2&&a.parts().size()==4&&a.totalHealth()==600,"second split");
  for(int i=0;i<100;i++){a.rollTime();check(a.seconds()>=2&&a.seconds()<=20,"time range");}
  Dungeon.depth=21;ReactorLevel l=new ReactorLevel();l.transitions=new ArrayList<>();l.blobs=new HashMap<>();l.mobs=new HashSet<>();build.invoke(l);l.buildFlagMaps();Dungeon.level=l;Dungeon.hero.pos=15+15*l.width();check(ReactorTime.interval(l)==7,"base time");for(int i=0;i<3;i++){ReactorMobs.Temporal t=new ReactorMobs.Temporal();t.pos=Dungeon.hero.pos+i+1;l.mobs.add(t);}check(ReactorTime.interval(l)==2,"stacked time floor");
  check(new GnomeMobs.Wizard().HT==525,"wizard HP");
  MetaProgress p=new MetaProgress();p.registerDeferredMark("alien_guardian","boss.alien_guardian");p.record(new MetaProgress.Event("boss.alien_guardian","MAGE",MetaProgress.Difficulty.NORMAL,true));check(p.mark("MAGE","alien_guardian")==MetaProgress.Mark.NORMAL&&p.markIds().isEmpty()&&p.completion(List.of("MAGE")).total==0,"deferred mark");p.registerMark("alien_guardian","boss.alien_guardian");check(p.markIds().contains("alien_guardian")&&p.completion(List.of("MAGE")).normal==1,"mark promotion");
  System.out.println("PASS: "+count+" connected maps, route, split counts/HP, timer limits, gnome HP, deferred marks");
 }
}
