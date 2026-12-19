package com.shatteredpixel.shatteredpixeldungeon.meta;

import com.shatteredpixel.shatteredpixeldungeon.routes.RouteGame;

import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.watabou.utils.Bundle;
import com.watabou.utils.FileUtils;
import java.io.IOException;
import java.util.*;

/** GPL-3.0-or-later. SPD adapter: run events, native unlocks, profile persistence. */
public final class MetaGame {
    public static final String FILE = "fork-meta.dat";
    private static final String DIFFICULTY = "fork_difficulty";
    private static final MetaProgress profile = new MetaProgress();
    private static final Map<String,Badges.Badge> nativeUnlocks = new LinkedHashMap<>();
    private static final Map<String,String> markUnlocks = new LinkedHashMap<>();
    private static final Map<String,HeroClass> markUnlockHeroes = new HashMap<>();
    private static final Set<String> retiredMarks = Set.of("goo", "tengu", "dm300", "dwarf_king", "amulet", "ascension");
    private static boolean loaded, dirty;
    private static int dwarfWins,gnomeWins;
    private static final Map<String,String> hardRewards = new LinkedHashMap<>();
    private static final Set<String> hardBossWins = new HashSet<>();
    public static synchronized boolean hardBossWon(String boss){return load() && hardBossWins.contains(boss);}
    private static final Queue<String> notices = new java.util.concurrent.ConcurrentLinkedQueue<>();
    public static String nextNotice(){ return notices.poll(); }
    public static int dwarfWins(){ return load() ? dwarfWins : 0; }
    private static MetaProgress.Difficulty selected = MetaProgress.Difficulty.NORMAL;
    private static MetaProgress.Difficulty run = MetaProgress.Difficulty.NORMAL;
    static {
        // Only final bosses are completion marks. Legacy marks remain in the profile for migration.
        profile.registerMark("yog", "boss.yog");
        nativeUnlocks.put("hero.mage", Badges.Badge.UNLOCK_MAGE);
        nativeUnlocks.put("hero.rogue", Badges.Badge.UNLOCK_ROGUE);
        nativeUnlocks.put("hero.huntress", Badges.Badge.UNLOCK_HUNTRESS);
        nativeUnlocks.put("hero.duelist", Badges.Badge.UNLOCK_DUELIST);
        nativeUnlocks.put("hero.cleric", Badges.Badge.UNLOCK_CLERIC);
        nativeUnlocks.put("feature.challenges", Badges.Badge.VICTORY);
        nativeUnlocks.put("feature.custom_seed", Badges.Badge.VICTORY);
        nativeUnlocks.put("feature.daily", Badges.Badge.VICTORY);
    }
    private MetaGame() {}

