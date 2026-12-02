import com.shatteredpixel.shatteredpixeldungeon.levels.RatCityLayout;
import com.shatteredpixel.shatteredpixeldungeon.bosses.RicochetPath;
import com.shatteredpixel.shatteredpixeldungeon.routes.*;
import java.util.*;
public class RatCityMechanicsTest {
    private static int n;
    private static void check(boolean b,String label){if(!b)throw new AssertionError(label);n++;}
    private static void connected(RatCityLayout m){
        boolean[] seen=new boolean[m.tiles.length];ArrayDeque<Integer> q=new ArrayDeque<>();q.add(m.entry);seen[m.entry]=true;
        while(!q.isEmpty()){int p=q.remove();for(int d:new int[]{1,-1,m.width,-m.width}){
            int v=p+d;if(v<0||v>=seen.length||Math.abs(v%m.width-p%m.width)+Math.abs(v/m.width-p/m.width)!=1)continue;
            if(!seen[v]&&m.walkable(v)){seen[v]=true;q.add(v);}
        }}
        boolean all=true;int wood=0,stone=0,pits=0;
        for(int p=0;p<seen.length;p++){
            if(m.walkable(p)&&!seen[p])all=false;
            if(m.tiles[p]==RatCityLayout.WOOD)wood++;
            if(m.tiles[p]==RatCityLayout.STONE)stone++;
            if(m.tiles[p]==RatCityLayout.CHASM)pits++;
        }
        check(all&&seen[m.exit]&&(m.future<0||seen[m.future])&&(m.boss<0||seen[m.boss]),"connected walkable platforms");
        check(wood>stone*5&&pits>wood,"dominant wood and chasm");
    }
    public static void main(String[] args){
        Set<Integer> hashes=new HashSet<>();for(int i=0;i<256;i++){
            RatCityLayout m=RatCityLayout.normal(i);connected(m);check(Arrays.equals(m.tiles,RatCityLayout.normal(i).tiles),"seed reproducibility");hashes.add(Arrays.hashCode(m.tiles));
        }
        check(hashes.size()==256,"varied maps");connected(RatCityLayout.arena());
        int w=11,h=11;boolean[] solid=new boolean[w*h];
        for(int y=0;y<h;y++)for(int x=0;x<w;x++)solid[x+y*w]=x==0||y==0||x==w-1||y==h-1;
        int from=3+3*w,target=7+5*w;RicochetPath.Shot shot=RicochetPath.find(w,h,solid,from,target);
        check(shot!=null,"bounce exists");check(shot.cells[shot.cells.length-1]==target,"ends at target");
        check(shot.bounce>=0&&shot.bounce<shot.cells.length-1,"single interior bounce");
        for(int p:shot.cells)check(!solid[p],"trajectory stays outside walls");
        check(RicochetPath.find(w,h,new boolean[w*h],from,target)==null,"requires wall");
        check(RicochetPath.find(w,h,solid,from,from)==null,"no self shot");
        // Validate actual registered links, not a parallel hand-written graph.
        RouteRegistry<String> g=new RouteRegistry<>();for(String s:List.of("sewers","caves",RatCityTopology.REGION))g.registerRegion(s);
        g.registerFloor(new RouteRegistry.Floor<>("sewers.5","sewers",new RouteRegistry.Address(5,0),true,false,()->"goo"));
        g.registerFloor(new RouteRegistry.Floor<>("caves.11","caves",new RouteRegistry.Address(11,0),false,true,()->"caves"));
        for(int d=6;d<=10;d++)g.registerFloor(new RouteRegistry.Floor<>(RatCityTopology.floor(d),RatCityTopology.REGION,new RouteRegistry.Address(d,2),d==10,false,()->"rat"));
        for(RouteRegistry.Route r:RatCityTopology.routes())g.registerRoute(r);
        RouteRun run=new RouteRun(x->false);
        check(!g.route(RatCityTopology.ENTRY).allowed(run),"goo gate");run.record("boss.ice_golem");check(g.route(RatCityTopology.ENTRY).allowed(run),"frozen gate");
        run.record("boss.goo");check(g.route(RatCityTopology.ENTRY).allowed(run),"normal sewer gate");
        check(!g.route(RatCityTopology.CAVES).allowed(run),"caves locked");run.record("boss.multirat");
        check(g.route(RatCityTopology.CAVES).allowed(run),"caves unlocked");check(g.route(RatCityTopology.CAVES_RETURN).allowed(run),"return from caves");
        for(int d=6;d<10;d++){
            check(g.route(RatCityTopology.down(d)).to.equals(RatCityTopology.floor(d+1)),"down route");
            check(g.route(RatCityTopology.up(d+1)).to.equals(RatCityTopology.floor(d)),"return route");
        }
        check(g.floor(new RouteRegistry.Address(11,2))==null,"no invented next floor");
        RouteRun copy=new RouteRun(x->false);copy.restore(run.events(),run.visits(),"");check(g.route(RatCityTopology.CAVES).allowed(copy),"boss gate survives saving");
        System.out.println("PASS "+n+" checks");
    }
}
