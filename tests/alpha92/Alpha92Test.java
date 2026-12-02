import com.shatteredpixel.shatteredpixeldungeon.actors.hero.TaintedMageRules;

/** Standalone numeric contract; deliberately not a substitute for integration tests. */
public class Alpha92Test {
    static int checks;
    static void eq(float actual,float expected){checks++;if(Math.abs(actual-expected)>0.0001f)throw new AssertionError(actual+" != "+expected);}
    static void yes(boolean value){checks++;if(!value)throw new AssertionError("check "+checks);}
    public static void main(String[] args){
        eq(TaintedMageRules.slots(false),2);eq(TaintedMageRules.slots(true),3);
        eq(TaintedMageRules.crossCharge(0),0);eq(TaintedMageRules.crossCharge(1),.5f);eq(TaintedMageRules.crossCharge(2),1);eq(TaintedMageRules.crossCharge(3),1.33f);
        for(int count=0;count<=12;count++)for(int points=0;points<=3;points++){
            eq(TaintedMageRules.damage(count,points),points>=1?1+.1f*count:1);
            eq(TaintedMageRules.recharge(count,points),points>=2?1+.1f*count:1);
        }
        for(int cost=-2;cost<=120;cost++)eq(TaintedMageRules.resinChance(cost),Math.min(1,(Math.max(0,cost)+1)/100f));
        eq(TaintedMageRules.trinketCap(false),3);eq(TaintedMageRules.trinketCap(true),4);
        eq(TaintedMageRules.potionBonus(0),0);eq(TaintedMageRules.potionBonus(1),.1f);eq(TaintedMageRules.potionBonus(2),.2f);
        eq(TaintedMageRules.hourglassSpeed(false),1.5f);eq(TaintedMageRules.hourglassSpeed(true),2f);
        yes(!TaintedMageRules.safePrick(4,10));yes(TaintedMageRules.safePrick(5,10));yes(!TaintedMageRules.safePrick(5,11));yes(TaintedMageRules.safePrick(6,11));
        eq(TaintedMageRules.ENERGY_PERIOD,50);
        eq(TaintedMageRules.MOVE_SPEED,1.15f);
        eq(TaintedMageRules.ATTACK_SPEED,1.20f);
        eq(TaintedMageRules.ACCURACY,1.10f);
        eq(1/TaintedMageRules.ATTACK_SPEED,5f/6f);
        eq(TaintedMageRules.POISON_DURATION,3f);
        eq(TaintedMageRules.CHILL_DURATION,3f);
        int[] counts=new int[4];
        for(int roll=0;roll<10;roll++) {
            TaintedMageRules.BloodEffect e=TaintedMageRules.bloodEffect(roll);
            counts[e.ordinal()]++;
            yes(e==(roll<3?TaintedMageRules.BloodEffect.BURN:roll<6?TaintedMageRules.BloodEffect.POISON:roll<9?TaintedMageRules.BloodEffect.CHILL:TaintedMageRules.BloodEffect.NONE));
        }
        eq(counts[0],3);eq(counts[1],3);eq(counts[2],3);eq(counts[3],1);
        for(int invalid:new int[]{-1,10}) {
            boolean rejected=false;
            try { TaintedMageRules.bloodEffect(invalid); } catch(IllegalArgumentException e) { rejected=true; }
            yes(rejected);
        }
        System.out.println("PASS "+checks+" checks");
    }
}
