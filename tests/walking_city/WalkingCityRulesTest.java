import com.shatteredpixel.shatteredpixeldungeon.levels.WalkingCityLayout;
import com.shatteredpixel.shatteredpixeldungeon.levels.WalkingCityRules;
import com.shatteredpixel.shatteredpixeldungeon.routes.RouteRegistry;
import java.util.Arrays;

/** Deterministic tests of the production layout and wake radius. No graphics or external dependencies. */
public class WalkingCityRulesTest {
    private static int checks;
    private static void check(boolean ok,String reason){checks++;if(!ok)throw new AssertionError(reason);}
    public static void main(String[] args){
        int floors=0,doors=0;
        for(long seed=-2000;seed<2000;seed++){
            WalkingCityLayout g=WalkingCityLayout.make(seed);
            boolean[] reached=g.reachable();
            check(reached[g.exit],"exit inaccessible "+seed);
            check(Arrays.equals(g.cells,WalkingCityLayout.make(seed).cells),"unstable seed");
            check(g.entry!=g.exit,"stairs overlap");
            int seals=0;
            for(int c=0;c<g.cells.length;c++){
                int x=c%g.w,y=c/g.w,t=g.cells[c];
                if(x==0||y==0||x==g.w-1||y==g.h-1)check(t==WalkingCityLayout.WALL,"open outer boundary");
                if(t==WalkingCityLayout.SEALED){seals++;check(!reached[c],"sealed gate traversable");}
                else if(t!=WalkingCityLayout.WALL&&t!=WalkingCityLayout.ROOF)check(reached[c],"unreachable walkable tile "+seed+"/"+c);
            }
            check(seals>0,"no sealed gates");doors+=seals;floors++;
        }
        int width=25,origin=12+12*width,count=0;
        for(int y=0;y<25;y++)for(int x=0;x<25;x++){
            boolean actual=WalkingCityRules.inWakeRange(width,origin,x+y*width);
            check(actual==(x>=7&&x<=17&&y>=7&&y<=17),"radius mismatch");
            if(actual)count++;
        }
        check(count==121,"wake area");
        check(!WalkingCityRules.inWakeRange(width,24,25),"wrapped row must not be adjacent");
        check(RouteRegistry.validAddress(26,0)&&!RouteRegistry.validAddress(27,0),"native cap");
        check(RouteRegistry.validAddress(40,66)&&!RouteRegistry.validAddress(41,66),"ancient route cap");
        RouteRegistry<String> graph=new RouteRegistry<>();graph.registerRegion("mines");graph.registerRegion("walking_city");
        graph.registerFloor(new RouteRegistry.Floor<>("mines.25","mines",new RouteRegistry.Address(25,66),true,false,()->"mine"));
        for(int d=26;d<=29;d++){final int n=d;graph.registerFloor(new RouteRegistry.Floor<>("walking_city."+d,"walking_city",new RouteRegistry.Address(d,66),false,false,()->"city"+n));}
        graph.registerRoute(new RouteRegistry.Route("ancient.down.25","mines.25","walking_city.26","entry",RouteRegistry.Direction.DESCEND,RouteRegistry.after("boss.great_autominer")));
        RouteRegistry.Context locked=new RouteRegistry.Context(){public boolean event(String s){return false;}public boolean visited(String s){return false;}public boolean unlocked(String s){return false;}};
        RouteRegistry.Context unlocked=new RouteRegistry.Context(){public boolean event(String s){return s.equals("boss.great_autominer");}public boolean visited(String s){return false;}public boolean unlocked(String s){return false;}};
        check(!graph.route("ancient.down.25").allowed(locked)&&graph.route("ancient.down.25").allowed(unlocked),"boss gate");
        check(graph.floor(new RouteRegistry.Address(29,66)).create().equals("city29"),"extended floor registration");
        System.out.println("Walking City: "+floors+" maps, "+doors+" sealed doors, "+checks+" checks passed");
    }
}
