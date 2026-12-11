import com.shatteredpixel.shatteredpixeldungeon.jdollar.*;
import java.nio.file.*;
import java.util.*;

/** J$ VM integration model: real turn-based pursuit, closing doors and repeat hits.
 * It is not a replacement for the full game engine or its field-of-view implementation. */
public class CombatTest {
    static void check(boolean b,String message){if(!b)throw new AssertionError(message);}
    static Map<String,Object> map(Object... fields){return V7Test.map(fields);}
    static class Foe {
        final int id; int x,hp,speed; boolean hunting=true,surprised=false;
        Foe(int id,int x,int hp,int speed){this.id=id;this.x=x;this.hp=hp;this.speed=speed;}
    }
    static class Arena extends V7Test.Model {
        final int width=17,height=9;
        final Set<Integer> doorCells=new TreeSet<>(), traps=new HashSet<>();
        final List<Foe> foes=new ArrayList<>();
        final List<String> strikes=new ArrayList<>(), logs=new ArrayList<>();
        int damage, hiddenTurns, maxWait; boolean suppressPursuit=false,doorBlind=true;
        Arena(int hero,int... doors){x=hero;y=4;cap=50;lure=true;talents=0;for(int d:doors)doorCells.add(d);
            // Rebuild the environment: the legacy test model has a hard-coded 9x9 map.
            env=new JDollarEnvironment();
            env.property("world","Turn",()->turn).property("world","Region",()->"sewers").property("world","Depth",()->depth)
                .property("world","Width",()->(long)width).property("world","Height",()->(long)height)
                .property("world","Enemies",this::visibleEnemies).property("world","EnemyNear",this::visibleEnemy)
                .property("world","EnemyCount",()->(long)visibleEnemies().size())
                .property("world","NearestEnemy",()->visibleEnemy()?visibleEnemies().get(0):null)
                .property("world","Doors",()->doorCells.stream().map(d->map("X",(long)d,"Y",4L)).toList())
                .property("world","RetreatRoutes",this::retreatRoutes)
                .property("world","Map",()->{List<Long> r=new ArrayList<>();for(int b=0;b<height;b++)for(int a=0;a<width;a++)r.add(pass(a,b)?doorCells.contains(a)?5L:1L:4L);return r;})
                .property("world","PuzzleClues",List::of).property("world","PortalVault",()->false)
                .property("world","LootTargets",List::of).property("world","Frontiers",List::of)
                .property("world","EscapeStep",()->null).property("world","DownStep",()->null);
            env.property("hero","HP",()->hp).property("hero","MaxHP",()->10L).property("hero","PositionX",()->x).property("hero","PositionY",()->y)
                .property("hero","Hunger",()->0L).property("hero","Alive",()->alive).property("hero","CanSurprise",()->true)
                .property("hero","Speed",()->1.0).property("hero","LVL",()->2L).property("hero","STR",()->10L)
                .property("hero","InDanger",()->false).property("hero","InWater",()->false).property("hero","AilmentCount",()->0L)
                .property("hero","Equipment",List::of).property("hero","TalentList",List::of).property("hero","CanRecover",()->false);
            env.property("inventory","Items",List::of);env.method("inventory","find!",a->null);
            env.method("hero","avoidTraps!",a->{avoid=(Boolean)a.get(0);return true;});env.method("hero","emotion!show",a->true);
            env.method("hero","step!",a->move((Long)a.get(0),(Long)a.get(1)));
            env.method("hero","move!to",a->move(x+(Long)a.get(0),y+(Long)a.get(1)));
            env.method("hero","wait",a->{events.add("wait");if(!visibleEnemy())hiddenTurns++;maxWait++;tick();return true;});
            env.method("hero","attack!",a->{Map<?,?> f=(Map<?,?>)a.get(0);int id=((Long)f.get("ID")).intValue();Foe foe=foes.stream().filter(q->q.id==id&&q.hp>0).findFirst().orElseThrow();
                if(!visible(foe)||Math.abs(foe.x-x)>1)throw new IllegalArgumentException("not in melee range");
                strikes.add("hero="+x+" foe="+foe.x+" surprise="+foe.surprised);events.add("attack:"+foe.x);attacks++;foe.hp--;foe.surprised=false;tick();return true;});
            env.method("world","cell!",a->{long cx=(Long)a.get(0),cy=(Long)a.get(1);return map("Passable",pass(cx,cy),"Trap",trap(cx,cy),"Danger",false,"Enemy",visibleEnemies().stream().filter(f->f.get("X").equals(cx)&&f.get("Y").equals(cy)).findFirst().orElse(null));});
            env.method("world","path!step",a->{int c=((Long)a.get(0)).intValue()+width*((Long)a.get(1)).intValue();int step=routes().first(c);return step<0||step==x+width*y?null:coord(step);});
            env.method("hero","search",a->{tick();return true;});
        }
        void foe(int x,int hp,int speed){foes.add(new Foe(foes.size()+1,x,hp,speed));}
        boolean visible(Foe f){if(f.hp<=0)return false;if(!doorBlind)return true;for(int door:doorCells)if(door>Math.min(x,f.x)&&door<Math.max(x,f.x))return false;return true;}
        @Override boolean visibleEnemy(){return foes!=null&&foes.stream().anyMatch(this::visible);}
        @Override List<Map<String,Object>> visibleEnemies(){List<Map<String,Object>> r=new ArrayList<>();for(Foe f:foes)if(visible(f))r.add(map("ID",(long)f.id,"X",(long)f.x,"Y",4L,"Hunting",f.hunting,"Speed",(double)f.speed,"Boss",false,"Immovable",false,"Attackable",Math.abs(f.x-x)==1,"Surprised",f.surprised));r.sort(Comparator.comparingLong(f->Math.abs((Long)f.get("X")-x)));return r;}
        @Override boolean pass(long a,long b){return a>0&&a<width-1&&b==4;}
        @Override boolean trap(long a,long b){return b==4&&traps.contains((int)a);}
        boolean occupied(int c,Foe skip){return foes.stream().anyMatch(f->f!=skip&&f.hp>0&&f.x==c);}
        @Override boolean[] walk(){boolean[] w=new boolean[width*height];for(int a=1;a<width-1;a++)w[a+4*width]=!trap(a,4)&&!occupied(a,null);w[(int)(x+width*y)]=true;return w;}
        @Override JDollarLootRoutes routes(){return new JDollarLootRoutes(width,height,walk(),new boolean[width*height],(int)(x+y*width));}
        @Override List<Map<String,Object>> retreatRoutes(){return JDollarRetreatRoutes.snapshot(width,height,walk(),new boolean[width*height],(int)(x+y*width),visibleEnemies().stream().mapToInt(f->((Long)f.get("X")).intValue()+4*width).toArray());}
        @Override Map<String,Object> coord(int c){return map("X",(long)c%width,"Y",(long)c/width);}
        @Override boolean move(long a,long b){if(trap(a,b)){trapHit=true;throw new IllegalArgumentException("trap");}if(!pass(a,b)||Math.abs(a-x)!=1||occupied((int)a,null))throw new IllegalArgumentException("blocked");x=a;y=b;events.add("move:"+a+","+b);tick();return true;}
        @Override void tick(){turn++;for(Foe f:foes){if(f.hp<=0||!f.hunting)continue;for(int i=0;i<f.speed;i++){
                if(Math.abs(x-f.x)==1){damage++;hp--;events.add("hurt");break;}
                if(suppressPursuit)break;int step=f.x+(x>f.x?1:-1);if(occupied(step,f)||!pass(step,4))break;
                f.x=step;f.surprised=doorCells.contains(step)&&Math.abs(x-step)==1;
            }}env.actionCompleted();if(turn>=cap||hp<=0||foes.stream().allMatch(f->f.hp<=0))alive=false;}
    }
    static void run(String compiled,Arena m){var r=JDollarRuntime.runCompiled(compiled,m.env,m.logs::add,m.logs::add);check(r.ok(),"VM: "+r.error);check(m.avoid&&!m.trapHit,"trap safety");System.out.println("turns="+m.turn+" damage="+m.damage+" strikes="+m.strikes+" events="+m.events+" logs="+m.logs);}
    public static void main(String[] args)throws Exception{
        String compiled=JDollarCompiler.compile(Files.readString(Path.of(args[0])),new JDollarEnvironment());
        Arena adjacent=new Arena(7,6);adjacent.foe(8,1,1);run(compiled,adjacent);check(adjacent.strikes.equals(List.of("hero=5 foe=6 surprise=true"))&&adjacent.damage==0,"adjacent same-speed pursuit");
        Arena distant=new Arena(12,4);distant.foe(13,1,1);run(compiled,distant);check(distant.strikes.equals(List.of("hero=3 foe=4 surprise=true"))&&distant.damage==0,"door more than six steps away");
        Arena repeat=new Arena(8,7,4);repeat.foe(9,2,1);run(compiled,repeat);check(repeat.strikes.equals(List.of("hero=6 foe=7 surprise=true","hero=3 foe=4 surprise=true"))&&repeat.damage==1,"two real ambushes with surviving enemy");
        Arena many=new Arena(8,7,4);many.foe(9,1,1);many.foe(10,1,1);run(compiled,many);check(many.strikes.size()==2&&many.strikes.get(0).contains("surprise=true")&&many.damage==0,"multiple pursuers");
        Arena fast=new Arena(7,6);fast.foe(8,1,2);run(compiled,fast);check(fast.events.get(0).equals("attack:8"),"faster foe fought on the spot");
        Arena trapped=new Arena(7,6);trapped.traps.add(5);trapped.foe(8,1,1);run(compiled,trapped);check(trapped.events.get(0).equals("attack:8"),"reject trapped holding cell");
        Arena hidden=new Arena(7,6);hidden.foe(9,1,1);run(compiled,hidden);check(hidden.hiddenTurns>0&&hidden.strikes.equals(List.of("hero=5 foe=6 surprise=true"))&&hidden.damage==0,"temporarily invisible pursuer");
        Arena visibleFar=new Arena(7,6);visibleFar.doorBlind=false;visibleFar.foe(11,1,1);run(compiled,visibleFar);check(visibleFar.maxWait>0&&visibleFar.strikes.equals(List.of("hero=5 foe=6 surprise=true")),"wait despite visible distant foe");
        Arena ready=new Arena(5,6);ready.doorBlind=false;ready.foe(8,1,1);run(compiled,ready);check(ready.events.get(0).equals("wait")&&ready.strikes.get(0).equals("hero=5 foe=6 surprise=true"),"already behind door");
        Arena timeout=new Arena(7,6);timeout.doorBlind=false;timeout.foe(10,1,1);timeout.suppressPursuit=true;timeout.cap=16;run(compiled,timeout);check(timeout.maxWait==8&&timeout.logs.stream().anyMatch(s->s.contains("did not arrive")),"bounded unsuccessful ambush");
        System.out.println("10 combat scenarios passed");
    }
}
