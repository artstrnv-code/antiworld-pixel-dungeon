import com.shatteredpixel.shatteredpixeldungeon.meta.*;
import com.shatteredpixel.shatteredpixeldungeon.content.GreatRecipeMatch;
import java.util.*;
public class HardRewardRulesTest {
    static int checks;
    static void check(boolean value){checks++;if(!value)throw new AssertionError("check "+checks);}
    public static void main(String[] args){
        MetaProgress p=new MetaProgress();Map<String,String> rules=new LinkedHashMap<>();
        String[] bosses={"goo","ice_golem","tengu","harikoto","dm300","dwarf_king","yog"};
        for(String boss:bosses){String id="hard."+boss;rules.put(id,boss);p.registerUnlock(HardRewardRules.unlock(id,boss));}
        for(String boss:bosses){String id="hard."+boss;
            p.record(new MetaProgress.Event("boss."+boss,"warrior",MetaProgress.Difficulty.NORMAL,true));check(!p.isUnlocked(id));
            p.record(new MetaProgress.Event("boss."+boss,"warrior",MetaProgress.Difficulty.HARD,false));check(!p.isUnlocked(id));
        }
        check(HardRewardRules.migrate(p,rules,Set.of("goo","yog","multirat")).size()==2);
        check(p.isUnlocked("hard.goo"));check(p.isUnlocked("hard.yog"));check(!p.isUnlocked("hard.dm300"));
        check(HardRewardRules.migrate(p,rules,Set.of("goo","yog")).isEmpty());
        for(String boss:bosses){p.record(new MetaProgress.Event("boss."+boss,"warrior",MetaProgress.Difficulty.HARD,true));check(p.isUnlocked("hard."+boss));}
        Class<?>[] types={String.class,Integer.class,Long.class,Double.class,Float.class,Byte.class};int[] qty={1,1,1,1,1,1};
        check(GreatRecipeMatch.matches(types,qty,List.of(types),List.of(1,1,1,1,1,1)));
        check(!GreatRecipeMatch.matches(types,qty,List.of(String.class,Integer.class,Long.class,Double.class,Float.class),List.of(1,1,1,1,1)));
        check(!GreatRecipeMatch.matches(types,qty,List.of(String.class,Integer.class,Long.class,Double.class,Float.class,String.class),List.of(1,1,1,1,1,1)));
        check(!GreatRecipeMatch.matches(types,qty,List.of(types),List.of(1,1,1,1,1,2)));
        check(GreatRecipeMatch.matches(new Class<?>[]{String.class},new int[]{2},List.of(String.class,String.class),List.of(1,1)));
        check(GreatRecipeMatch.matches(new Class<?>[]{String.class},new int[]{2},List.of(String.class),List.of(2)));
        check(!GreatRecipeMatch.matches(new Class<?>[]{String.class},new int[]{2},List.of(String.class),List.of(1)));
        check(!GreatRecipeMatch.matches(new Class<?>[]{String.class},new int[]{2},List.of(String.class),List.of(3)));
        check(!GreatRecipeMatch.matches(new Class<?>[]{String.class},new int[]{2},List.of(String.class,String.class),List.of(0,2)));
        check(!GreatRecipeMatch.matches(new Class<?>[]{String.class},new int[]{2},List.of(String.class,Integer.class),List.of(2,1)));
        System.out.println("PASS "+checks+" checks");
    }
}
