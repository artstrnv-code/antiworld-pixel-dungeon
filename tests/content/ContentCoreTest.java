import com.shatteredpixel.shatteredpixeldungeon.content.*;
import java.util.*;

public class ContentCoreTest {
    static int checks;
    static void check(boolean value, String desc) { if (!value) throw new AssertionError(desc); checks++; }
    static void bad(Runnable r) { try { r.run(); } catch (RuntimeException e) { checks++; return; } throw new AssertionError("expected rejection"); }
    static ContentRegistry.Entry<String,String> entry(String id, String pool, String unlock, int weight) {
        return new ContentRegistry.Entry<>(id,pool,unlock,weight,id,c->c.equals("active"));
    }
    public static void main(String[] args) {
        var reg = new ContentRegistry<String,String>();
        reg.register(entry("b","loot","open",50)); reg.register(entry("a","loot",null,50)); reg.register(entry("c","mob",null,10));
        bad(()->reg.register(entry("a","loot",null,1))); bad(()->entry("x/y","loot",null,1)); bad(()->entry("z","loot",null,0));
        bad(()->entry("z","loot",null,-1)); bad(()->entry("z","loot",null,1000001));
        check(reg.eligible("loot","inactive",x->true,e->true).isEmpty(),"condition");
        var locked = reg.eligible("loot","active",x->false,e->true);
        check(locked.size()==1 && locked.get(0).id.equals("a"),"locked filter");
        var options = reg.eligible("loot","active",x->true,e->true);
        check(options.size()==2 && options.get(0).id.equals("a") && options.get(1).id.equals("b"),"stable order");
        check(reg.eligible("loot","active",x->true,e->!e.id.equals("a")).size()==1,"unique filter");
        check(ContentRegistry.choose(options,100,0)==null,"native lower bound");
        check(ContentRegistry.choose(options,100,0.499999)==null,"native upper bound");
        check(ContentRegistry.choose(options,100,0.5).id.equals("a"),"first boundary");
        check(ContentRegistry.choose(options,100,0.75).id.equals("b"),"second boundary");
        check(ContentRegistry.choose(options,100,Math.nextDown(1.0)).id.equals("b"),"last boundary");
        check(ContentRegistry.choose(Collections.<ContentRegistry.Entry<String,String>>emptyList(),100,0)==null,"empty fallback");
        bad(()->ContentRegistry.choose(options,-1,0)); bad(()->ContentRegistry.choose(options,100,1)); bad(()->ContentRegistry.choose(options,100,Double.NaN));
        var run = new ContentRun(); run.begin(123,true,List.of("open"));
        check(run.unlocked("open") && !run.unlocked("missing"),"snapshot");
        check(run.consume("artifact.x") && !run.consume("artifact.x"),"unique");
        double a = run.next("item.x"); run.next("mob.y");
        double b = run.next("item.x"); check(a!=b,"stream advances");
        var restored = new ContentRun(); restored.restore(123,true,run.unlocks(),run.used(),run.counters());
        check(restored.unlocked("open") && restored.used("artifact.x"),"restored state");
        check(run.next("item.x")==restored.next("item.x"),"restored draw");
        check(run.next("mob.y")==restored.next("mob.y"),"restored separate draw");
        check(run.fixed("variant.floor",10)==restored.fixed("variant.floor",10),"fixed variant");
        check(run.fixed("variant.floor",10)!=run.fixed("variant.floor",11),"floor separation");
        var clean = new ContentRun(); clean.begin(123,true,List.of("open"));
        check(clean.next("item.x")==a && clean.next("item.x")==b,"stream independence");
        clean.begin(124,true,List.of()); check(clean.next("item.x")!=a,"seed separation");
        bad(()->restored.restore(123,true,new String[]{"a","a"},new String[0],new String[0]));
        bad(()->restored.restore(123,true,new String[0],new String[0],new String[]{"x=0"}));
        bad(()->restored.restore(123,true,new String[0],new String[0],new String[]{"x=1","x=2"}));
        bad(()->restored.restore(123,true,new String[0],new String[0],new String[]{"x=-1"}));
        bad(()->restored.restore(123,false,new String[]{"x"},new String[0],new String[0]));
        check(restored.unlocked("open") && restored.used("artifact.x"),"invalid restore transactional");
        restored.begin(123,false,List.of("open"));
        check(!restored.enabled() && !restored.unlocked("open") && !restored.consume("a") && restored.counters().length==0,"disabled");
        bad(()->restored.next("x"));
        restored.begin(123,true,List.of()); check(!restored.used("artifact.x") && !restored.unlocked("open"),"new run isolated");
        int[] freq = new int[3];
        for(int i=0;i<20000;i++){ var choice=ContentRegistry.choose(options,100,restored.next("stats")); freq[choice==null?0:choice.id.equals("a")?1:2]++; }
        check(Math.abs(freq[0]-10000)<350 && Math.abs(freq[1]-5000)<350 && Math.abs(freq[2]-5000)<350,"weighted distribution");
        var quarter = List.of(entry("x","loot",null,25)); // p=20%, not +30 percentage points
        check(ContentRegistry.choose(quarter,100,0.739999,30)==null,"vessel below 26% custom interval");
        check(ContentRegistry.choose(quarter,100,0.740001,30)!=null,"vessel above 26% threshold");
        check(ContentRegistry.choose(quarter,100,0.760001,20)!=null,"vessel +20% relative");
        check(ContentRegistry.choose(quarter,100,0.780001,10)!=null,"vessel +10% relative");
        check(ContentRegistry.choose(quarter,100,0.720001,40)!=null,"vessel +40% relative");
        check(ContentRegistry.choose(List.<ContentRegistry.Entry<String,String>>of(),100,0.99,40)==null,"vessel cannot create locked content");
        check(ContentRegistry.choose(options,0,0,40)!=null,"no native interval when native weight zero");
        check(ContentRegistry.choose(options,100,0,200)!=null,"boost saturates at 100%");
        int custom = 0;
        for (int i=0;i<10000;i++) if(ContentRegistry.choose(quarter,100,(i+0.5)/10000,30)!=null) custom++;
        check(custom==2600,"exact boosted distribution");
        check(AlphaBalance.skullCapacity(0)==2 && AlphaBalance.skullCapacity(10)==10,"skull capacity endpoints");
        for (int i=1;i<=10;i++) check(AlphaBalance.skullCapacity(i)>=AlphaBalance.skullCapacity(i-1),"capacity monotonic");
        check(AlphaBalance.skullLevelCost(0)==30 && AlphaBalance.skullLevelCost(9)==120,"level threshold");
        check(AlphaBalance.SKULL_CHARGE_DAMAGE==10,"charge threshold");
        check(AlphaBalance.SNACK_ENERGY==3 && AlphaBalance.SNACK_BUFF_TURNS==10,"snack tuning");
        System.out.println("Content core: "+checks+" checks passed; 20000 weighted draws "+Arrays.toString(freq));
    }
}