    // The existing five-win unlock gates new Hard runs.
    public static boolean hardAvailable() { return isUnlocked("feature.hard") || com.shatteredpixel.shatteredpixeldungeon.content.InterestingAccess.allows("feature.hard"); }
    public static MetaProgress.Difficulty selectedDifficulty() { return selected; }
    public static MetaProgress.Difficulty runDifficulty() { return run; }
    public static boolean selectDifficulty(MetaProgress.Difficulty value) {
        if (value == null) return false;
        selected = value; return true;
    }
    public static void beginRun() { run = Dungeon.daily || Dungeon.dailyReplay ? MetaProgress.Difficulty.NORMAL : selected; }
    public static void storeRun(Bundle bundle) { bundle.put(DIFFICULTY, run.name()); }
    public static void restoreRun(Bundle bundle) {
        run = bundle.contains(DIFFICULTY) ? MetaProgress.readDifficulty(bundle.getString(DIFFICULTY)) : MetaProgress.Difficulty.NORMAL;
    }
    public static synchronized void registerMark(String id, String eventId) { profile.registerMark(id, eventId); }
    public static synchronized void registerDeferredMark(String id,String eventId){profile.registerDeferredMark(id,eventId);}
    /** Older active saves already have route facts even before the mark was registered. */
    public static synchronized void migrateAlienVictories(){
        if(Dungeon.hero==null||Dungeon.hero.heroClass==null||Dungeon.debugRun||Dungeon.daily||Dungeon.dailyReplay||Dungeon.customSeedText==null||!Dungeon.customSeedText.isEmpty()||!load())return;
        if(run==MetaProgress.Difficulty.BABY)return;
        for(String id:new String[]{"alien_guardian","old_commander","last_survivor","walking_castle","sleeping_vampire","ancient_chimera","great_autominer"})if(RouteGame.context().event("boss."+id))dirty|=profile.record(new MetaProgress.Event("boss."+id,Dungeon.hero.heroClass.name(),run,true));
        flush();
    }
    public static synchronized void registerUnlock(MetaProgress.Unlock unlock) { profile.registerUnlock(unlock); }
    /** A newly registered unlock can honor a mark already earned in an older release.
     * Goo is a retired completion mark; retain it solely for the vessel migration. */
    public static synchronized void registerMarkUnlock(String unlock, String mark) {
        if (!profile.unlockIds().contains(unlock) || (!profile.hasMark(mark) && !retiredMarks.contains(mark)))
            throw new IllegalArgumentException("Unknown mark or unlock");
        markUnlocks.put(unlock, mark);
        if (loaded) { reconcileMarkUnlocks(); flush(); }
    }
    /** Migrate an old class-specific completion mark, never award from another hero. */
    public static synchronized void registerHeroMarkUnlock(String unlock, String mark, HeroClass hero) {
        markUnlockHeroes.put(unlock, Objects.requireNonNull(hero));
        registerMarkUnlock(unlock, mark);
    }
    public static synchronized void registerHardUnlock(String id, String boss) {
        registerUnlock(HardRewardRules.unlock(id,boss));
        hardRewards.put(id,boss);
        if (loaded) { reconcileHardUnlocks(); flush(); }
    }
    private static void reconcileHardUnlocks() {
        for(String id:HardRewardRules.migrate(profile,hardRewards,hardBossWins)){dirty=true;notices.add(id);}
    }
    private static void reconcileMarkUnlocks() {
        for (Map.Entry<String,String> rule : markUnlocks.entrySet()) {
            for (HeroClass hero : HeroClass.publicHeroes()) {
                if (markUnlockHeroes.containsKey(rule.getKey()) && markUnlockHeroes.get(rule.getKey()) != hero) continue;
                if (profile.mark(hero.name(), rule.getValue()) != MetaProgress.Mark.NONE) {
                    dirty |= profile.grant(rule.getKey()); break;
                }
            }
        }
    }
    public static synchronized MetaProgress.Unlock unlockDefinition(String id) { return profile.unlockDefinition(id); }
    public static synchronized Set<String> markIds() { return profile.markIds(); }
    public static synchronized Set<String> unlockIds() {
        Set<String> ids = new LinkedHashSet<>(nativeUnlocks.keySet()); ids.addAll(profile.unlockIds()); return ids;
    }
    public static synchronized MetaProgress.Mark mark(HeroClass hero, String id) {
        return load() ? profile.mark(hero.name(), id) : MetaProgress.Mark.NONE;
    }
    public static synchronized boolean isEarnedUnlock(String id){return load()&&profile.isUnlocked(id);}
    public static synchronized boolean isUnlocked(String id) {
        if(com.shatteredpixel.shatteredpixeldungeon.content.ArchaeologyQuest.UNLOCK.equals(id))return isEarnedUnlock(id);
        if (com.shatteredpixel.shatteredpixeldungeon.debug.DevToolsAPI.unlockAll() && unlockIds().contains(id)) return true;
        Badges.Badge badge = nativeUnlocks.get(id);
        if (badge != null) return Badges.allUnlocked().contains(badge);
        return load() && profile.isUnlocked(id);
    }
    public static synchronized MetaProgress.Completion completion(HeroClass... heroes) {
        if (!load()) throw new IllegalStateException("Meta profile unavailable");
        List<String> ids = new ArrayList<>();
        for (HeroClass hero : heroes) ids.add(hero.name());
        return profile.completion(ids);
    }
    public static synchronized int unlockedCount() {
        int count = 0;
        for (String id : unlockIds()) if (isUnlocked(id)) count++;
        return count;
    }
    public static synchronized boolean gameCompleted() {
        return hardAvailable() && load() && completion(HeroClass.publicHeroes()).allHard()
                && unlockedCount() == unlockIds().size();
    }
    public static synchronized boolean available() { return load(); }

