import com.shatteredpixel.shatteredpixeldungeon.difficulty.HardRules;
public class HardRulesTest {
 static void check(boolean b){if(!b)throw new AssertionError();}
 public static void main(String[] args){
  check(HardRules.count(10,true)==12);check(HardRules.count(10,false)==10);
  check(HardRules.stat(100,true)==110);check(HardRules.stat(100,false)==100);
  check(HardRules.miniDamage(100)==5);check(HardRules.miniDamage(3)==3);check(HardRules.miniDamage(0)==0);
  for(long seed=0;seed<1000;seed++) for(boolean strength:new boolean[]{true,false}){
   var floors=HardRules.extraFloors(seed,strength);check(floors.size()==2||floors.size()==3);check(floors.equals(HardRules.extraFloors(seed,strength)));
   for(int d:floors)check(d>=2&&d<25&&d%5!=0);
  }
  int[] masks={1,2,4,8,16,32,64,128,256};
  for(int old=0;old<512;old++){int result=HardRules.extraChallenges(old,masks,42);check((result&old)==old);check(Integer.bitCount(result)==Math.min(9,Integer.bitCount(old)+3));}
  System.out.println("HardRulesTest passed (2000 generation cases, 512 challenge masks)");
 }
}