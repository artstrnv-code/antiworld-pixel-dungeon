import com.shatteredpixel.shatteredpixeldungeon.items.AlchemistGunRules;
import com.shatteredpixel.shatteredpixeldungeon.items.AlchemistGunRules.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.TaintedRogueRules;
import java.util.*;
public class Alpha931Test {
    static int n;
    static void check(boolean ok){if(!ok)throw new AssertionError("Check "+(n+1));n++;}
    public static void main(String[] args){
        Set<Mix> found=new HashSet<>();
        for(Reagent a:Reagent.values())for(Reagent b:Reagent.values()){
            Mix m=AlchemistGunRules.mix(0,a,b);check(m!=null);check(m==AlchemistGunRules.mix(0,b,a));found.add(m);
        }
        check(found.size()==15);
        for(int t=0;t<=3;t++){
            Set<Mix> triple=new HashSet<>();
            for(Reagent a:Reagent.values())for(Reagent b:Reagent.values())for(Reagent c:Reagent.values()){
                Mix m=AlchemistGunRules.mix(t,a,b,c);
                check(m==AlchemistGunRules.mix(t,c,a,b));check(m==AlchemistGunRules.mix(t,b,a,c));if(m!=null)triple.add(m);
            }
            check(triple.size()==t);
            check(AlchemistGunRules.shots(true,t)==2*t);check(AlchemistGunRules.shots(false,t)==20);
        }
        check(AlchemistGunRules.mix(1,Reagent.GAS,Reagent.CORROSION,Reagent.PARALYSIS)==Mix.BLACK_CLOUDS);
        check(AlchemistGunRules.mix(2,Reagent.GAS,Reagent.CORROSION,Reagent.FIRE)==Mix.SUPERBOMB);
        check(AlchemistGunRules.mix(3,Reagent.GAS,Reagent.ICE,Reagent.FIRE)==Mix.ALL_ELEMENTS);
        check(TaintedRogueRules.START_CHARGES*TaintedRogueRules.TURNS_PER_CHARGE==48);
        check(TaintedRogueRules.RECHARGE_FACTOR==2f);check(TaintedRogueRules.hungerFactor(4)==2f);
        for(int p=1;p<=3;p++)check(Math.abs(TaintedRogueRules.meatFactor(p)-(1.15f+.05f*p))<.0001f);
        // Separate Integer instances reproduce the former identity-comparison failure.
        for(int tile:new int[]{0,127,128,200,511,1024,4095}){
            check(AlchemistGunRules.reachesTarget(Integer.valueOf(tile),tile));
            check(!AlchemistGunRules.reachesTarget(Integer.valueOf(tile+1),tile));
        }
        check(!AlchemistGunRules.reachesTarget(null,200));
        System.out.println("PASS "+n+" checks");
    }
}
