import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.tainted.Crown32Rules;
import java.util.*;

/** Standalone Java 11 regression test for the new pure rules. */
public class Crown32RulesTest {
    private static int checks;
    static void check(boolean ok,String reason){checks++;if(!ok)throw new AssertionError(reason);}
    static Set<Integer> independent(int w,int h,int start,boolean[] open){
        Set<Integer> result=new HashSet<>();if(!open[start])return result;result.add(start);
        boolean again=true;while(again){again=false;for(int p=0;p<open.length;p++)if(open[p]&&!result.contains(p))for(int q:new ArrayList<>(result))if(Math.abs(p%w-q%w)+Math.abs(p/w-q/w)==1){result.add(p);again=true;break;}}
        return result;
    }
    public static void main(String[] args){
        check(Crown32Rules.BLOOD_COST==90&&Crown32Rules.MEAT_COST==14&&Crown32Rules.WIND_COST==51,"rogue costs");
        check(Crown32Rules.THORN_COST==35&&Crown32Rules.BOMB_COST==81&&Crown32Rules.RUSH_COST==48,"huntress costs");
        check(Crown32Rules.BOMB_TURNS==10&&Crown32Rules.MEAT_TURNS==2,"timings");
        boolean[] map=new boolean[21];Arrays.fill(map,true);for(int y=0;y<3;y++)map[3+7*y]=false;
        check(Crown32Rules.connected(7,3,0,map).size()==9,"closed wall/door separates areas");
        map[10]=true;check(Crown32Rules.connected(7,3,0,map).size()==19,"open door connects both areas");
        check(Crown32Rules.connected(2,2,0,new boolean[]{true,false,false,true}).equals(List.of(0)),"no diagonal leak");
        check(Crown32Rules.connected(2,2,0,new boolean[4]).isEmpty(),"invalid origin");
        Random rng=new Random(32);
        for(int i=0;i<800;i++){
            int w=2+rng.nextInt(9),h=2+rng.nextInt(9);boolean[] open=new boolean[w*h];for(int p=0;p<open.length;p++)open[p]=rng.nextBoolean();int start=rng.nextInt(open.length);
            List<Integer> found=Crown32Rules.connected(w,h,start,open);Set<Integer> unique=new HashSet<>(found);
            check(unique.size()==found.size(),"no duplicate fungus cells");check(unique.equals(independent(w,h,start,open)),"connected area matches independent implementation");
        }
        int w=11;
        for(int a=0;a<w*w;a++)for(int b=0;b<w*w;b++){
            List<Integer> line=Crown32Rules.line(w,a,b);
            check(line.get(0)==a&&line.get(line.size()-1)==b,"endpoints");
            check(line.size()==1+Math.max(Math.abs(a%w-b%w),Math.abs(a/w-b/w)),"short straight line");
            for(int j=1;j<line.size();j++){int p=line.get(j),q=line.get(j-1);check(Math.max(Math.abs(p%w-q%w),Math.abs(p/w-q/w))==1,"consecutive cells");}
        }
        for(int l=1;l<=30;l++)check(Crown32Rules.windDamage(l)==12+2*l,"wind level scaling");
        System.out.println("Crown32Rules checks passed: "+checks);
    }
}
