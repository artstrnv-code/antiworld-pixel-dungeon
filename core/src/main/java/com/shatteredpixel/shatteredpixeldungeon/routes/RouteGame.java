package com.shatteredpixel.shatteredpixeldungeon.routes;

import com.shatteredpixel.shatteredpixeldungeon.content.ContentGame;

import com.shatteredpixel.shatteredpixeldungeon.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.meta.MetaGame;
import com.shatteredpixel.shatteredpixeldungeon.scenes.InterlevelScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.RankingsScene;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.watabou.noosa.Game;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;
import java.io.IOException;
import java.util.HashSet;
import java.util.List;
import java.util.ArrayList;
import java.util.Map;
import java.util.LinkedHashMap;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.Set;
import java.util.function.Supplier;

/** GPL-3.0-or-later. Adapter between the dungeon graph and SPD's existing transition engine. */
public final class RouteGame {
    private static final RouteRegistry<Level> graph = new RouteRegistry<>();
    private static final RouteRun run = new RouteRun(MetaGame::isUnlocked);
    private static final Set<String> localFalls = new HashSet<>();
    private static final Set<Integer> mainProgressionBranches = new HashSet<>();
    private static final Map<String,Consumer<Level>> entryMigrations = new LinkedHashMap<>();
    private static final Map<String,java.util.function.BiConsumer<Level,LevelTransition>> arrivalHooks = new LinkedHashMap<>();
    private static final Map<String,List<Consumer<Level>>> placements = new LinkedHashMap<>();
    private static final String SCHEMA = "fork_routes_schema", EVENTS = "fork_route_events",
            VISITS = "fork_route_visits", ENDING = "fork_ending", FLOOR = "fork_floor_id";
    static {
        nativeRegion("sewers", 1, SewerLevel::new, SewerBossLevel::new, false);
        nativeRegion("prison", 6, PrisonLevel::new, PrisonBossLevel::new, true);
        nativeRegion("caves", 11, CavesLevel::new, CavesBossLevel::new, true);
        nativeRegion("city", 16, CityLevel::new, CityBossLevel::new, true);
        nativeRegion("halls", 21, HallsLevel::new, HallsBossLevel::new, false);
        graph.registerRegion("amulet_chamber");
        nativeFloor("amulet_chamber", 26, 0, false, false, LastLevel::new);
        graph.registerRegion("mines"); graph.registerRegion("vault");
        for (int i=11; i<=14; i++) nativeFloor("mines", i, 1, false, false, MiningLevel::new);
        for (int i=16; i<=19; i++) nativeFloor("vault", i, 1, false, false, VaultLevel::new);
        graph.registerBoss("goo", "sewers.5"); graph.registerBoss("tengu", "prison.10");
        graph.registerBoss("dm300", "caves.15"); graph.registerBoss("dwarf_king", "city.20");
        graph.registerBoss("yog", "halls.25");
        graph.registerEnding(new RouteRegistry.Ending("amulet", RouteRegistry.after("native.win.amulet")));
        graph.registerEnding(new RouteRegistry.Ending("surface", RouteRegistry.after("native.win.surface")));
    }
    private RouteGame() {}
    private static void nativeRegion(String id, int start, Supplier<? extends Level> normal,
                                     Supplier<? extends Level> boss, boolean shop) {
        graph.registerRegion(id);
        for (int i=start; i<start+4; i++) nativeFloor(id, i, 0, false, shop && i==start, normal);
        nativeFloor(id, start+4, 0, true, false, boss);
    }
    private static void nativeFloor(String region, int depth, int branch, boolean boss, boolean shop,
                                    Supplier<? extends Level> factory) {
        graph.registerFloor(new RouteRegistry.Floor<>(region + "." + depth, region,
                new RouteRegistry.Address(depth, branch), boss, shop, factory));
    }
    public static void registerRegion(String id) { graph.registerRegion(id); }
    public static void registerFloor(RouteRegistry.Floor<Level> floor) {
        if (floor.address.branch < 2) throw new IllegalArgumentException("Native branches are reserved");
        graph.registerFloor(floor);
    }
    public static void registerRoute(RouteRegistry.Route route) { graph.registerRoute(route); }
    /** Register before gameplay. Hooks run once on newly generated floors, not on reload. */
    public static void registerPlacement(String floorId, Consumer<Level> placement) {
        if (graph.floor(floorId) == null) throw new IllegalArgumentException("Unknown floor: " + floorId);
        placements.computeIfAbsent(floorId, ignored -> new ArrayList<>()).add(Objects.requireNonNull(placement));
    }
    public static void decorate(Level level) {
        RouteRegistry.Floor<Level> f = currentFloor();
        List<Consumer<Level>> hooks = f == null ? null : placements.get(f.id);
        if (hooks == null) return; // no RNG or map changes for native content without hooks
        Random.pushGenerator(Dungeon.seedCurDepth() ^ 0x1f6e6b9718c5aa43L ^ (Dungeon.extendedSeed==null?0:Dungeon.extendedSeed.regionSeed()));
        try { for (Consumer<Level> hook : hooks) hook.accept(level); }
        finally { Random.popGenerator(); }
    }
    /** A terminal arena may use real chasms without falling into an undefined next region. */
    public static void registerMainProgressionBranch(int branch) {
        if(branch<2)throw new IllegalArgumentException("Reserved native branch");
        mainProgressionBranches.add(branch);
    }
    public static boolean mainProgression(int branch) {return branch==0||mainProgressionBranches.contains(branch);}
    public static void registerEntryMigration(String floorId,Consumer<Level> hook) {
        if(graph.floor(floorId)==null||entryMigrations.putIfAbsent(floorId,Objects.requireNonNull(hook))!=null)
            throw new IllegalArgumentException("Unknown or duplicate migration floor: "+floorId);
    }
    public static void migrateEntry(Level level) {
        RouteRegistry.Floor<Level> f=currentFloor();
        if(f!=null&&entryMigrations.containsKey(f.id))entryMigrations.get(f.id).accept(level);
    }
    public static void registerArrivalHook(String floorId,java.util.function.BiConsumer<Level,LevelTransition> hook) {
        if(graph.floor(floorId)==null||arrivalHooks.putIfAbsent(floorId,Objects.requireNonNull(hook))!=null)
            throw new IllegalArgumentException("Unknown or duplicate arrival floor: "+floorId);
    }
    public static void registerLocalFall(String floorId) {
        if (graph.floor(floorId)==null) throw new IllegalArgumentException("Unknown fall floor: "+floorId);
        localFalls.add(floorId);
    }
    public static boolean localFall() {
        RouteRegistry.Floor<Level> f=currentFloor(); return RagnarokRoutes.extra(Dungeon.depth) || f!=null && localFalls.contains(f.id);
    }
    public static void registerBoss(String id, String floorId) { graph.registerBoss(id, floorId); }
    public static void registerEnding(RouteRegistry.Ending ending) { graph.registerEnding(ending); }
    public static RouteRegistry.Floor<Level> floor(int depth, int branch) {
        if (RagnarokDepthRules.extra(depth)) return RagnarokRoutes.extraFloor(depth,branch);
        if (!RouteRegistry.validAddress(depth,branch)) return null;
        return graph.floor(new RouteRegistry.Address(depth, branch));
    }
    public static RouteRegistry.Floor<Level> floor(String id) { return graph.floor(id); }
    public static boolean hasRegion(String id) { return graph.regions().contains(id); }
    public static List<RouteRegistry.Floor<Level>> floors() { return graph.floors(); }
    public static boolean hasBoss(String id) { return graph.hasBoss(id); }
    public static RouteRegistry.Floor<Level> currentFloor() { return floor(Dungeon.depth, Dungeon.branch); }
    public static Level create(int depth, int branch) {
        RouteRegistry.Floor<Level> f = floor(depth, branch);
        if (f != null) {
            if(branch==1&&depth>=11&&depth<=14&&com.shatteredpixel.shatteredpixeldungeon.content.DinosaurContent.selected())return new ResinCaveLevel();
            if (RagnarokRoutes.extra(depth)) return f.create();
            Level variant = ContentGame.createVariant(f);
            return variant != null ? variant : f.create();
        }
        if (branch >= 2) throw new IllegalStateException("Unregistered alternate floor: " + depth + "/" + branch);
        return new DeadEndLevel(); // preserve native fallback
    }
    public static boolean boss(int depth, int branch) {
        RouteRegistry.Floor<Level> f = floor(depth, branch); return f != null && f.boss;
    }
    public static boolean shop(int depth, int branch) {
        RouteRegistry.Floor<Level> f = floor(depth, branch); return f != null && f.shop;
    }
    public static long seed(long seed, int depth, int branch) {
        return RouteRegistry.alternateSeed(seed, new RouteRegistry.Address(depth, branch));
    }
    public static String ending() { return run.ending(); }
    public static void beginRun() { run.reset(); com.shatteredpixel.shatteredpixeldungeon.content.ReverseGravityAPI.reset(); }
    public static void recordEvent(String id) { run.record(id); }
    public static RouteRegistry.Context context() { return run; }
    public static List<RouteRegistry.Route> routesFrom(String floorId) { return graph.routesFrom(floorId); }
    public static boolean canUse(String routeId) {
        RouteRegistry.Route r = graph.route(routeId);
        RouteRegistry.Floor<Level> from = currentFloor();
        return r != null && from != null && from.id.equals(r.from) && r.allowed(run);
    }
    public static void arrived() {
        RouteRegistry.Floor<Level> f = currentFloor();
        if (f != null && !run.visited(f.id)) {
            run.visit(f.id); MetaGame.event("visit." + f.id);
            // The route ID is stable across saves and is the single source of
            // truth for first visits to alternate, mirror, and Ragnarok floors.
            Badges.validateLocationVisit(f.id);
        }
    }
    public static void store(Bundle bundle) {
        bundle.put(SCHEMA, 1); bundle.put(EVENTS, run.events()); bundle.put(VISITS, run.visits());
        bundle.put(ENDING, run.ending() == null ? "" : run.ending());
        RouteRegistry.Floor<Level> f = currentFloor();
        if (f != null) bundle.put(FLOOR, f.id);
    }
    public static void restore(Bundle bundle) throws IOException {
        run.reset();
        RouteRegistry.Floor<Level> f = currentFloor();
        if (Dungeon.branch >= 2 && f == null) throw new IOException("Missing alternate floor definition");
        if (!bundle.contains(SCHEMA)) return; // DEV1 save
        try {
            if (bundle.getInt(SCHEMA) != 1) throw new IllegalArgumentException("Unknown routes schema");
            if (bundle.contains(FLOOR) && (f == null || !f.id.equals(bundle.getString(FLOOR))))
                throw new IllegalArgumentException("Floor ID/coordinates mismatch");
            run.restore(bundle.getStringArray(EVENTS), bundle.getStringArray(VISITS), bundle.getString(ENDING));
        } catch (RuntimeException ex) { throw new IOException("Invalid route run data", ex); }
    }
    /** Add an explicit link at a cell chosen by the content author; no auto-generated content. */
    public static LevelTransition place(Level level, int cell, String routeId) {
        RouteRegistry.Route r = graph.route(routeId);
        RouteRegistry.Floor<Level> from = currentFloor();
        if (r == null || from == null || !from.id.equals(r.from) || cell < 0 || cell >= level.length()) throw new IllegalArgumentException("Invalid route placement: " + routeId);
        // During generation Dungeon.level is null; use the level being built, not the global one.
        for (LevelTransition existing : level.transitions) {
            if (existing.inside(level.cellToPoint(cell))) throw new IllegalArgumentException("Overlapping route placement: " + routeId);
        }
        RouteRegistry.Floor<Level> to = graph.floor(r.to);
        LevelTransition.Type type = r.direction == RouteRegistry.Direction.DESCEND
                ? LevelTransition.Type.BRANCH_EXIT : LevelTransition.Type.BRANCH_ENTRANCE;
        LevelTransition.Type destType = r.direction == RouteRegistry.Direction.DESCEND
                ? LevelTransition.Type.REGULAR_ENTRANCE : LevelTransition.Type.REGULAR_EXIT;
        LevelTransition t = new LevelTransition(level, cell, type, to.address.depth, to.address.branch, destType);
        level.transitions.add(t); return bind(level, t, routeId);
    }
    /** An inert staircase is a reservation, not a route to a nonexistent floor. */
    public static LevelTransition reserveExit(Level level,int cell,String id) {
        RouteRegistry.Floor<Level> f=currentFloor();
        if(f==null||cell<0||cell>=level.length())throw new IllegalArgumentException("Invalid reserved exit");
        for(LevelTransition t:level.transitions)if(t.inside(level.cellToPoint(cell)))throw new IllegalArgumentException("Overlapping reserved exit");
        LevelTransition t=new LevelTransition(level,cell,LevelTransition.Type.BRANCH_EXIT,f.address.depth,f.address.branch,LevelTransition.Type.REGULAR_ENTRANCE);
        t.forkReserved=RouteRegistry.id(id);level.transitions.add(t);return t;
    }
    /** Bind an existing entrance/exit to an explicit link without changing its terrain or type. */
    public static LevelTransition bind(Level level, LevelTransition t, String routeId) {
        RouteRegistry.Route r = graph.route(routeId);
        RouteRegistry.Floor<Level> from = currentFloor();
        if (r == null || from == null || !from.id.equals(r.from) || !level.transitions.contains(t)
                || t.type == LevelTransition.Type.SURFACE || t.forkRoute != null || t.forkReserved != null)
            throw new IllegalArgumentException("Invalid route binding: " + routeId);
        RouteRegistry.Floor<Level> to = graph.floor(r.to);
        t.destDepth = to.address.depth; t.destBranch = to.address.branch;
        t.forkRoute = r.id; return t;
    }
    /** Validate explicit geometry and prevent falls into nonexistent alternate floors. */
    public static void validateLevel(Level level) {
        if (Dungeon.branch < 2 || level instanceof RagnarokExtraLevel) return;
        Set<String> anchors = new HashSet<>();
        if (level.transitions.isEmpty()) throw new IllegalStateException("Alternate floor needs an arrival point");
        for (LevelTransition t : level.transitions) {
            if (t.cell() < 0 || t.cell() >= level.length() || level.invalidHeroPos(t.cell()))
                throw new IllegalStateException("Invalid alternate transition cell");
            if (t.forkAnchor != null && !anchors.add(t.forkAnchor))
                throw new IllegalStateException("Duplicate alternate anchor: " + t.forkAnchor);
            if (t.forkReserved != null && (t.forkRoute!=null||t.destDepth!=Dungeon.depth||t.destBranch!=Dungeon.branch))
                throw new IllegalStateException("Invalid reserved exit");
            if (t.forkRoute != null && !matchesRoute(t))
                throw new IllegalStateException("Invalid alternate route: " + t.forkRoute);
            if (t.type == LevelTransition.Type.SURFACE)
                throw new IllegalStateException("Alternate floors must use registered endings, not surface stairs");
        }
        if (!localFall() && floor(Dungeon.depth+1, Dungeon.branch) == null && level.pit != null) {
            for (boolean pit : level.pit) if (pit) throw new IllegalStateException("Alternate chasm without a floor below");
        }
    }
    /** Mark an exact arrival point, including a reverse link if desired. */
    public static LevelTransition anchor(LevelTransition transition, String id) {
        transition.forkAnchor = RouteRegistry.id(id); return transition;
    }
    public static boolean allowed(LevelTransition t) {
        if(Dungeon.level instanceof RagnarokExtraLevel) {
            if(t.forkReserved!=null) return false;
            if(t.type==LevelTransition.Type.SURFACE) return true;
            if(floor(t.destDepth,t.destBranch)==null) return false;
            if(t.ragnarokRoute==null) return Dungeon.branch<2 || t.type==LevelTransition.Type.REGULAR_EXIT;
            RouteRegistry.Route r=graph.route(t.ragnarokRoute);
            return r!=null && r.allowed(run);
        }
        if(Dungeon.level instanceof FinalDesertLevel&&((FinalDesertLevel)Dungeon.level).terminal())return false;
        if(t.forkReserved!=null)return false;
        if(Dungeon.level instanceof SaucerLevel.Arena&&!((SaucerLevel.Arena)Dungeon.level).defeated())return false;
        if(Dungeon.level instanceof ReactorLevel.Arena){ReactorLevel.Arena arena=(ReactorLevel.Arena)Dungeon.level;if(!arena.defeated()||!arena.endingDone())return false;}
        if(Dungeon.level instanceof AlienLevel.Arena && !((AlienLevel.Arena)Dungeon.level).defeated())return false;
        if(Dungeon.level instanceof JasgBossLevel && com.shatteredpixel.shatteredpixeldungeon.content.JasgContent.EXIT.equals(t.forkRoute) && !((JasgBossLevel)Dungeon.level).defeated())return false;
        if(Dungeon.level instanceof VoidLevel && !((VoidLevel)Dungeon.level).allowRoute(t))return false;
        if(Dungeon.level instanceof TearKingLevel && com.shatteredpixel.shatteredpixeldungeon.content.TearsContent.down(20).equals(t.forkRoute) && !((TearKingLevel)Dungeon.level).defeated())return false;
        if (t.forkRoute == null) return Dungeon.branch < 2 && t.destBranch < 2;
        return matchesRoute(t) && graph.route(t.forkRoute).allowed(run);
    }
    private static boolean matchesRoute(LevelTransition t) {
        RouteRegistry.Route r = graph.route(t.forkRoute);
        RouteRegistry.Floor<Level> from = currentFloor();
        if (r == null || from == null || !from.id.equals(r.from)) return false;
        RouteRegistry.Floor<Level> to = graph.floor(r.to);
        return to.address.depth == t.destDepth && to.address.branch == t.destBranch;
    }
    /** Called before native quest-specific overrides, which only understand native branches. */
    public static boolean activate(Hero hero, LevelTransition t) {
        if (t.forkRoute == null || Dungeon.level.locked || !hero.isAlive() || !com.shatteredpixel.shatteredpixeldungeon.content.GiantHeroAPI.touches(hero,t) || !allowed(t)) return false;
        if(Dungeon.level instanceof TearKingLevel && com.shatteredpixel.shatteredpixeldungeon.content.TearsContent.down(20).equals(t.forkRoute) && !((TearKingLevel)Dungeon.level).transporting())return Dungeon.level.activateTransition(hero,t);
        if (com.shatteredpixel.shatteredpixeldungeon.content.MirrorContent.ENTRY.equals(t.forkRoute))
            return com.shatteredpixel.shatteredpixeldungeon.content.MirrorContent.prompt(hero,t,()->activateDirect(t));
        return activateDirect(t);
    }
    /** Item-driven traversal does not create a permanent staircase under the hero. */
    public static boolean activateItemRoute(Hero hero,String routeId){
        if(Dungeon.level instanceof FinalDesertLevel&&((FinalDesertLevel)Dungeon.level).terminal())return false;
        RouteRegistry.Route r=graph.route(routeId);
        RouteRegistry.Floor<Level> from=currentFloor();
        if(r==null||from==null||!r.from.equals(from.id)||!r.allowed(run)||hero==null||!hero.isAlive()||Dungeon.level.locked)return false;
        RouteRegistry.Floor<Level> to=graph.floor(r.to);
        LevelTransition t=new LevelTransition(Dungeon.level,hero.pos,LevelTransition.Type.BRANCH_EXIT,to.address.depth,to.address.branch,LevelTransition.Type.REGULAR_ENTRANCE);
        t.forkRoute=r.id;
        return activateDirect(t);
    }
    private static boolean activateDirect(LevelTransition t){
        Level.beforeTransition(); InterlevelScene.curTransition = t;
        InterlevelScene.mode = graph.route(t.forkRoute).direction == RouteRegistry.Direction.DESCEND
                ? InterlevelScene.Mode.DESCEND : InterlevelScene.Mode.ASCEND;
        Game.switchScene(InterlevelScene.class); return true;
    }
    public static LevelTransition arrival(Level level, LevelTransition source) throws IOException {
        if(level instanceof RagnarokExtraLevel) return level.getTransition(source.type==LevelTransition.Type.REGULAR_EXIT||source.type==LevelTransition.Type.BRANCH_EXIT?LevelTransition.Type.REGULAR_ENTRANCE:LevelTransition.Type.REGULAR_EXIT);
        source=RagnarokRoutes.arrivalSource(source);
        RouteRegistry.Floor<Level> dest=currentFloor();
        if(dest!=null&&arrivalHooks.containsKey(dest.id))arrivalHooks.get(dest.id).accept(level,source);
        if (source.forkRoute == null) return level.getTransition(source.destType);
        RouteRegistry.Route r = graph.route(source.forkRoute);
        if (r == null || currentFloor() == null || !r.to.equals(currentFloor().id))
            throw new IOException("Missing or mismatched route destination: " + source.forkRoute);
        LevelTransition match = null;
        for (LevelTransition t : level.transitions) {
            if (r.arrival.equals(t.forkAnchor) || (t.forkAnchor == null && t.forkRoute == null && r.arrival.equals(t.type.name()))) {
                if (match != null) throw new IOException("Ambiguous route arrival: " + r.arrival);
                match = t;
            }
        }
        if (match == null || match.cell() < 0 || match.cell() >= level.length() || level.invalidHeroPos(match.cell()))
            throw new IOException("Invalid route arrival: " + r.arrival);
        return match;
    }
    public static void traversed(LevelTransition transition) {
        if(RagnarokRoutes.extra(Dungeon.depth)) return; // record the original edge only on final arrival
        String id=transition.ragnarokRoute!=null?transition.ragnarokRoute:transition.forkRoute;
        if (id != null) MetaGame.event("route." + id);
    }
    /** Bosses supplied by future content use this stable event, not their floor number. */
    public static boolean bossDefeated(String bossId) {
        RouteRegistry.Floor<Level> f = currentFloor();
        if (f == null || !graph.bossAt(bossId, f.id) || !ContentGame.bossMatches(bossId, Dungeon.level)) return false;
        MetaGame.event("boss." + bossId);
        com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.world.WorldPopulation.bossDefeated();
        com.shatteredpixel.shatteredpixeldungeon.content.VoidRouteAPI.bossDefeated();
        com.shatteredpixel.shatteredpixeldungeon.content.BonusRegionAPI.bossDefeated();
        com.shatteredpixel.shatteredpixeldungeon.content.TearsContent.offer();
        com.shatteredpixel.shatteredpixeldungeon.content.JasgContent.offer(bossId);
        BranchHintAPI.defeated(bossId);
        // Keep DEV1 event aliases for existing extension rules, but only after validation.
        switch (bossId) {
            case "goo": case "tengu": case "dm300": case "dwarf_king": case "yog":
                MetaGame.event(bossId); break;
        }
        return true;
    }
    public static void nativeEnding(String id) {
        if (!"amulet".equals(id) && !"surface".equals(id)) throw new IllegalArgumentException("Not a native ending");
        run.record("native.win." + id);
        if (run.finish(graph.ending(id))) MetaGame.event("ending." + id);
    }
    /** Custom successful ending. Content must supply its condition and invoke on the game/render thread. */
    public static boolean finish(String id, Object cause) {
        if (Dungeon.hero == null || !Dungeon.hero.isAlive() || cause == null || "amulet".equals(id) || "surface".equals(id)
                || !run.finish(graph.ending(id))) return false;
        MetaGame.event("ending." + id);
        Dungeon.win(cause); Dungeon.deleteGame(GamesInProgress.curSlot, true); Badges.saveGlobal();
        Game.switchScene(RankingsScene.class); return true;
    }
}
