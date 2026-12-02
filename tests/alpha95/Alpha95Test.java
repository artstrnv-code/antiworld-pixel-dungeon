import com.shatteredpixel.shatteredpixeldungeon.actors.hero.MechanicalRules;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.MyceliumRules;
import java.util.Arrays;
public class Alpha95Test {
    static int checks;
    static void check(boolean value){checks++; if(!value) throw new AssertionError("check "+checks);}
    public static void main(String[] args){
        check(Arrays.equals(MechanicalRules.price(0,1),MechanicalRules.price(4,1)));
        check(Arrays.equals(MechanicalRules.price(1,1),new int[]{5,0,2,5}));
        check(Arrays.equals(MechanicalRules.price(2,1),new int[]{3,2,0,3}));
        check(Arrays.equals(MechanicalRules.price(3,1),new int[]{2,0,3,2}));
        for(int n=1;n<=100;n++){
            check(MechanicalRules.cost(n)==(int)Math.ceil(Math.pow(n,1.6)));
            check(MechanicalRules.cost(n+1)>MechanicalRules.cost(n));
            check(MechanicalRules.price(6,n)[2]==MechanicalRules.cost(n));
            check(MechanicalRules.price(7,n)[1]==MechanicalRules.cost(n));
        }
        check(MechanicalRules.strengthAllowed(19));check(!MechanicalRules.strengthAllowed(20));
        check(MechanicalRules.weaponBonus(1,0)==1);check(MechanicalRules.weaponBonus(5,3)>MechanicalRules.weaponBonus(1,0));
        check(MechanicalRules.risk(2)==2.25f);
        check(MyceliumRules.sporeDamage(699)==1);check(MyceliumRules.sporeDamage(700)==2);
        check(!MyceliumRules.lazyEligible(true,99,99));check(MyceliumRules.lazyEligible(false,1,1));
        for(int n=0;n<=500;n++){
            check(MyceliumRules.lazyProbability(n)<=.03f);
            check(MyceliumRules.lazyProbability(n)>=0);
            check(MyceliumRules.risk(n,2)<=MyceliumRules.risk(n,0));
        }
        System.out.println("ALPHA95: "+checks+" assertions passed");
    }
}
