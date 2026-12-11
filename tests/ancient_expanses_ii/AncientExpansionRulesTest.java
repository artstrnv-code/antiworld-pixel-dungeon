import com.shatteredpixel.shatteredpixeldungeon.levels.*;
import java.util.*;

/** Runs without libGDX. Uses production geometry and pure encounter rules, not copies. */
public class AncientExpansionRulesTest {
    private static void check(boolean test,String msg){if(!test)throw new AssertionError(msg);}
    public static void main(String[] args){
        int count=0,euler=0,nonEuler=0,optional=0,withSpent=0,mixed=0;
        TreeSet<Integer> rooms=new TreeSet<>();
        for(int kind=0;kind<3;kind++)for(int i=0;i<1500;i++){
            long seed=i*104729L+3;RoomGraphAPI g=RoomGraphAPI.make(seed,kind);
            boolean[] reachable=g.reachableCells(g.entry,false,-1);
            check(reachable[g.exit],"exit disconnected: "+kind+":"+seed);
            for(int p:g.rooms)check(reachable[p],"room disconnected: "+kind+":"+seed);
            check(Arrays.equals(g.cells,RoomGraphAPI.make(seed,kind).cells),"seed not deterministic");
            for(int x=0;x<g.w;x++)check(g.cells[x]==0&&g.cells[x+(g.h-1)*g.w]==0,"outer wall");
            for(int y=0;y<g.h;y++)check(g.cells[y*g.w]==0&&g.cells[y*g.w+g.w-1]==0,"outer wall");
            if(kind==0){rooms.add(g.rooms.size());boolean w=false,s=false;for(int t:g.cells){w|=t==4||t==5;s|=t==7||t==8;}check(w&&s,"both liquid types");mixed++;}
            if(kind==2){if(g.hasEulerTrail())euler++;else nonEuler++;
                boolean[] safe=g.reachableCells(g.entry,true,-1);for(int p:g.rooms)if(!safe[p]){withSpent++;break;}
                boolean risk=false;for(int[] edge:g.edges)if(g.cells[edge[2]]==RoomGraphAPI.MAGMA){boolean[] open=g.reachableCells(g.entry,false,edge[2]);if(open[g.exit])for(int p:g.rooms)if(!open[p]){risk=true;break;}if(risk)break;}if(risk)optional++;
            }
            count++;
        }
        check(rooms.size()>5&&!rooms.equals(Set.of(9)),"fixed room counts");check(euler>0&&nonEuler>0,"missing graph types");check(optional>0&&withSpent>1000,"no meaningful one-use passages");
        int footprints=0;
        for(int size=2;size<=3;size++)for(int p=0;p<39*39;p++){
            int[] cells=AncientEncounterRules.footprint(39,39,p,size);
            if(cells.length>0){check(cells.length==size*size,"wrong size");Set<Integer> seen=new HashSet<>();for(int q:cells){check(q%39>0&&q%39<38&&q/39>0&&q/39<38,"invalid cell");check(seen.add(q),"duplicate footprint");}check(seen.contains(p),"anchor not occupied");}footprints++;
        }
        int hpCases=0;for(int hp=3;hp<=2000;hp++){
            int a=AncientEncounterRules.healthFloor(1,hp),b=AncientEncounterRules.healthFloor(2,hp);
            check(hp>a&&a>b&&b>0&&AncientEncounterRules.healthFloor(3,hp)==0,"phase thresholds");hpCases++;
        }
        int movementCases=0;for(boolean flying:new boolean[]{false,true})for(boolean miner:new boolean[]{false,true})for(int a=0;a<2;a++)for(int b=0;b<2;b++){
            check(AncientEncounterRules.wakesMagmaOnDeparture(a,b,flying,miner)==(a!=b&&!flying&&!miner),"magma wake");movementCases++;
        }
        System.out.println("Connected deterministic floors: "+count);
        System.out.println("Sewers with both liquids: "+mixed+"; variable rooms: "+rooms);
        System.out.println("Mine abstract graphs: Euler "+euler+", non-Euler "+nonEuler);
        System.out.println("Mines with at least one inaccessible room after all magma wakes: "+withSpent);
        System.out.println("Mines with an optional room isolated by a spent gate (exit still reachable): "+optional);
        System.out.println("Footprint cases: "+footprints+"; HP threshold cases: "+hpCases+"; movement cases: "+movementCases);
    }
}
