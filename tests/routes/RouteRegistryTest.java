import com.shatteredpixel.shatteredpixeldungeon.routes.*;
import com.shatteredpixel.shatteredpixeldungeon.meta.MetaProgress;
import java.util.*;
import static com.shatteredpixel.shatteredpixeldungeon.routes.RouteRegistry.*;

/** No graphics or dependencies; run with tests/routes/run.sh or run.ps1. */
public class RouteRegistryTest {
    private static int checks;
    private static void check(boolean ok, String name) {
        if (!ok) throw new AssertionError(name);
        System.out.println("PASS " + name); checks++;
    }
    private static void reject(Runnable f, String name) {
        try { f.run(); } catch (IllegalArgumentException | NullPointerException e) { check(true,name); return; }
        throw new AssertionError(name);
    }
    public static void main(String[] args) {
        RouteRegistry<String> g = new RouteRegistry<>();
        g.registerRegion("main"); g.registerRegion("alt");
        Address a = new Address(5,0), b = new Address(6,2), c = new Address(7,2), d = new Address(8,3);
        g.registerFloor(new Floor<>("main.boss", "main", a, true, false, () -> "native"));
        g.registerFloor(new Floor<>("alt.one", "alt", b, false, true, () -> "alternative"));
        g.registerFloor(new Floor<>("alt.boss", "alt", c, true, false, () -> "boss"));
        g.registerFloor(new Floor<>("alt.secret", "alt", d, false, false, () -> "secret"));
        check(g.regions().size()==2, "registered regions");
        check(g.floor(a).id.equals("main.boss") && g.floor("alt.one").address.equals(b), "lookup by ID and coordinates");
        check(g.floor(b).create().equals("alternative") && g.floor(b).shop, "factory and floor metadata");
        check(g.floor(new Address(6,0)) == null, "branch isolation");
        check(a.storageKey()!=b.storageKey() && b.storageKey()!=c.storageKey(), "save key isolation");
        check(new Address(6,2).equals(b) && new Address(6,2).hashCode()==b.hashCode(), "address equality");
        reject(() -> new Address(0,0), "invalid zero depth");
        reject(() -> new Address(27,0), "depth cap");
        reject(() -> new Address(1,-1), "negative branch");
        reject(() -> new Address(1,1000001), "branch cap");
        reject(() -> g.registerRegion("main"), "duplicate region");
        reject(() -> g.registerRegion("bad id"), "invalid identifier");
        reject(() -> g.registerFloor(new Floor<>("new", "missing", new Address(9,3),false,false,()->"x")), "unknown region");
        reject(() -> g.registerFloor(new Floor<>("new", "alt", b,false,false,()->"x")), "duplicate coordinates");
        reject(() -> g.registerFloor(new Floor<>("alt.one", "alt", new Address(9,3),false,false,()->"x")), "duplicate floor ID");
        g.registerBoss("native", "main.boss"); g.registerBoss("custom", "alt.boss");
        check(g.bossAt("custom", "alt.boss") && !g.bossAt("custom", "alt.one"), "boss floor identity");
        reject(() -> g.registerBoss("custom", "main.boss"), "duplicate boss");
        reject(() -> g.registerBoss("other", "alt.one"), "boss on non-boss floor");
        g.registerRoute(new Route("enter", "main.boss", "alt.one", "arrival", Direction.DESCEND, after("boss.native").and(unlocked("route.alt"))));
        g.registerRoute(new Route("back", "alt.one", "main.boss", "REGULAR_EXIT", Direction.ASCEND, always()));
        g.registerRoute(new Route("next", "alt.one", "alt.boss", "arrival", Direction.DESCEND, always()));
        g.registerRoute(new Route("secret", "alt.boss", "alt.secret", "hidden", Direction.DESCEND, x -> x.event("boss.custom") && x.visited("alt.one")));
        check(g.routesFrom("alt.one").size()==2 && g.route("back").direction==Direction.ASCEND, "multiple exits and return");
        reject(() -> g.registerRoute(new Route("enter", "main.boss", "alt.one", "a", Direction.DESCEND,always())), "duplicate route");
        reject(() -> g.registerRoute(new Route("missing", "alt.one", "missing", "a", Direction.DESCEND,always())), "unregistered destination");
        reject(() -> g.registerRoute(new Route("self", "alt.one", "alt.one", "a", Direction.DESCEND,always())), "self route");
        MetaProgress meta = new MetaProgress();
        meta.registerMark("alt", "ending.secret");
        meta.registerUnlock(new MetaProgress.Unlock("route.alt", e -> e.id.equals("boss.native")));
        RouteRun run = new RouteRun(meta::isUnlocked);
        check(!g.route("enter").allowed(run), "gate initially locked");
        run.record("boss.native");
        check(!g.route("enter").allowed(run), "run event alone insufficient");
        meta.record(new MetaProgress.Event("boss.native", "WARRIOR",MetaProgress.Difficulty.NORMAL,true));
        check(g.route("enter").allowed(run), "gate combines global unlock and run fact");
        check(g.route("back").allowed(run), "unconditional return");
        run.visit("alt.one"); run.record("route.enter");
        check(!g.route("secret").allowed(run), "secret requires boss");
        run.record("boss.custom");
        check(g.route("secret").allowed(run), "secret requires visit and boss");
        g.registerEnding(new Ending("secret", x -> x.visited("alt.secret")));
        g.registerEnding(new Ending("other", always()));
        reject(() -> g.registerEnding(new Ending("secret", always())), "duplicate ending");
        check(!run.finish(g.ending("secret")) && !run.finish(g.ending("unknown")), "ending gate and unknown ending");
        run.visit("alt.secret");
        check(run.finish(g.ending("secret")) && run.event("ending.secret"), "ending emits stable event");
        check(!run.finish(g.ending("other")), "one ending per run");
        meta.record(new MetaProgress.Event("ending.secret", "WARRIOR",MetaProgress.Difficulty.HARD,true));
        check(meta.mark("WARRIOR","alt")==MetaProgress.Mark.HARD && meta.mark("MAGE","alt")==MetaProgress.Mark.NONE, "ending connects to individual marks");
        RouteRun restored = new RouteRun(meta::isUnlocked);
        restored.restore(run.events(),run.visits(),run.ending());
        check(Arrays.equals(restored.events(),run.events()) && Arrays.equals(restored.visits(),run.visits()) && restored.ending().equals("secret"), "slot snapshot round trip");
        reject(() -> restored.restore(new String[]{"bad id"},new String[0],""), "invalid event rejects snapshot");
        reject(() -> restored.restore(new String[]{"x","x"},new String[0],""), "duplicate fact rejects snapshot");
        reject(() -> restored.restore(new String[0],new String[0],"secret"), "missing ending event rejects snapshot");
        check(restored.ending().equals("secret"), "bad restore is transactional");
        run.reset();
        check(run.events().length==0 && run.visits().length==0 && run.ending()==null && run.unlocked("route.alt"), "new slot clears run facts, retains meta");
        check(!g.route("enter").allowed(run), "prior run facts do not leak");
        long seed=1234567L;
        check(alternateSeed(seed,b)==alternateSeed(seed,new Address(6,2)), "stable alternate seed");
        check(alternateSeed(seed,b)!=alternateSeed(seed,c) && alternateSeed(seed,b)!=alternateSeed(seed,new Address(6,3)), "different floors and branches seed separately");
        check(alternateSeed(seed,b)!=alternateSeed(seed+1,b), "different run seed");
        Set<Long> seeds=new HashSet<>();
        for (int branch=2;branch<102;branch++) for (int depth=1;depth<=26;depth++) seeds.add(alternateSeed(seed,new Address(depth,branch)));
        check(seeds.size()==2600, "2600 sample seeds unique");
        System.out.println("PASS " + checks + " checks");
    }
}
