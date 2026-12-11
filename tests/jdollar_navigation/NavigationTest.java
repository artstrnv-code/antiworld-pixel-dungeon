import com.shatteredpixel.shatteredpixeldungeon.jdollar.*;
import com.shatteredpixel.shatteredpixeldungeon.jpm.*;
import java.nio.file.*;
import java.util.*;

/** Standalone VM tests. Models public API contracts, not actual game actors/rendering. */
public class NavigationTest {
 static void check(boolean b,String msg){if(!b)throw new AssertionError(msg);}
 static Map<String,Object> map(Object... kv){Map<String,Object> m=new HashMap<>();for(int i=0;i<kv.length;i+=2)m.put((String)kv[i],kv[i+1]);return m;}
 static class World {
  JDollarEnvironment e=new JDollarEnvironment(); long turn=0,hp=4,hunger=300,depth=1,x=3,y=3,ex=4,ey=3;
  boolean heal=true,food=true,enemy=true,loot=true,avoid,trapHit,blocked,lure,trapDoor;
  int attacks,drinks,eats,picks,moves,stairs,search,waits,emotions; List<String> events=new ArrayList<>();
  boolean visibleEnemy(){return enemy&&!blocked&&(!lure||x>=3||ex<=3);}
  boolean trap(long cx,long cy){return lure?trapDoor&&cx==2&&cy==4:cx==4&&cy==4;}
  boolean pass(long cx,long cy){return !blocked&&cx>0&&cy>0&&cx<8&&cy<8&&(!lure||cy==4);}
  void step(){turn++;if(lure&&enemy){if(ex-x>1)ex--;else if(x-ex>1)ex++;}e.actionCompleted();}
  World(boolean blocked,boolean lure,boolean trapDoor){this.blocked=blocked;this.lure=lure;this.trapDoor=trapDoor;
   if(lure){x=4;y=4;ex=6;ey=4;hp=10;heal=false;food=false;hunger=0;loot=false;}
   e.property("world","Turn",()->turn).property("world","Region",()->"sewers").property("world","Depth",()->depth).property("world","Width",()->9L).property("world","Height",()->9L).property("world","EnemyNear",this::visibleEnemy).property("world","EnemyCount",()->visibleEnemy()?1L:0L).property("world","NearestEnemy",()->visibleEnemy()?map("X",ex,"Y",ey,"Hunting",lure,"Speed",1.0,"Boss",false):null).property("world","NearestItem",()->loot&&!blocked?map("X",x,"Y",y):null);
   e.property("hero","HP",()->hp).property("hero","MaxHP",()->10L).property("hero","PositionX",()->x).property("hero","PositionY",()->y).property("hero","Hunger",()->hunger).property("hero","Alive",()->lure?enemy&&turn<20:turn<110).property("hero","CanSurprise",()->true).property("hero","Speed",()->1.0);
   e.property("inventory","Items",()->food?List.of(map("Actions",List.of("EAT"))):List.of());
   e.property("world","Doors",()->lure?List.of(map("X",3L,"Y",4L)):List.of());
   e.property("world","Map",()->{List<Long> cells=new ArrayList<>();for(int cy=0;cy<9;cy++)for(int cx=0;cx<9;cx++)cells.add(lure&&cx==3&&cy==4?5L:pass(cx,cy)?1L:4L);return cells;});
   e.method("hero","avoidTraps!",a->{avoid=(Boolean)a.get(0);return true;});
   e.method("hero","emotion!show",a->{emotions++;events.add((String)a.get(0));return true;});
   e.method("inventory","find!",a->heal?map("Name","PotionOfHealing"):null);
   e.method("hero","use!",a->{if(a.size()==1){if(!heal)throw new IllegalArgumentException();heal=false;hp=10;drinks++;}else{if(!food)throw new IllegalArgumentException();food=false;hunger=0;eats++;}step();return true;});
   e.method("hero","attack!",a->{if(!visibleEnemy()||Math.max(Math.abs(ex-x),Math.abs(ey-y))>1)throw new IllegalArgumentException("out of range");enemy=false;attacks++;events.add("attack");step();return true;});
   e.method("hero","interact!",a->{if(!loot||trap((Long)a.get(0),(Long)a.get(1)))throw new IllegalArgumentException();loot=false;picks++;step();return true;});
   e.method("hero","stairs!down",a->{if(blocked)throw new IllegalArgumentException();stairs++;depth++;step();return true;});
   e.method("world","cell!",a->{long cx=(Long)a.get(0),cy=(Long)a.get(1);if(cx<0||cy<0||cx>=9||cy>=9)throw new IllegalArgumentException();return map("Passable",pass(cx,cy),"Trap",trap(cx,cy),"Enemy",visibleEnemy()&&cx==ex&&cy==ey?map("X",ex):null);});
   e.method("world","path!step",a->{int gx=((Long)a.get(0)).intValue(),gy=((Long)a.get(1)).intValue();boolean[] walk=new boolean[81];for(int cy=0;cy<9;cy++)for(int cx=0;cx<9;cx++)walk[cx+cy*9]=pass(cx,cy)&&(!avoid||!trap(cx,cy))&&!(visibleEnemy()&&cx==ex&&cy==ey);int step=JDollarPath.next(9,9,walk,(int)(x+y*9),gx+gy*9);return step<0?null:map("X",(long)(step%9),"Y",(long)(step/9));});
   e.method("hero","move!to",a->{long nx=x+(Long)a.get(0),ny=y+(Long)a.get(1);if(trap(nx,ny)){trapHit=true;throw new IllegalArgumentException("trap");}if(!pass(nx,ny))throw new IllegalArgumentException("blocked");x=nx;y=ny;moves++;events.add("move:"+x+","+y);step();return true;});
   e.method("hero","search",a->{search++;step();return true;});
   e.method("hero","wait",a->{waits++;events.add("wait");step();return true;});
  }
 }
 static void run(String src,World w){var r=JDollarRuntime.run(src,w.e,s->{},s->{});System.out.printf("blocked=%s lure=%s trapDoor=%s ok=%s error=%s turn=%d attack=%d heal=%d eat=%d loot=%d moves=%d stairs=%d wait=%d search=%d trapHit=%s%n",w.blocked,w.lure,w.trapDoor,r.ok(),r.error,w.turn,w.attacks,w.drinks,w.eats,w.picks,w.moves,w.stairs,w.waits,w.search,w.trapHit);check(r.ok(),"VM: "+r.error);check(w.avoid&&!w.trapHit,"trap avoidance");}
 public static void main(String[] args)throws Exception {
  String src=Files.readString(Path.of(args[0]));
  int n=JDollarCompiler.compile(src,new JDollarEnvironment()).length();check(src.length()>12000&&n>32768,"V4 exceeds both old limits");System.out.println("V4 source="+src.length()+" compiled="+n);
  World regular=new World(false,false,false);run(src,regular);check(regular.attacks==1&&regular.drinks==1&&regular.eats==1&&regular.picks==1&&regular.stairs>=1,"normal actions");
  World blocked=new World(true,false,false);run(src,blocked);check(blocked.moves==0&&blocked.search==1,"blocked route");
  World lure=new World(false,true,false);run(src,lure);System.out.println(lure.events);check(lure.events.contains("move:3,4")&&lure.events.contains("move:2,4")&&lure.waits>=1&&lure.attacks==1,"door ambush");
  World trap=new World(false,true,true);run(src,trap);System.out.println(trap.events);check(!trap.events.contains("move:2,4")&&trap.attacks==1,"trapped hideout rejected");
  // Large J$ source runs, raw J+- limit unchanged, host step limit still active.
  String large="%"+"x".repeat(20000)+"\n[io]::println!(42)";
  List<String> out=new ArrayList<>();var r=JDollarRuntime.run(large,new JDollarEnvironment(),out::add,out::add);check(r.ok()&&out.equals(List.of("42")),"large source");
  String body="[create]::obj!by(int), n\n"+"[set]::n => 1\n".repeat(1000);var expanded=JDollarRuntime.run(body,new JDollarEnvironment(),s->{},s->{});check(expanded.ok(),"large compiled execution "+expanded.error);
  JpmInterpreter vm=new JpmInterpreter(new JpmLibraryRegistry());var raw=vm.run("a".repeat(JpmInterpreter.MAX_SOURCE+1),s->null,s->{});check(!raw.ok()&&raw.error.contains("Source limit"),"raw J+- unchanged");
  var loop=JDollarRuntime.run("[create]::obj!by(int), n\n[set]::n => 0\n[tools]::std!while [equal] n, 0:\nbegin\n[set]::n => 0\nend",new JDollarEnvironment(),s->{},s->{});check(!loop.ok()&&loop.error.contains("budget"),"infinite loop guard");
  try{JDollarCompiler.compile("%"+"x".repeat(JDollarCompiler.MAX_SOURCE));throw new AssertionError("source cap");}catch(IllegalArgumentException expected){check(expected.getMessage().contains("source limit"),"source cap error");}
  System.out.println("Navigation and compiler tests passed");
 }
}
