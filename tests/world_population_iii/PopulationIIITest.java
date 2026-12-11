import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.world.PopulationIIIRules;
import com.shatteredpixel.shatteredpixeldungeon.levels.BonusLayout;
import java.util.Arrays;
public class PopulationIIITest {
    private static int count;
    private static void check(boolean condition){count++;if(!condition)throw new AssertionError("case "+count);}
    public static void main(String[] args){
        for(int m=0;m<1440;m++)check(PopulationIIIRules.solarStart(m/60,m%60)==(m>=719&&m<=721));
        for(int mask=0;mask<8192;mask++)check(PopulationIIIRules.exactChallenges(mask,73)==(mask==73));
        for(int day=1;day<=366;day++){check(!PopulationIIIRules.laterDay(2026000+day,2026000+day));check(PopulationIIIRules.laterDay(2026000+day,2027000+day));}
        check(!PopulationIIIRules.laterDay(0,2026001));
        for(int level=1;level<=30;level++){
            check(PopulationIIIRules.shadowHP(level)==8+3*level);
            check(PopulationIIIRules.shadowAttack(level)==5+level);
            check(PopulationIIIRules.shadowDefense(level)==3+level);
            check(PopulationIIIRules.shadowMaxDamage(level)>=PopulationIIIRules.shadowMinDamage(level));
        }
        for(int bonus=0;bonus<=20;bonus++)for(int dmg=0;dmg<=100;dmg++)check(PopulationIIIRules.pendantDamage(dmg,bonus)==Math.round(dmg*(1f+.11f*bonus)));
        for(int seed=0;seed<1000;seed++)for(boolean flesh:new boolean[]{false,true}){
            var l=BonusLayout.layout(flesh,seed);check(l.cells.length==45*37);check(l.rooms.length==l.cells.length);
            check(Arrays.equals(l.cells,BonusLayout.create(flesh,seed)));
            for(int c=0;c<l.rooms.length;c++)if(l.rooms[c]>0)check(l.cells[c]!=BonusLayout.WALL);
        }
        System.out.println("Population III rule and geometry checks: "+count);
    }
}
