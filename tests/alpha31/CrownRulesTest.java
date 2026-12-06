import com.shatteredpixel.shatteredpixeldungeon.actors.hero.RouteMemory;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.tainted.CrownRules;
import java.util.*;
public class CrownRulesTest {
    private static int checks;
    private static void check(boolean ok){checks++;if(!ok)throw new AssertionError("check "+checks);}
    public static void main(String[] args){
        int[] costs={75,100,49,43,65,73};
        int[] actual={CrownRules.THROW_COST,CrownRules.TRAIN_COST,CrownRules.CHAIN_COST,CrownRules.VESPENE_COST,CrownRules.BLADE_COST,CrownRules.TABLET_COST};
        check(Arrays.equals(costs,actual));
        for(int cost:costs)for(int q=0;q<=1000;q++)check(CrownRules.affordable(q/10f,cost)==(q>=cost*10));
        for(int level=1;level<=100;level++)check(CrownRules.bladeBonus(level)==5+level);
        for(int q=0;q<=100;q++)for(int t=0;t<=100;t++){
            float x=CrownRules.recharge(q,t,1);check(x>=q&&x<=100);check(Math.abs(x-Math.min(100,q+.2*t))<.0001);
        }
        check(CrownRules.CHAIN_TURNS==20);check(CrownRules.BLADE_TURNS==20);
        check(CrownRules.recharge(99,10,2)==100);check(CrownRules.recharge(42,0,2)==42);
        RouteMemory m=new RouteMemory();boolean[] visible=new boolean[100];
        m.begin(50);m.observe(9,10);check(m.threats(11,visible,Collections.emptySet()).contains(9));
        check(m.threats(14,visible,Collections.emptySet()).contains(9));check(!m.threats(15,visible,Collections.emptySet()).contains(9));
        m.observe(9,16);visible[9]=true;check(!m.threats(16,visible,Collections.emptySet()).contains(9));
        m.observe(9,17);check(m.threats(17,visible,Collections.singleton(9)).contains(9));
        check(m.accept(1,2));check(m.accept(2,1));check(!m.accept(1,2));m.newGoal();m.begin(50);check(m.accept(1,2));
        m.begin(60);check(m.accept(1,2));check(!m.accept(1,2));
        System.out.println("Crown/route checks: "+checks);
    }
}
