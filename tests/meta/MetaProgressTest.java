import com.shatteredpixel.shatteredpixeldungeon.meta.MetaProgress;
import static com.shatteredpixel.shatteredpixeldungeon.meta.MetaProgress.Difficulty.*;
import static com.shatteredpixel.shatteredpixeldungeon.meta.MetaProgress.Mark.NONE;
import java.util.Arrays;

/** Independent Java 11-compatible checks; no game engine or external dependencies. */
public class MetaProgressTest {
    static int checks;
    static void check(boolean b, String name) { if (!b) throw new AssertionError(name); checks++; System.out.println("PASS " + name); }
    static MetaProgress.Event e(String id, String hero, MetaProgress.Difficulty d, boolean eligible) { return new MetaProgress.Event(id,hero,d,eligible); }
    static MetaProgress newProfile() {
        MetaProgress p = new MetaProgress();
        p.registerMark("goo","goo"); p.registerMark("yog","yog");
        p.registerUnlock(new MetaProgress.Unlock("item.test", ev -> ev.id.equals("goo") && ev.hero.equals("WARRIOR")));
        p.registerUnlock(new MetaProgress.Unlock("route.test", ev -> ev.id.equals("badge.VICTORY")));
        return p;
    }
    public static void main(String[] args) {
        MetaProgress p = newProfile();
        check(p.mark("WARRIOR","goo") == NONE,"empty profile");
        check(!p.isUnlocked("item.test"),"initial lock");
        check(!p.record(e("goo","WARRIOR",NORMAL,false)),"ineligible event ignored");
        check(p.mark("WARRIOR","goo") == NONE && !p.isUnlocked("item.test"),"no ineligible reward");
        check(p.record(e("goo","WARRIOR",NORMAL,true)),"normal event");
        check(p.mark("WARRIOR","goo") == MetaProgress.Mark.NORMAL,"normal mark");
        check(p.isUnlocked("item.test"),"global unlock");
        check(p.mark("MAGE","goo") == NONE,"hero isolation");
        check(!p.record(e("goo","WARRIOR",NORMAL,true)),"duplicate event idempotent");
        check(p.record(e("goo","WARRIOR",HARD,true)),"hard upgrades normal");
        check(p.mark("WARRIOR","goo") == MetaProgress.Mark.HARD,"hard grade");
        check(!p.record(e("goo","WARRIOR",NORMAL,true)),"normal cannot downgrade hard");
        check(p.record(e("goo","MAGE",NORMAL,true)),"second hero independent");
        check(p.mark("MAGE","goo") == MetaProgress.Mark.NORMAL && p.mark("WARRIOR","goo") == MetaProgress.Mark.HARD,"independent grades");
        check(p.record(e("yog","MAGE",HARD,true)),"hard first completion");
        check(p.mark("MAGE","yog") == MetaProgress.Mark.HARD,"hard first grade");
        check(p.record(e("badge.VICTORY","MAGE",NORMAL,true)) && p.isUnlocked("route.test"),"badge event unlock");
        check(!p.record(e("unknown","MAGE",NORMAL,true)),"unregistered event ignored");
        MetaProgress q = newProfile(); q.restore(p.exportMarks(),p.exportUnlocks());
        check(Arrays.equals(q.exportMarks(),p.exportMarks()),"mark snapshot roundtrip");
        check(Arrays.equals(q.exportUnlocks(),p.exportUnlocks()),"unlock snapshot roundtrip");
        q.restore(new String[]{"FUTURE/new_boss=HARD"},new String[]{"unknown.unlock"});
        check(q.mark("FUTURE","new_boss") == MetaProgress.Mark.HARD && q.isUnlocked("unknown.unlock"),"unknown future IDs retained");
        try { q.restore(new String[]{"FUTURE/new_boss=WRONG"},new String[0]); throw new AssertionError(); } catch (IllegalArgumentException expected) { checks++; }
        check(q.mark("FUTURE","new_boss") == MetaProgress.Mark.HARD && q.isUnlocked("unknown.unlock"),"invalid restore transactional");
        try { q.registerMark("goo","another"); throw new AssertionError(); } catch (IllegalArgumentException expected) { checks++; }
        try { q.registerUnlock(new MetaProgress.Unlock("item.test", ev -> true)); throw new AssertionError(); } catch (IllegalArgumentException expected) { checks++; }
        check(MetaProgress.readDifficulty("HARD") == HARD && MetaProgress.readDifficulty("") == NORMAL,"difficulty serialization and old save fallback");
        MetaProgress all = new MetaProgress();
        String[] ids = {"goo","tengu","dm300","dwarf_king","yog","amulet","ascension"};
        String[] heroes = {"WARRIOR","MAGE","ROGUE","HUNTRESS","DUELIST","CLERIC"};
        for (String id : ids) all.registerMark(id,id);
        for (String hero : heroes) for (String id : ids) all.record(e(id,hero,HARD,true));
        check(all.exportMarks().length == 42,"six heroes by seven marks");
        check(Arrays.stream(all.exportMarks()).allMatch(row -> row.endsWith("=HARD")),"all 42 hard marks stored");
        var empty = new MetaProgress().completion(Arrays.asList(heroes));
        check(empty.total == 0 && !empty.allHard(), "empty registry cannot be completed");
        var counts = p.completion(Arrays.asList("MAGE", "WARRIOR", "MAGE"));
        check(counts.total == 4 && counts.normal == 3 && counts.hard == 2, "completion counts distinct heroes and Hard includes Normal");
        check(!counts.allHard(), "partial profile not complete");
        check(all.completion(Arrays.asList(heroes)).allHard(), "all registered marks on Hard");
        all.registerMark("new_boss", "boss.new_boss");
        check(!all.completion(Arrays.asList(heroes)).allHard(), "new content extends completion target");
        check(q.completion(Arrays.asList("FUTURE")).normal == 0, "unknown saved marks excluded from current progress");
        MetaProgress atomic = new MetaProgress();
        atomic.registerMark("test", "boss.test");
        atomic.registerUnlock(new MetaProgress.Unlock("first", ev -> true));
        atomic.registerUnlock(new MetaProgress.Unlock("bad", ev -> { throw new IllegalStateException("bad rule"); }));
        try { atomic.record(e("boss.test", "MAGE", HARD, true)); throw new AssertionError(); }
        catch (IllegalStateException expected) { checks++; }
        check(atomic.mark("MAGE", "test") == NONE && !atomic.isUnlocked("first"), "failed rule leaves no partial rewards");
        MetaProgress tengu = new MetaProgress();
        tengu.registerMark("yog", "boss.yog");
        for (String hero : heroes) tengu.registerUnlock(MetaProgress.Unlock.forHeroEvent("item."+hero, "boss.tengu", hero));
        check(!tengu.record(e("boss.tengu", "MAGE", NORMAL, false)), "test run cannot open class rewards");
        check(!tengu.record(e("boss.goo", "MAGE", NORMAL, true)), "wrong boss cannot open class rewards");
        for (int i=0;i<heroes.length;i++) {
            String hero=heroes[i];
            check(tengu.record(e("boss.tengu", hero, NORMAL, true)) && tengu.isUnlocked("item."+hero)
                && tengu.exportUnlocks().length==i+1, "Tengu unlock isolated: "+hero);
            check(!tengu.record(e("boss.tengu", hero, NORMAL, true)), "Tengu unlock idempotent: "+hero);
        }
        check(tengu.exportMarks().length==0 && tengu.completion(Arrays.asList(heroes)).total==6, "Tengu adds no marks");
        System.out.println("PASS " + checks + " checks");
    }
}
