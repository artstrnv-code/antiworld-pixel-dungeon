import com.shatteredpixel.shatteredpixeldungeon.actors.hero.TaintedRules;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.tainted.Crown33Rules;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.tainted.CrownRules;
public class Crown33RulesTest {
    static int checks;
    static void check(boolean b){if(!b)throw new AssertionError("check "+checks);checks++;}
    public static void main(String[] args){
        int[] costs={59,100,28,40,91,88};
        int[] actual={Crown33Rules.SPRING,Crown33Rules.SMELT,Crown33Rules.WELD,Crown33Rules.HERESY,Crown33Rules.BLOOD,Crown33Rules.INJECTION};
        for(int i=0;i<costs.length;i++){
            check(costs[i]==actual[i]);
            for(int j=0;j<=100;j++)check(CrownRules.affordable(j,actual[i])==(j>=costs[i]));
        }
        for(int i=0;i<1000;i++){
            check(Crown33Rules.potionCost(i,true)==Math.max(0,i-1));
            check(Crown33Rules.potionCost(i,false)==i);
        }
        for(int i=-20;i<=100;i++){
            check(Crown33Rules.smeltYield(i)==6+Math.max(0,i));
            check(Crown33Rules.injectionSurvives(i)==(i>=5));
        }
        for(int i=0;i<=200;i++){
            check(Math.abs(TaintedRules.trainingChance(i)-Math.max(.05,.4*Math.pow(.8,Math.max(0,i-10))))<1e-10);
            check(TaintedRules.trainingChance(i)>=.05);
            check(TaintedRules.trainingChance(i)>=TaintedRules.trainingChance(i+1));
        }
        for(int i=1;i<=30;i++){
            check(Crown33Rules.discipleHP(i)==12+2*i);
            check(Crown33Rules.discipleDamage(i)==2+i/3);
        }
        check(Crown33Rules.TURNS==30);check(Crown33Rules.KILLS==5);
        System.out.println("ALPHA33: "+checks+" pure rule checks passed");
    }
}
