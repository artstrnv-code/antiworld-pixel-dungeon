import com.shatteredpixel.shatteredpixeldungeon.levels.LootPackingPlan;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.world.HospitalityRules;
import java.util.*;
public final class WorldPopulationRulesTest {
    private static int checks;
    private static void check(boolean b){checks++;if(!b)throw new AssertionError("check "+checks);}
    private static int packing(int n,Random r){
        int[] positions=new int[n],sizes=new int[n],ranks=new int[n];int w=60;
        ArrayList<Integer> cells=new ArrayList<>();for(int i=0;i<3600;i++)cells.add(i);Collections.shuffle(cells,r);
        int total=0,rooms=0;for(int i=0;i<n;i++){positions[i]=cells.get(i);sizes[i]=1+r.nextInt(5);ranks[i]=r.nextInt(2);if(ranks[i]==0)rooms++;total+=sizes[i];}
        int[] dest=LootPackingPlan.plan(positions,sizes,ranks,w);check(dest.length==n);check(Arrays.equals(dest,LootPackingPlan.plan(positions,sizes,ranks,w)));
        int[] loads=new int[n];int retained=0,indoor=0;
        for(int i=0;i<n;i++){check(dest[i]>=0&&dest[i]<n);check(dest[dest[i]]==dest[i]);loads[dest[i]]+=sizes[i];if(dest[i]==i){retained++;if(ranks[i]==0)indoor++;}}
        check(retained==(n+3)/4);check(indoor==Math.min(rooms,retained));check(Arrays.stream(loads).sum()==total);
        return retained;
    }
    public static void main(String[] args){
        check(HospitalityRules.meal(true,false)==1);check(HospitalityRules.meal(false,true)==2);check(HospitalityRules.meal(true,true)==3);check(HospitalityRules.meal(false,false)==2);
        for(boolean gifted:new boolean[]{false,true})for(boolean ate:new boolean[]{false,true})for(int n=0;n<5;n++){
            HospitalityRules.Pickup result=HospitalityRules.pickup(gifted,ate,n);
            check(result==(!gifted||!ate?HospitalityRules.Pickup.TAKE_AND_ANGER:n<2?HospitalityRules.Pickup.WARN:HospitalityRules.Pickup.EXPEL));
        }
        Random r=new Random(1739);check(packing(30,r)==8);check(packing(0,r)==0);
        for(int i=0;i<1000;i++)packing(r.nextInt(100),r);
        System.out.println("1002 loot scenarios (30 ordinary heaps -> 8 containers), 24 hospitality checks; total assertions: "+checks);
    }
}
