package com.shatteredpixel.shatteredpixeldungeon.content;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Artifact;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.meta.MetaGame;
import com.shatteredpixel.shatteredpixeldungeon.routes.RouteGame;
import com.shatteredpixel.shatteredpixeldungeon.routes.RouteRegistry;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;
import java.io.IOException;
import java.lang.reflect.Modifier;
import java.util.*;
import java.util.function.Consumer;
import java.util.function.Predicate;

/** GPL-3.0-or-later. Content authors register extensions before starting or loading a run. */
public final class ContentGame {
    private static final ContentRun run = new ContentRun();
    private static final ContentRegistry<Class<? extends Item>,RouteRegistry.Context> items = new ContentRegistry<>();
    private static final ContentRegistry<Class<? extends Mob>,RouteRegistry.Context> mobs = new ContentRegistry<>();
    private static final ContentRegistry<Class<? extends Level>,RouteRegistry.Context> variants = new ContentRegistry<>();
    private static final Map<Class<? extends Item>,String> itemIds = new HashMap<>();
    private static final Map<Class<? extends Level>,String> variantClasses = new HashMap<>();
    private static final ContentRegistry<Map<String,Class<? extends Level>>,RouteRegistry.Context> regionVariants = new ContentRegistry<>();
    private static final Map<String,Class<? extends Level>> variantBosses = new HashMap<>();
    private static final Map<String,FloorEvent> floorEvents = new TreeMap<>();
    private static final String SCHEMA="fork_content_schema", ENABLED="fork_content_enabled",
            UNLOCKS="fork_content_unlocks", USED="fork_content_used", COUNTERS="fork_content_counters";
    private static final RouteRegistry.Context context = new RouteRegistry.Context() {
        public boolean event(String id) { return RouteGame.context().event(id); }
        public boolean visited(String id) { return RouteGame.context().visited(id); }
        public boolean unlocked(String id) { return run.unlocked(id); }
    };
    private ContentGame() {}
    private static java.util.function.IntSupplier itemBonus = () -> 0;
    public static void setItemChanceBonus(java.util.function.IntSupplier bonus) { itemBonus = Objects.requireNonNull(bonus); }
    public static boolean enabled() { return run.enabled(); }
    public static double modMultiplier(){return Dungeon.extendedSeed==null?1d:Dungeon.extendedSeed.modMultiplier();}
    private static int modNativeWeight(){return Dungeon.extendedSeed==null?ContentRegistry.NATIVE_WEIGHT:Dungeon.extendedSeed.nativeWeight(ContentRegistry.NATIVE_WEIGHT);}
    public static boolean modRoll(String id,double probability){
        if(Dungeon.extendedSeed==null || !run.enabled())return Random.Float()<probability;
        return run.next("replacement."+id)<Math.min(1,probability*modMultiplier());
    }
    public static double regionRoll(String id,long key){return run.fixed("route."+id,key);}
    public static float modReplacementRoll(String id){return run.enabled()?(float)run.next("replacement."+id):Random.Float();}
    private static int missingItemSprite;
    public static void setMissingItemSprite(int sprite) { missingItemSprite = sprite; }
    /** For custom factories and recipes only: never replace native SPD placeholders. */
    public static <T extends Item> T withItemSprite(T item) {
        if (item.image == 0) item.image = missingItemSprite;
        return item;
    }


