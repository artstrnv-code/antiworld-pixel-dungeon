package com.shatteredpixel.shatteredpixeldungeon.meta;

import java.util.*;
import java.util.function.Predicate;

/** GPL-3.0-or-later. Platform-independent registry and profile state. */
public final class MetaProgress {
    public enum Difficulty { NORMAL, HARD }
    public enum Mark { NONE, NORMAL, HARD }

    /** A run event uses stable IDs, independent of translated names or depth. */
    public static final class Event {
        public final String id, hero;
        public final Difficulty difficulty;
        public final boolean eligible;
        public Event(String id, String hero, Difficulty difficulty, boolean eligible) {
            this.id = key(id); this.hero = key(hero);
            this.difficulty = Objects.requireNonNull(difficulty); this.eligible = eligible;
        }
    }
    public static final class Unlock {
        public final String id;
        private final Predicate<Event> condition;
        public Unlock(String id, Predicate<Event> condition) {
            this.id = key(id); this.condition = Objects.requireNonNull(condition);
        }
        /** Reusable class-specific unlock rule. */
        public static Unlock forHeroEvent(String id, String eventId, String heroId) {
            String event = key(eventId), hero = key(heroId);
            return new Unlock(id, e -> e.id.equals(event) && e.hero.equals(hero));
        }
    }
    private final Set<String> deferredMarks = new HashSet<>();
    private final Map<String,String> marks = new LinkedHashMap<>(); // mark ID -> event ID
    private final Map<String,Unlock> unlocks = new LinkedHashMap<>();
    private final Map<String,Mark> earned = new TreeMap<>();
    private final Set<String> opened = new TreeSet<>();

    public void registerMark(String id, String eventId) {
        String old=marks.putIfAbsent(key(id),key(eventId));
        if(old!=null && !(old.equals(eventId)&&deferredMarks.remove(id)))throw new IllegalArgumentException("Duplicate mark: " + id);
    }
    /** Record a mark without adding it to completion totals. A later registerMark promotes it. */
    public void registerDeferredMark(String id,String eventId){registerMark(id,eventId);deferredMarks.add(id);}
    public void registerUnlock(Unlock rule) {
        if (unlocks.putIfAbsent(rule.id, rule) != null) throw new IllegalArgumentException("Duplicate unlock: " + rule.id);
    }
    public boolean hasMark(String id) { return marks.containsKey(id); }
    public Set<String> markIds() { Set<String> visible=new LinkedHashSet<>(marks.keySet());visible.removeAll(deferredMarks);return Collections.unmodifiableSet(visible); }
    public Set<String> unlockIds() { return Collections.unmodifiableSet(new LinkedHashSet<>(unlocks.keySet())); }
    public Mark mark(String hero, String id) { return earned.getOrDefault(key(hero) + "/" + key(id), Mark.NONE); }
    public boolean isUnlocked(String id) { return opened.contains(key(id)); }
    public boolean grant(String id) { return opened.add(key(id)); }

    /** Counts only currently registered marks; Hard also counts as Normal. */
    public static final class Completion {
        public final int normal, hard, total;
        private Completion(int normal, int hard, int total) {
            this.normal = normal; this.hard = hard; this.total = total;
        }
        public boolean allHard() { return total > 0 && hard == total; }
    }
    public Completion completion(Collection<String> heroes) {
        Set<String> uniqueHeroes = new LinkedHashSet<>();
        for (String hero : heroes) uniqueHeroes.add(key(hero));
        int normal = 0, hard = 0, total = 0;
        for (String hero : uniqueHeroes) for (String id : markIds()) {
            Mark grade = mark(hero, id);
            total++;
            if (grade != Mark.NONE) normal++;
            if (grade == Mark.HARD) hard++;
        }
        return new Completion(normal, hard, total);
    }

    /** Evaluate all predicates before writing rewards, so a failed rule cannot leave partial progress. */
    public boolean record(Event event) {
        if (!event.eligible) return false;
        Mark grade = event.difficulty == Difficulty.HARD ? Mark.HARD : Mark.NORMAL;
        List<String> nextMarks = new ArrayList<>(), nextUnlocks = new ArrayList<>();
        for (Map.Entry<String,String> definition : marks.entrySet()) {
            if (!definition.getValue().equals(event.id)) continue;
            String id = event.hero + "/" + definition.getKey();
            if (earned.getOrDefault(id, Mark.NONE).ordinal() < grade.ordinal()) nextMarks.add(id);
        }
        for (Unlock rule : unlocks.values()) {
            if (!opened.contains(rule.id) && rule.condition.test(event)) nextUnlocks.add(rule.id);
        }
        for (String id : nextMarks) earned.put(id, grade);
        opened.addAll(nextUnlocks);
        return !nextMarks.isEmpty() || !nextUnlocks.isEmpty();
    }
    public String[] exportMarks() {
        List<String> rows = new ArrayList<>();
        earned.forEach((id, grade) -> rows.add(id + "=" + grade.name()));
        return rows.toArray(new String[0]);
    }
    public String[] exportUnlocks() { return opened.toArray(new String[0]); }

    /** Validate the entire snapshot before replacing state. Preserve unknown IDs for future versions. */
    public void restore(String[] markRows, String[] unlockRows) {
        Map<String,Mark> next = new TreeMap<>(); Set<String> nextUnlocks = new TreeSet<>();
        for (String row : Objects.requireNonNull(markRows)) {
            String[] pair = row.split("=", -1);
            if (pair.length != 2) throw new IllegalArgumentException("Invalid mark record");
            String[] ids = pair[0].split("/", -1);
            if (ids.length != 2) throw new IllegalArgumentException("Invalid mark ID");
            key(ids[0]); key(ids[1]);
            Mark grade = Mark.valueOf(pair[1]);
            if (grade == Mark.NONE || next.put(pair[0], grade) != null) throw new IllegalArgumentException("Invalid grade or duplicate");
        }
        for (String id : Objects.requireNonNull(unlockRows)) nextUnlocks.add(key(id));
        earned.clear(); earned.putAll(next); opened.clear(); opened.addAll(nextUnlocks);
    }
    public static Difficulty readDifficulty(String id) {
        if ("HARD".equals(id)) return Difficulty.HARD;
        return Difficulty.NORMAL;
    }
    private static String key(String id) {
        if (id == null || !id.matches("[a-zA-Z0-9_.-]+")) throw new IllegalArgumentException("Invalid stable ID: " + id);
        return id;
    }
}
