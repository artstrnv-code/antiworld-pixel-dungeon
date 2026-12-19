import com.shatteredpixel.shatteredpixeldungeon.actors.hero.ArchaeologistRules;
public class ArchaeologistRulesTest {
    private static int checks;
    private static void check(boolean ok){checks++;if(!ok)throw new AssertionError("check "+checks);}
    public static void main(String[] args){
        for(int a=0;a<=4;a++)for(int b=0;b<=2;b++){
            check(ArchaeologistRules.capacity(false,a,b)==8+a+2*b);
            check(ArchaeologistRules.capacity(true,a,b)==32+a+2*b);
        }
        for(int hp=1;hp<=100;hp++)for(int d=0;d<=hp;d++){
            check(ArchaeologistRules.damageTriggers(false,false,d,hp)==(d>0&&4*d>=hp));
            check(ArchaeologistRules.damageTriggers(false,true,d,hp)==(d>0));
            check(!ArchaeologistRules.damageTriggers(true,false,d,hp));
        }
        for(int n=0;n<=40;n++)for(int t=0;t<=3;t++)check(ArchaeologistRules.retention(n,t)==n*(t==0?0:5+5*t)/100);
        for(int t=0;t<=2;t++)check(ArchaeologistRules.demonismChance(t)==10*t);
        for(int t=0;t<=3;t++)check(ArchaeologistRules.trialChance(t)==10*t);
        check(ArchaeologistRules.atLimit(8,8));check(!ArchaeologistRules.atLimit(7,8));
        System.out.println("PASS ArchaeologistRules: "+checks+" checks");
    }
}
