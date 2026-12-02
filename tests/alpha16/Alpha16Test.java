import com.shatteredpixel.shatteredpixeldungeon.content.InfinityRules;
public class Alpha16Test {
 private static int checks;
 private static void eq(int a,int b){checks++;if(a!=b)throw new AssertionError(a+" != "+b);}
 public static void main(String[] args){
  for(int base=1;base<=1000;base++)for(int cycle=0;cycle<=12;cycle++){
   long expected=base;for(int i=0;i<cycle;i++)expected=Math.min(100000000L,expected*5L);
   eq(InfinityRules.scale(base,cycle),(int)expected);
  }
  eq(InfinityRules.scale(1,Integer.MAX_VALUE),100000000);eq(InfinityRules.scale(0,999),0);eq(InfinityRules.next(Integer.MAX_VALUE),Integer.MAX_VALUE);eq(InfinityRules.next(0),1);
  System.out.println("PASS "+checks+" checks");
 }
}