    private static String nextRegionOverride;
    /** The override is consumed exactly once, when a fresh debug run begins. */
    public static void forceSewersForNextRun(String id) {
        if (id != null && !id.equals("native") && regionVariants.entry(id) == null)
            throw new IllegalArgumentException("Unknown region variant: " + id);
        nextRegionOverride = id;
    }
    public static boolean hasPendingRegionOverride() { return nextRegionOverride != null; }
    public static Map<Class<? extends Item>,String> registeredItems() { return Collections.unmodifiableMap(itemIds); }
    /** Resolve unlock aliases to a localized item type, without constructing a randomized item. */
    public static Class<? extends Item> itemClassForUnlock(String id){
        for(var e:itemIds.entrySet())if(id.equals(e.getValue()))return e.getKey();
        for(var e:items.entries())if(id.equals(e.unlock))return e.value;
        return null;
    }
    public static Map<Class<? extends Item>,String> editableItems(){Map<Class<? extends Item>,String> result=new LinkedHashMap<>();for(var e:itemIds.entrySet())if(items.entry(e.getValue())!=null)result.put(e.getKey(),e.getValue());return result;}
    public static boolean editorOff(String id){return run.used("editor.off."+id);}
    /** Crafted items participate in tooling but are not added to a random pool. */
    public static void registerCraftedItem(String id, Class<? extends Item> cls) {
        concrete(cls); ContentRegistry.id(id);
        if (itemIds.containsKey(cls) || itemIds.containsValue(id)) throw new IllegalArgumentException("Duplicate crafted item");
        itemIds.put(cls,id);
    }
    public static void beginRun() {
        // Dailies must not depend on a player's account. Explicit seed runs use their own snapshot.
        boolean enabled = !Dungeon.daily && !Dungeon.dailyReplay;
        Set<String> opened = new TreeSet<>();
        if (enabled) for (String id : MetaGame.unlockIds()) if (MetaGame.isUnlocked(id)) opened.add(id);
        if (enabled && InterestingAccess.allows("feature.mirror_room")) opened.add("feature.mirror_room");
        // Preview access is captured for this run only; profile unlocks remain untouched.
        if (enabled && InterestingAccess.allows(TearsContent.UNLOCK)) opened.add(TearsContent.UNLOCK);
        run.begin(Dungeon.seed, enabled, opened);
        run.extended(Dungeon.extendedSeed);
        if (enabled) {
            for (var e : regionVariants.entries()) {int mode=MetaGame.isUnlocked(ParadiseContent.EDITOR)?ParadiseProfile.mode(e.id):0;if(mode!=1)run.consume("region.available."+e.id);if(mode==2)run.consume("region.force."+e.id);}
            if(MetaGame.isUnlocked(ParadiseContent.EDITOR))for(var e:items.entries()){int mode=ParadiseProfile.mode(e.id);if(mode==1)run.consume("editor.off."+e.id);else if(mode==2)run.consume("editor.force."+e.id);}
            if(MetaGame.isUnlocked(ParadiseContent.EDITOR)&&ParadiseProfile.mode("branch.rat")==1)run.consume("editor.off.branch.rat");
            if (nextRegionOverride != null) run.consume("region.force." + nextRegionOverride);
        }
        nextRegionOverride = null;
    }
    public static void store(Bundle bundle) {
        bundle.put(SCHEMA, 1); bundle.put(ENABLED, run.enabled());
        bundle.put(UNLOCKS, run.unlocks()); bundle.put(USED, run.used()); bundle.put(COUNTERS, run.counters());
    }
    public static void restore(Bundle bundle) throws IOException {
        run.begin(Dungeon.seed, false, Collections.emptySet());
        if (!bundle.contains(SCHEMA)) return; // DEV1/DEV2 saves keep native generation until next run
        try {
            if (bundle.getInt(SCHEMA) != 1 || !bundle.contains(ENABLED) || !bundle.contains(UNLOCKS)
                    || !bundle.contains(USED) || !bundle.contains(COUNTERS)) throw new IllegalArgumentException("Invalid content schema");
            boolean enabled = bundle.getBoolean(ENABLED);
            if ((Dungeon.daily || Dungeon.dailyReplay) && enabled) throw new IllegalArgumentException("Content in daily run");
            run.restore(Dungeon.seed, enabled, bundle.getStringArray(UNLOCKS), bundle.getStringArray(USED), bundle.getStringArray(COUNTERS));
            run.extended(Dungeon.extendedSeed);
        } catch (RuntimeException ex) { throw new IOException("Invalid content run state", ex); }
    }
    public static boolean unlockedForRun(String id) { return run.unlocked(id); }
    /** Conditional source-specific replacement, with the same relative bonus as random pools. */
    public static boolean specialRoll(String id, double probability) {
        return run.enabled() && run.unlocked(id)
                && run.next("special."+id) < Math.min(1d, probability*(probability>=1d?1d:modMultiplier())*(1d+Math.max(0,itemBonus.getAsInt())/100d));
    }
    private static void concrete(Class<?> cls) {
        Objects.requireNonNull(cls);
        if (Modifier.isAbstract(cls.getModifiers()) || !Modifier.isPublic(cls.getModifiers())) throw new IllegalArgumentException("Content must be public and concrete: " + cls);
        try { cls.getConstructor(); }
        catch (NoSuchMethodException ex) { throw new IllegalArgumentException("Content must have public no-arg constructor: " + cls, ex); }
    }
    /** Weight relative to one native draw (100). New items do not mutate SPD's serialized decks. */
    public static void registerItem(String id, Generator.Category pool, Class<? extends Item> cls,
                                    String unlock, int weight, Predicate<RouteRegistry.Context> condition) {
        Objects.requireNonNull(pool); concrete(cls);
        if (pool == Generator.Category.WEAPON || pool == Generator.Category.MISSILE)
            throw new IllegalArgumentException("Use the specific WEP_Tn or MIS_Tn pool");
        if (!pool.superClass.isAssignableFrom(cls)) throw new IllegalArgumentException("Wrong item type for " + pool);
        if (itemIds.containsKey(cls) || itemIds.containsValue(id)) throw new IllegalArgumentException("Item already registered");
        for (Generator.Category nativePool : Generator.Category.values()) {
            if (nativePool.classes != null) for (Class<?> nativeClass : nativePool.classes)
                if (nativeClass == cls) throw new IllegalArgumentException("Native item cannot be registered as new content");
        }
        items.register(new ContentRegistry.Entry<>(id, pool.name(), unlock, weight, cls, condition));
        itemIds.put(cls, id);
    }
    /** Return null for the native path. Artifact extensions are unique across the whole run. */
    public static Item drawItem(Generator.Category pool) {
        if (!run.enabled()) return null;
        boolean unique = pool == Generator.Category.ARTIFACT;
        List<ContentRegistry.Entry<Class<? extends Item>,RouteRegistry.Context>> options = items.eligible(
                pool.name(), context, run::unlocked, e -> !run.used("editor.off."+e.id) && (!unique || !run.used("artifact." + e.id)));
        if (options.isEmpty()) return null;
        var choice = ContentRegistry.choose(options, modNativeWeight(), run.next("item." + pool.name()), itemBonus.getAsInt()+(Dungeon.branch==MirrorContent.BRANCH?MirrorRules.RARE_WEIGHT_BONUS:0));
        var forced=new ArrayList<ContentRegistry.Entry<Class<? extends Item>,RouteRegistry.Context>>();for(var option:options)if(run.used("editor.force."+option.id))forced.add(option);if(!forced.isEmpty())choice=forced.get(Math.min(forced.size()-1,(int)(run.next("forced."+pool.name())*forced.size())));
        if (choice == null) return null;
        Item item = Objects.requireNonNull(Reflection.newInstance(choice.value), "Invalid item factory: " + choice.id).random();
        if (item == null || item.getClass() != choice.value) throw new IllegalStateException("Item random() must return its registered class: " + choice.id);
        if (unique) run.consume("artifact." + choice.id);
        return withItemSprite(item);
    }
    /** Null = native class; false = a locked/already consumed custom artifact (e.g. remains). */
    public static Boolean removeArtifact(Class<? extends Artifact> cls) {
        String id = itemIds.get(cls);
        if (id == null) return null;
        var entry = items.entry(id);
        return entry != null && run.enabled() && entry.pool.equals(Generator.Category.ARTIFACT.name())
                && entry.allowed(context, run::unlocked) && run.consume("artifact." + id);
    }
    /** Register mobs by exact stable floor ID, or by region ID for all its regular floors. */
    public static void registerMob(String id, String scope, boolean region, Class<? extends Mob> cls,
                                   String unlock, int weight, Predicate<RouteRegistry.Context> condition) {
        concrete(cls); ContentRegistry.id(scope);
        if (region ? !RouteGame.hasRegion(scope) : RouteGame.floor(scope) == null)
            throw new IllegalArgumentException("Unknown mob scope: " + scope);
        mobs.register(new ContentRegistry.Entry<>(id, (region ? "region." : "floor.") + scope, unlock, weight, cls, condition));
    }
    /** Extend only the actual Level.createMob queue, never remote-depth trap queries. */
    public static ArrayList<Class<? extends Mob>> mobRotation(ArrayList<Class<? extends Mob>> nativeMobs) {
        return mobRotation(nativeMobs, RouteGame.currentFloor());
    }
    public static ArrayList<Class<? extends Mob>> mobRotation(ArrayList<Class<? extends Mob>> nativeMobs, RouteRegistry.Floor<Level> floor) {
        if (!run.enabled()) return nativeMobs;
        if (floor == null || floor.boss || nativeMobs.isEmpty()) return nativeMobs;
        List<ContentRegistry.Entry<Class<? extends Mob>,RouteRegistry.Context>> options = new ArrayList<>(
                mobs.eligible("region."+floor.region, context, run::unlocked, e -> true));
        options.addAll(mobs.eligible("floor."+floor.id, context, run::unlocked, e -> true));
        if (options.isEmpty()) return nativeMobs;
        options.sort(Comparator.comparing(e -> e.id));
        ArrayList<Class<? extends Mob>> result = new ArrayList<>(nativeMobs);
        for (int i=0; i<result.size(); i++) {
            var choice = ContentRegistry.choose(options, modNativeWeight(), run.next("mob."+floor.id));
            if (choice != null) result.set(i, choice.value);
        }
        return result;
    }
    /** Level variants must preserve the base floor's transition contract and be bundle-restorable. */
    public static void registerVariant(String id, String floorId, Class<? extends Level> cls,
                                       String unlock, int weight, Predicate<RouteRegistry.Context> condition) {
        concrete(cls);
        if (RouteGame.floor(floorId) == null || variantClasses.containsKey(cls)) throw new IllegalArgumentException("Invalid variant: " + id);
        variants.register(new ContentRegistry.Entry<>(id, floorId, unlock, weight, cls, condition));
        variantClasses.put(cls, floorId);
    }
    /** Alternate boss uses a complete boss-level variant, not a blind replacement of a native mob. */
    public static void registerBossVariant(String variantId, String bossId, String floorId, Class<? extends Level> cls,
                                           String unlock, int weight, Predicate<RouteRegistry.Context> condition) {
        ContentRegistry.id(bossId);
        var floor = RouteGame.floor(floorId);
        if (floor == null || !floor.boss || variantBosses.containsKey(bossId) || RouteGame.hasBoss(bossId))
            throw new IllegalArgumentException("Invalid boss variant: " + bossId);
        registerVariant(variantId, floorId, cls, unlock, weight, condition);
        registerBossForVariant(bossId, floorId, cls);
    }
    /** Register one coherent region variant. Selection is fixed for the run; only snapshot unlocks gate it. */
    public static void registerRegionVariant(String id, String region, Map<String,Class<? extends Level>> floors,
                                             String unlock, int weight) {
        if (!RouteGame.hasRegion(region) || floors.isEmpty()) throw new IllegalArgumentException("Unknown or empty region variant");
        Map<String,Class<? extends Level>> copy = new TreeMap<>();
        Set<Class<? extends Level>> classes = new HashSet<>();
        for (var pair : floors.entrySet()) {
            var floor = RouteGame.floor(pair.getKey()); Class<? extends Level> cls = pair.getValue(); concrete(cls);
            if (floor == null || !region.equals(floor.region) || variantClasses.containsKey(cls) || !classes.add(cls))
                throw new IllegalArgumentException("Invalid region variant floor: " + pair.getKey());
            copy.put(pair.getKey(), cls);
        }
        regionVariants.register(new ContentRegistry.Entry<>(id, region, unlock, weight,
                Collections.unmodifiableMap(copy), RouteRegistry.always()));
        copy.forEach((floor, cls) -> variantClasses.put(cls, floor));
    }
    /** Debug-run tools: choose an ungenerated region variant without modifying profile unlocks. */
    public static boolean debugSelectRegion(int depth,int branch,String id) {
        if (!Dungeon.debugRun || Dungeon.daily || Dungeon.dailyReplay || !run.enabled() || branch!=0) return false;
        var floor=RouteGame.floor(depth,branch);
        var variant=regionVariants.entry(id);
        if(floor==null || variant==null || !variant.pool.equals(floor.region) || !variant.value.containsKey(floor.id)) return false;
        if(regionVariantSelected(id)) return true;
        for(var f:RouteGame.floors()) if(f.address.branch==0 && f.region.equals(floor.region)
                && Dungeon.levelHasBeenGenerated(f.address.depth,0)) return false;
        for(var e:regionVariants.entries()) if(e.pool.equals(floor.region) && run.used("debug.region."+e.id)) return false;
        run.consume("debug.region."+id);
        return true;
    }
    private static ContentRegistry.Entry<Map<String,Class<? extends Level>>,RouteRegistry.Context> regionChoice(String region) {
        return regionChoice(region,Dungeon.depth);
    }
    private static ContentRegistry.Entry<Map<String,Class<? extends Level>>,RouteRegistry.Context> regionChoice(String region,int depth) {
        if (!run.enabled()) return null;
        if (Dungeon.debugRun) {
            for (var entry : regionVariants.entries()) if(entry.pool.equals(region) && run.used("debug.region."+entry.id)) return entry;
        }
        // Old saves keep their original set of region variants after a content update.
        if (region.equals("sewers") && run.used("region.force.native")) return null;
        var options = regionVariants.eligible(region, context, run::unlocked, e -> run.used("region.available." + e.id));
        for (var option : options) if (run.used("region.force." + option.id)) return option;
        if (options.isEmpty()) return null;
        return ContentRegistry.choose(options, ContentRegistry.NATIVE_WEIGHT, run.fixed("region."+region, Dungeon.isChallenged(Challenges.TANGLED) ? variantDepth(region,depth) : 0));
    }
    private static int variantDepth(String region,int depth){
        int first=1,last=1;boolean found=false;
        for(var f:RouteGame.floors())if(f.address.branch==0&&f.region.equals(region)){if(!found){first=last=f.address.depth;found=true;}else{first=Math.min(first,f.address.depth);last=Math.max(last,f.address.depth);}}
        return found?Math.max(first,Math.min(last,depth)):depth;
    }
    /** The five main regions must have alternate regular floors. Native Yog is intentionally excluded. */
    public static boolean allMainRegionsAlternative(){
        if(!run.enabled())return false;
        Set<String> main=new HashSet<>(Arrays.asList("sewers","prison","caves","city","halls"));
        Set<String> checked=new HashSet<>();
        for(var floor:RouteGame.floors())if(floor.address.branch==0&&floor.address.depth<=24&&!floor.boss&&main.contains(floor.region)){
            var choice=regionChoice(floor.region,floor.address.depth);
            if(choice==null||!choice.value.containsKey(floor.id))return false;
            checked.add(floor.region);
        }
        return checked.containsAll(main);
    }
    public static boolean regionVariantSelected(String id) {
        var entry = regionVariants.entry(id);
        if (entry == null) return false;
        var chosen = regionChoice(entry.pool);
        return chosen != null && chosen.id.equals(id);
    }
    /** Bind a boss ID to a floor class already registered in a region or standalone variant. */
    public static void registerBossForVariant(String bossId, String floorId, Class<? extends Level> cls) {
        ContentRegistry.id(bossId);
        var floor = RouteGame.floor(floorId);
        if (floor == null || !floor.boss || !floorId.equals(variantClasses.get(cls))
                || variantBosses.containsKey(bossId) || RouteGame.hasBoss(bossId))
            throw new IllegalArgumentException("Invalid variant boss: " + bossId);
        RouteGame.registerBoss(bossId, floorId); variantBosses.put(bossId, cls);
    }
    public static boolean bossMatches(String id, Level level) {
        Class<? extends Level> cls = variantBosses.get(id);
        if (level == null) return false;
        if (cls != null) return level.getClass() == cls;
        // A level assigned to an alternate boss must not also award its native boss mark.
        return !variantBosses.containsValue(level.getClass());
    }
    /** Native fallback is untouched, including the native class factory. */
    public static Level createVariant(RouteRegistry.Floor<Level> floor) {
        if (!run.enabled()) return null;
        var options = variants.eligible(floor.id, context, run::unlocked, e -> true);
        // A standalone floor variant takes priority if selected; otherwise use the coherent region choice.
        var choice = options.isEmpty() ? null : ContentRegistry.choose(options, ContentRegistry.NATIVE_WEIGHT,
                run.fixed("variant."+floor.id, floor.address.storageKey()));
        if (choice != null) return Objects.requireNonNull(Reflection.newInstance(choice.value), "Invalid level factory: " + choice.id);
        var region = regionChoice(floor.region);
        Class<? extends Level> cls = region == null ? null : region.value.get(floor.id);
        return cls == null ? null : Objects.requireNonNull(Reflection.newInstance(cls), "Invalid region floor: " + floor.id);
    }
    private static final class FloorEvent {
        final String id, floor, unlock; final double chance;
        final Predicate<RouteRegistry.Context> condition; final Consumer<Level> placement;
        FloorEvent(String id, String floor, String unlock, double chance, Predicate<RouteRegistry.Context> condition, Consumer<Level> placement) {
            this.id=ContentRegistry.id(id); this.floor=floor; this.unlock=unlock == null ? null : ContentRegistry.id(unlock);
            if (!(chance > 0 && chance <= 1)) throw new IllegalArgumentException("Invalid event chance");
            this.chance=chance; this.condition=Objects.requireNonNull(condition); this.placement=Objects.requireNonNull(placement);
        }
    }
    /** Placement runs only after fresh generation; no automatic completion event or rewards. */
    public static void registerFloorEvent(String id, String floorId, String unlock, double chance,
                                          Predicate<RouteRegistry.Context> condition, Consumer<Level> placement) {
        if (RouteGame.floor(floorId) == null) throw new IllegalArgumentException("Unknown event floor");
        FloorEvent event = new FloorEvent(id, floorId, unlock, chance, condition, placement);
        if (floorEvents.putIfAbsent(event.id,event) != null) throw new IllegalArgumentException("Duplicate floor event: " + id);
    }
    public static void decorate(Level level) {
        if (!run.enabled()) return;
        var floor = RouteGame.currentFloor(); if (floor == null) return;
        for (FloorEvent event : floorEvents.values()) {
            if (!floor.id.equals(event.floor) || (event.unlock != null && !run.unlocked(event.unlock)) || !event.condition.test(context)) continue;
            if (run.fixed("event."+event.id, floor.address.storageKey()) >= event.chance) continue;
            long localSeed = (long)(run.fixed("placement."+event.id, floor.address.storageKey()) * 0x1.0p53);
            Random.pushGenerator(localSeed);
            try { event.placement.accept(level); } finally { Random.popGenerator(); }
        }
    }
    /** Call on actual gameplay completion, not while generating a floor. */
    public static void emit(String id) { MetaGame.event("content." + ContentRegistry.id(id)); }
}
