import com.shatteredpixel.shatteredpixeldungeon.actors.hero.*;
import com.shatteredpixel.shatteredpixeldungeon.scenes.HazardTapTracker;
import com.watabou.utils.PathFinder;
import java.util.*;

/** Standalone routing and input tests; no graphics, network, or game assets. */
public class HazardNavigationTest {
    static int checks;
    static void check(boolean condition, String label) {
        checks++;
        if (!condition) throw new AssertionError(label);
    }
    static PathFinder.Path route(int w, int h, int start, int goal, boolean[] walk, boolean[] danger, boolean force, boolean approach) {
        return HazardEscapePolicy.find(w,h,start,goal,walk,danger,force,approach);
    }
    static boolean[] bits(String s, char c) {
        boolean[] result=new boolean[s.length()];
        for(int i=0;i<s.length();i++) result[i]=s.charAt(i)==c;
        return result;
    }
    static boolean[] full(int n) { boolean[] r=new boolean[n];Arrays.fill(r,true);return r; }
    static void corridorTests() {
        boolean[] walk=full(5);
        boolean[] danger=bits(".DDD.",'D');
        check(route(5,1,0,4,walk,danger,false,false)==null,"HDDD0 rejected");
        check(route(5,1,0,4,walk,danger,true,false).equals(Arrays.asList(1,2,3,4)),"forced HDDD0");
        danger=bits("DDDD.",'D');
        check(route(5,1,2,4,walk,danger,false,false).equals(Arrays.asList(3,4)),"DDHD0 escape");
        check(route(5,1,0,4,walk,danger,false,false).equals(Arrays.asList(1,2,3,4)),"multi-step escape");
        danger=bits("DD.D.",'D');
        check(route(5,1,0,4,walk,danger,false,false)==null,"no re-entry after exit");
        check(route(5,1,1,2,walk,danger,false,false).equals(Arrays.asList(2)),"direct exit");
        check(route(5,1,2,3,walk,danger,false,false)==null,"automatic last step into danger forbidden");
        check(route(5,1,2,3,walk,danger,true,false).equals(Arrays.asList(3)),"confirmed goal danger");
        walk[3]=false;
        check(route(5,1,0,4,walk,danger,true,false)==null,"override cannot cross wall/pit/occupied tile");
        check(route(5,1,2,3,walk,danger,true,false)==null,"override cannot enter blocked goal");
        check(route(5,1,0,3,walk,danger,true,true).getLast()==3,"virtual interaction target");
        // A diagonal between opposing map edges must not be created by index wrap.
        check(route(4,2,3,4,bits("...XX...",'X'),new boolean[8],true,false)==null,"no edge wrap");
    }
    static void detourTests() {
        int w=9,h=7,start=3*w+1,goal=3*w+7;
        boolean[] walk=full(w*h), danger=new boolean[w*h];
        // The direct route enters three additional dangerous cells. A longer safe
        // detour is preferable, even when leaving the cloud takes a diagonal.
        for(int y=1;y<=5;y++)for(int x=1;x<=4;x++)danger[y*w+x]=true;
        PathFinder.Path escape=route(w,h,start,goal,walk,danger,false,false);
        check(escape!=null&&!danger[escape.getFirst()],"exit immediately despite longer safe route");
        check(route(w,h,start,goal,walk,danger,true,false).size()==6,"forced route shortest");
        boolean[] original=walk.clone(), originalDanger=danger.clone();
        route(w,h,start,goal,walk,danger,false,false);
        check(Arrays.equals(original,walk)&&Arrays.equals(originalDanger,danger),"masks immutable");
        // Replanning after a new hazard spreads into the remaining route.
        int pos=escape.getFirst();
        danger[escape.get(1)]=true;
        PathFinder.Path changed=route(w,h,pos,goal,walk,danger,false,false);
        check(changed!=null&&!danger[changed.getFirst()],"replan avoids new hazard");
    }
    static void inputTests() {
        HazardTapTracker t=new HazardTapTracker();long m=1_000_000L;
        check(!t.tap(4,0,true),"first tap normal");
        check(t.tap(4,200*m,false),"second tap while actor busy");
        check(t.tap(4,400*m,true),"third tap confirmed");
        check(!t.tap(5,500*m,true),"new goal normal");
        check(!t.tap(5,851*m,true),"timeout");
        check(t.tap(5,1201*m,true),"350ms inclusive");
        t.reset();check(!t.tap(5,1250*m,true),"reset clears previous target");
        t.reset();check(!t.tap(7,1300*m,false)&&!t.tap(7,1350*m,true),"busy first tap doesn't arm");
        HeroAction.Move a=new HeroAction.Move(10);a.navigationInput(10,false,false);
        check(a.automaticNavigation(true),"last step remains automatic");
        check(!a.confirmHazardRoute(9)&&!a.hazardOverride(),"different destination cannot confirm");
        check(a.confirmHazardRoute(10)&&a.hazardOverride(),"running route confirmed");
        HeroAction.Move b=new HeroAction.Move(11);b.navigationInput(11,true,false);
        check(!b.hazardOverride()&&!b.automaticNavigation(true),"new adjacent action stays manual");
        check(b.automaticNavigation(false)&&b.automaticNavigation(true),"moving target does not restore manual exemption");
        check(new HeroAction.OpenChest(10).approachOnly()&&!new HeroAction.PickUp(10).approachOnly(),"interaction versus movement");
        RouteMemory r=new RouteMemory();r.begin(10,false);check(r.accept(1,2)&&!r.accept(1,2),"loop guard");
        r.begin(10,true);check(r.accept(1,2),"override resets loop guard");
        DangerMask mask=new DangerMask(5,1,4);mask.mark(4);
        check(mask.hazards()[4],"goal danger retained in new mask");
    }
    // Independent exhaustive relaxation oracle. The lexicographic pair is kept as
    // two integer arrays rather than the production priority-queue cost encoding.
    static int[] oracle(int w,int h,int start,int goal,boolean[] walk,boolean[] danger,boolean force,boolean approach) {
        int n=w*h, inf=1_000_000;
        if(!approach&&(!walk[goal]||(!force&&danger[goal])))return null;
        int[] risk=new int[n],len=new int[n];Arrays.fill(risk,inf);Arrays.fill(len,inf);risk[start]=len[start]=0;
        for(int iteration=0;iteration<n;iteration++){
            boolean changed=false;
            for(int a=0;a<n;a++)if(risk[a]!=inf&&a!=goal)for(int b=0;b<n;b++){
                if(a==b||Math.abs(a%w-b%w)>1||Math.abs(a/w-b/w)>1)continue;
                boolean virtual=approach&&b==goal;
                if(!walk[b]&&!virtual)continue;
                boolean bad=danger[b]&&!virtual;
                if(!force&&!danger[a]&&bad)continue;
                int nr=risk[a]+(!force&&bad?1:0),nl=len[a]+1;
                if(nr<risk[b]||nr==risk[b]&&nl<len[b]){risk[b]=nr;len[b]=nl;changed=true;}
            }
            if(!changed)break;
        }
        return risk[goal]==inf?null:new int[]{risk[goal],len[goal]};
    }
    static void randomized() {
        Random random=new Random(406);int w=8,h=6,n=w*h;
        for(int i=0;i<1600;i++){
            boolean[] walk=new boolean[n],danger=new boolean[n];
            for(int p=0;p<n;p++){walk[p]=random.nextInt(4)!=0;danger[p]=random.nextBoolean();}
            int start=random.nextInt(n),goal=random.nextInt(n-1);if(goal>=start)goal++;
            for(boolean force:new boolean[]{false,true})for(boolean approach:new boolean[]{false,true}){
                PathFinder.Path path=route(w,h,start,goal,walk,danger,force,approach);
                int[] expected=oracle(w,h,start,goal,walk,danger,force,approach);
                check((path==null)==(expected==null),"oracle reachability");
                if(path==null)continue;
                int prev=start,risk=0;
                for(int p:path){
                    boolean virtual=approach&&p==goal,bad=danger[p]&&!virtual;
                    check(p!=prev&&Math.abs(p%w-prev%w)<=1&&Math.abs(p/w-prev/w)<=1,"adjacent valid edge");
                    check(walk[p]||virtual,"physical passability");
                    check(force||danger[prev]||!bad,"no forbidden re-entry");
                    if(!force&&bad)risk++;
                    prev=p;
                }
                check(prev==goal&&risk==expected[0]&&path.size()==expected[1],"optimal risk and length");
            }
        }
    }
    static void nativeCompatibility() {
        int w=12,h=10;PathFinder.setMapSize(w,h);Random r=new Random(92);
        for(int trial=0;trial<500;trial++){
            boolean[] walk=new boolean[w*h];
            for(int y=1;y<h-1;y++)for(int x=1;x<w-1;x++)walk[y*w+x]=r.nextInt(4)!=0;
            int start=w+1,goal=(h-2)*w+w-2;walk[start]=walk[goal]=true;
            check(Objects.equals(route(w,h,start,goal,walk,new boolean[w*h],false,false),PathFinder.find(start,goal,walk)),"native route unchanged without danger");
        }
    }
    public static void main(String[] args) {
        corridorTests();detourTests();inputTests();randomized();nativeCompatibility();
        System.out.println("HazardNavigationTest: "+checks+" checks passed (6400 randomized mode/map cases, 500 native comparisons)");
    }
}
