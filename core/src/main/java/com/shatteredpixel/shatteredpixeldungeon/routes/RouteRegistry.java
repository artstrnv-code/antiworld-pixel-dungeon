package com.shatteredpixel.shatteredpixeldungeon.routes;

import java.util.*;
import java.util.function.Predicate;
import java.util.function.Supplier;

/** GPL-3.0-or-later. Engine-independent definitions for the dungeon graph. */
public final class RouteRegistry<F> {
    // SPD uses depth as a scaling/visual coordinate. Branches 0 and 1 are native.
    public static final int MAX_NATIVE_DEPTH=26, MAX_DEPTH=40, MAX_BRANCH=1000000;
    public static boolean validAddress(int depth,int branch){
        return branch>=0&&branch<=MAX_BRANCH&&depth>=1&&depth<=(branch<2?MAX_NATIVE_DEPTH:branch==66?MAX_DEPTH:29);
    }
    public static String id(String value) {
        if (value == null || !value.matches("[A-Za-z0-9_.-]+"))
            throw new IllegalArgumentException("Invalid stable ID: " + value);
        return value;
    }
    public static final class Address {
        public final int depth, branch;
        public Address(int depth, int branch) {
            if (!validAddress(depth,branch))
                throw new IllegalArgumentException("Unsupported floor coordinates: " + depth + "/" + branch);
            this.depth = depth; this.branch = branch;
        }
        public int storageKey() { return depth + 1000 * branch; }
        @Override public boolean equals(Object o) {
            if (!(o instanceof Address)) return false;
            Address a = (Address)o; return depth == a.depth && branch == a.branch;
        }
        @Override public int hashCode() { return storageKey(); }
        @Override public String toString() { return depth + "/" + branch; }
    }
    public static final class Floor<F> {
        public final String id, region;
        public final Address address;
        public final boolean boss, shop;
        private final Supplier<? extends F> factory;
        public Floor(String id, String region, Address address, boolean boss, boolean shop, Supplier<? extends F> factory) {
            this.id = id(id); this.region = id(region); this.address = Objects.requireNonNull(address);
            this.boss = boss; this.shop = shop; this.factory = Objects.requireNonNull(factory);
        }
        public F create() { return Objects.requireNonNull(factory.get(), "Null level factory: " + id); }
    }
    public interface Context {
        boolean event(String id);
        boolean visited(String floorId);
        boolean unlocked(String id);
    }
    public static Predicate<Context> always() { return c -> true; }
    public static Predicate<Context> after(String id) { String key = id(id); return c -> c.event(key); }
    public static Predicate<Context> unlocked(String id) { String key = id(id); return c -> c.unlocked(key); }
    public enum Direction { DESCEND, ASCEND }
    public static final class Route {
        public final String id, from, to, arrival;
        public final Direction direction;
        private final Predicate<Context> gate;
        /** arrival is the stable anchor on the destination floor, or a native type name. */
        public Route(String id, String from, String to, String arrival, Direction direction, Predicate<Context> gate) {
            this.id = id(id); this.from = id(from); this.to = id(to); this.arrival = id(arrival);
            this.direction = Objects.requireNonNull(direction); this.gate = Objects.requireNonNull(gate);
        }
        public boolean allowed(Context context) { return gate.test(context); }
    }
    public static final class Ending {
        public final String id;
        private final Predicate<Context> condition;
        public Ending(String id, Predicate<Context> condition) {
            this.id = id(id); this.condition = Objects.requireNonNull(condition);
        }
        public boolean allowed(Context context) { return condition.test(context); }
    }
    private final Set<String> regions = new LinkedHashSet<>();
    private final Map<String,Floor<F>> floors = new LinkedHashMap<>();
    private final Map<Address,Floor<F>> addresses = new HashMap<>();
    private final Map<String,Route> routes = new LinkedHashMap<>();
    private final Map<String,Ending> endings = new LinkedHashMap<>();
    private final Map<String,String> bosses = new LinkedHashMap<>();
    public void registerRegion(String id) {
        if (!regions.add(id(id))) throw new IllegalArgumentException("Duplicate region: " + id);
    }
    public void registerFloor(Floor<F> floor) {
        if (!regions.contains(floor.region) || floors.containsKey(floor.id) || addresses.containsKey(floor.address))
            throw new IllegalArgumentException("Unknown region or duplicate floor: " + floor.id);
        floors.put(floor.id, floor); addresses.put(floor.address, floor);
    }
    public void registerRoute(Route route) {
        if (!floors.containsKey(route.from) || !floors.containsKey(route.to) || route.from.equals(route.to)
                || routes.putIfAbsent(route.id, route) != null)
            throw new IllegalArgumentException("Invalid or duplicate route: " + route.id);
    }
    public void registerBoss(String bossId, String floorId) {
        Floor<F> f = floors.get(id(floorId));
        if (f == null || !f.boss || bosses.putIfAbsent(id(bossId), floorId) != null)
            throw new IllegalArgumentException("Invalid or duplicate boss: " + bossId);
    }
    public boolean hasBoss(String id) { return bosses.containsKey(id); }
    public boolean bossAt(String bossId, String floorId) { return floorId != null && floorId.equals(bosses.get(bossId)); }
    public void registerEnding(Ending ending) {
        if (endings.putIfAbsent(ending.id, ending) != null) throw new IllegalArgumentException("Duplicate ending: " + ending.id);
    }
    public Floor<F> floor(String id) { return floors.get(id); }
    public List<Floor<F>> floors() { return Collections.unmodifiableList(new ArrayList<>(floors.values())); }
    public Floor<F> floor(Address address) { return addresses.get(address); }
    public Route route(String id) { return routes.get(id); }
    public Ending ending(String id) { return endings.get(id); }
    public List<Route> routesFrom(String floor) {
        List<Route> result = new ArrayList<>();
        for (Route r : routes.values()) if (r.from.equals(floor)) result.add(r);
        return Collections.unmodifiableList(result);
    }
    public Set<String> regions() { return Collections.unmodifiableSet(new LinkedHashSet<>(regions)); }
    /** Separate seed domain for alternate branches; native RNG sequence is left untouched. */
    public static long alternateSeed(long seed, Address address) {
        long z = seed + 0x9e3779b97f4a7c15L * address.storageKey();
        z = (z ^ (z >>> 30)) * 0xbf58476d1ce4e5b9L;
        z = (z ^ (z >>> 27)) * 0x94d049bb133111ebL;
        return z ^ (z >>> 31);
    }
}