    /** All run facts are recorded; only eligible ordinary runs award profile progress. */
    public static synchronized void event(String id) {
        if (Dungeon.hero == null || Dungeon.hero.heroClass == null) return;
        boolean first = !RouteGame.context().event(id);
        RouteGame.recordEvent(id);
        if (Dungeon.debugRun || Dungeon.daily || Dungeon.dailyReplay
                || Dungeon.customSeedText == null || !Dungeon.customSeedText.isEmpty()
                || run == MetaProgress.Difficulty.BABY || !load()) return;
        if (run.hardRules() && id.startsWith("boss.")) dirty |= hardBossWins.add(id.substring(5));
        Set<String> before = new HashSet<>(Arrays.asList(profile.exportUnlocks()));
        dirty |= profile.record(new MetaProgress.Event(id, Dungeon.hero.heroClass.name(), run, true));
        if (first && id.equals("boss.dwarf_king")) {
            dwarfWins=BossMilestones.advance(dwarfWins,true,first); dirty=true;
            dirty |= BossMilestones.applyDwarfRewards(profile,dwarfWins);
        }
        if(first && id.equals("boss.gnome_wizard")){gnomeWins=BossMilestones.advance(gnomeWins,true,first);dirty=true;
            if(gnomeWins>=5)dirty|=profile.grant(com.shatteredpixel.shatteredpixeldungeon.content.GnomeContent.KNOWLEDGE);
            if(Dungeon.hero.subClass==com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass.NONE)dirty|=profile.grant(com.shatteredpixel.shatteredpixeldungeon.content.GnomeContent.CHAOS);
        }
        for(String unlocked: profile.exportUnlocks()) if(!before.contains(unlocked)&&!com.shatteredpixel.shatteredpixeldungeon.content.ArchaeologyQuest.UNLOCK.equals(unlocked)) notices.add(unlocked);
        flush();
    }
    public static synchronized void onBadge(Badges.Badge badge) { event("badge." + badge.name()); }
    public static synchronized void flush() {
        if (!loaded || !dirty) return;
        try {flushChecked();} catch (IOException e) { ShatteredPixelDungeon.reportException(e); }
    }
    /** A destructive finale must know whether rewards are durably written. */
    public static synchronized void flushChecked() throws IOException {
        if(!loaded&&!load())throw new IOException("Cannot load meta profile");
        if(!dirty)return;
        Bundle data = new Bundle(); data.put("schema", 1);
        data.put("hard_boss_wins", hardBossWins.toArray(new String[0])); data.put("dwarf_wins", dwarfWins); data.put("gnome_wins",gnomeWins); data.put("marks", profile.exportMarks()); data.put("unlocks", profile.exportUnlocks());
        FileUtils.bundleToFile(FILE, data); dirty = false;
    }
    /** Fail closed on damaged/newer profiles rather than overwriting them. */
    private static boolean load() {
        if (loaded) return true;
        try {
            if (FileUtils.getFileHandle(FILE).exists()) {
                Bundle data = FileUtils.bundleFromFile(FILE);
                if (data.getInt("schema") != 1) throw new IOException("Unsupported meta profile schema");
                profile.restore(data.getStringArray("marks"), data.getStringArray("unlocks"));
                dwarfWins = Math.max(0,data.getInt("dwarf_wins")); gnomeWins=Math.max(0,data.getInt("gnome_wins"));
                hardBossWins.clear(); if(data.contains("hard_boss_wins"))hardBossWins.addAll(Arrays.asList(data.getStringArray("hard_boss_wins")));
                if(!data.contains("dwarf_wins")){
                    // Old profiles cannot reconstruct repeated wins; only proven distinct hero marks.
                    for(HeroClass h:HeroClass.publicHeroes())if(profile.mark(h.name(),"dwarf_king")!=MetaProgress.Mark.NONE)dwarfWins++;
                    if(dwarfWins>0)dirty=true;
                }
                dirty |= BossMilestones.applyDwarfRewards(profile,dwarfWins);
            }
            loaded = true; reconcileMarkUnlocks(); reconcileHardUnlocks(); flush(); return true;
        } catch (IOException | RuntimeException e) { ShatteredPixelDungeon.reportException(e); return false; }
    }
    public static synchronized void unload() {
        profile.restore(new String[0], new String[0]); dwarfWins=0; gnomeWins=0; hardBossWins.clear(); notices.clear(); selected=MetaProgress.Difficulty.NORMAL; loaded = dirty = false;
    }
}
