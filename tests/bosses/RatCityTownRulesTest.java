import com.shatteredpixel.shatteredpixeldungeon.levels.RegionRooms;
import com.shatteredpixel.shatteredpixeldungeon.levels.RatCityRules;
import java.util.*;
import java.util.function.Supplier;

/** Tests the actual standalone rule helpers used by the new town and its shop. */
public class RatCityTownRulesTest {
    private static int checks=0;
    private static void check(boolean condition,String label){checks++;if(!condition)throw new AssertionError(label);}
    public static void main(String[] args){
        for(int depth=6;depth<=9;depth++)check(RatCityRules.mobLimit(depth)==2*(5+depth%5),"mob limit by depth");
        check(RatCityRules.respawnCooldown(50)==20,"2.5x spawn frequency");
        check(RatCityRules.respawnCooldown(25)==10,"preserve cooldown modifiers");
        check(RatCityRules.POTION_PRICE==600,"fixed shop price");
        int stocked=0;
        for(int i=0;i<RatCityRules.POTION_ROLL_BOUND;i++)if(RatCityRules.stocksPotion(i))stocked++;
        check(stocked==1 && RatCityRules.POTION_ROLL_BOUND==5,"20% stock chance");
        List<Supplier<? extends Integer>> pool=Arrays.asList(()->1,()->2,()->3,()->4,()->5,()->6);
        Set<Integer> seen=new HashSet<>();
        for(int seed=0;seed<128;seed++){
            Random rng=new Random(seed);ArrayList<Integer> a=new ArrayList<>();
            RegionRooms.add(a,4,pool,rng::nextInt);
            check(a.size()==4 && new HashSet<>(a).size()==4,"without replacement");
            seen.addAll(a);
            Random same=new Random(seed);ArrayList<Integer> b=new ArrayList<>();
            RegionRooms.add(b,4,pool,same::nextInt);
            check(a.equals(b),"deterministic selection");
        }
        check(seen.size()==6,"all pool entries accessible");
        List<Integer> result=new ArrayList<>();RegionRooms.add(result,10,pool,n->0);
        check(result.size()==pool.size(),"pool exhaustion terminates");
        System.out.println("PASS "+checks+" new town-rule checks");
    }
}
