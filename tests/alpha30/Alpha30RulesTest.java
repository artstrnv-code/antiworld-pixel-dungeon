import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Alpha30Rules;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.MyceliumRules;
public class Alpha30RulesTest {
    static int checks;
    static void check(boolean b){checks++;if(!b)throw new AssertionError("check "+checks);}
    static void eq(float a,float b){check(Math.abs(a-b)<.00001f);}
    public static void main(String[] args){
        for(int level=0;level<=10;level++)eq(Alpha30Rules.jumpDamage(level),2+level);
        for(int i=0;i<=3;i++){eq(Alpha30Rules.mushroomHP(i),i==0?0:1<<(i-1));eq(Alpha30Rules.ammunition(i),.12f*i);eq(Alpha30Rules.poisonTicks(i),i==0?0:2*i-1);}
        for(int rank=0;rank<=3;rank++){int rats=0,gnolls=0;for(int i=0;i<10000;i++){int kind=Alpha30Rules.hiveKind(rank,(i+.5f)/10000f);if(kind==1)rats++;if(kind==2)gnolls++;check(MyceliumRules.kind(30,i/10000f)==0);}eq(rats,500*rank);eq(gnolls,500*Math.max(0,rank-1));}
        for(int i=0;i<=100;i++){eq(Alpha30Rules.permanentDamage(i),i/5);check(Alpha30Rules.fuseRate(i+1)>=Alpha30Rules.fuseRate(i));}
        eq(Alpha30Rules.largeChance(1),.25f);eq(Alpha30Rules.largeChance(2),.40f);eq(Alpha30Rules.largeChance(3),.60f);eq(Alpha30Rules.cleaver(1),1.25f);eq(Alpha30Rules.cleaver(2),1.5f);eq(Alpha30Rules.steamDamage(1),4);eq(Alpha30Rules.steamDamage(2),6);eq(Alpha30Rules.bytecodeInterval(1),100);eq(Alpha30Rules.bytecodeInterval(2),50);eq(Alpha30Rules.swarmFactor(1),.75f);eq(Alpha30Rules.swarmFactor(2),.5f);
        System.out.println("ALPHA30 rule checks: "+checks);
    }
}
