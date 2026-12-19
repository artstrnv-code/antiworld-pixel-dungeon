// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.debug;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.content.ContentGame;
import com.shatteredpixel.shatteredpixeldungeon.content.FrozenContent;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.Trinket;
import com.shatteredpixel.shatteredpixeldungeon.journal.Catalog;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.InterlevelScene;
import com.watabou.utils.DeviceCompat;
import com.watabou.utils.Reflection;
import java.lang.reflect.Modifier;
import java.util.*;

/** Debug-only operations. Never grant global rewards, and never affect dailies. */
public final class DevToolsAPI {
    private static boolean nextRun, god;
    private static final String UNLOCK_ALL_KEY="apd_dev_unlock_all";
    public static boolean unlockAll(){return com.shatteredpixel.shatteredpixeldungeon.SPDSettings.getBoolean(UNLOCK_ALL_KEY,false) && !Dungeon.daily && !Dungeon.dailyReplay;}
    public static void toggleUnlockAll(){boolean enabled=!com.shatteredpixel.shatteredpixeldungeon.SPDSettings.getBoolean(UNLOCK_ALL_KEY,false);com.shatteredpixel.shatteredpixeldungeon.SPDSettings.put(UNLOCK_ALL_KEY,enabled);if(enabled)nextRun=true;}
    public static boolean god(){return (god && isDebugRun()) || com.shatteredpixel.shatteredpixeldungeon.jpm.game.JpmGameAPI.god();}
    public static void toggleGod(){if(canUse())god=!god;}
    public static void resetGod(){god=false;com.shatteredpixel.shatteredpixeldungeon.jpm.game.JpmGameAPI.resetGod();}
    public static boolean canOpen(){return !Dungeon.daily && !Dungeon.dailyReplay && Dungeon.hero != null && Dungeon.hero.isAlive();}
    /** Explicit opt-in: a converted save can no longer award profile rewards. */
    public static boolean enableCurrentRun(){
        if(!canOpen() || !ready())return false;
        Dungeon.debugRun=true;
        return true;
    }
    private DevToolsAPI() {}
    public static boolean extendedNumbers(){return true;}
    public static boolean labActive(){return isDebugRun()&&Dungeon.depth==0&&Dungeon.branch==999;}
    public static void registerLab(){
        com.shatteredpixel.shatteredpixeldungeon.routes.RouteGame.registerRegion("archaeology_dev");
        for(int depth=16;depth<=18;depth++)com.shatteredpixel.shatteredpixeldungeon.routes.RouteGame.registerFloor(
            new com.shatteredpixel.shatteredpixeldungeon.routes.RouteRegistry.Floor<com.shatteredpixel.shatteredpixeldungeon.levels.Level>(
                "archaeology.dev."+depth,"archaeology_dev",new com.shatteredpixel.shatteredpixeldungeon.routes.RouteRegistry.Address(depth,998),false,false,
                com.shatteredpixel.shatteredpixeldungeon.levels.ArchaeologyDevLevel::new));
        com.shatteredpixel.shatteredpixeldungeon.routes.RouteGame.registerRegion("dev_lab");
        com.shatteredpixel.shatteredpixeldungeon.routes.RouteGame.registerFloor(new com.shatteredpixel.shatteredpixeldungeon.routes.RouteRegistry.Floor<com.shatteredpixel.shatteredpixeldungeon.levels.Level>("dev_lab.0","dev_lab",new com.shatteredpixel.shatteredpixeldungeon.routes.RouteRegistry.Address(0,999),false,false,com.shatteredpixel.shatteredpixeldungeon.levels.DevTestLevel::new));
        com.shatteredpixel.shatteredpixeldungeon.routes.RouteGame.registerRoute(new com.shatteredpixel.shatteredpixeldungeon.routes.RouteRegistry.Route("dev.lab.return","dev_lab.0","sewers.1","entry",com.shatteredpixel.shatteredpixeldungeon.routes.RouteRegistry.Direction.ASCEND,c->Dungeon.debugRun));
    }
    public static boolean available() { return true; }
    public static boolean pending() { return nextRun; }
    public static void nextRun(boolean debug, String variant) {
        if (!available()) return;
        nextRun=debug;
        ContentGame.forceSewersForNextRun(debug ? variant : null);
    }
    public static boolean consumeNextRun() {
        god=false;
        boolean debug=available() && (nextRun||unlockAll()) && !Dungeon.daily && !Dungeon.dailyReplay;
        nextRun=false;
        if (!debug) ContentGame.forceSewersForNextRun(null);
        return debug;
    }
    /** Access to the tools is independent of the actor scheduler's current turn. */
    public static boolean isDebugRun() {
        return available() && Dungeon.debugRun && !Dungeon.daily && !Dungeon.dailyReplay;
    }
    public static boolean canUse() {
        // SPD leaves the current actor set to the hero while waiting for input.
        // A different actor's turn must still block debug mutations.
        return isDebugRun() && ready();
    }
    private static boolean ready(){
        return canOpen()
            && Dungeon.level != null && Dungeon.hero.ready && Dungeon.hero.paralysed == 0
            && !Dungeon.hero.resting && Dungeon.hero.curAction == null
            && Actor.isCurrentOrIdle(Dungeon.hero) && !com.watabou.noosa.Game.switchingScene();
    }
    public static List<Class<? extends Item>> items() {
        Set<Class<? extends Item>> result = new LinkedHashSet<>(ContentGame.registeredItems().keySet());
        for (Catalog cat: Catalog.values()) for (Class<?> type: cat.items()) addItem(result,type);
        for (Generator.Category cat:Generator.Category.values()) if (cat.classes!=null)
            for(Class<?> type:cat.classes) addItem(result,type);
        ArrayList<Class<? extends Item>> sorted=new ArrayList<>(result);
        sorted.sort(Comparator.comparing(Class::getSimpleName));
        return sorted;
    }
    private static void addItem(Set<Class<? extends Item>> set, Class<?> type) {
        if (!Item.class.isAssignableFrom(type) || Modifier.isAbstract(type.getModifiers()) || !Modifier.isPublic(type.getModifiers())) return;
        try { type.getConstructor(); set.add(type.asSubclass(Item.class)); } catch(NoSuchMethodException ignored) {}
    }
    public static Item make(Class<? extends Item> type) { return Reflection.newInstance(type); }
    public static void give(Class<? extends Item> type, int level, int count) {
        if (!canUse()) return;
        if(count<1 || level<0) throw new IllegalArgumentException("Invalid quantity or level");
        Item item=make(type);
        if (item==null) throw new IllegalArgumentException("Cannot construct item");
        for(int i=0;i<(item.stackable?1:count);i++) {
            Item next=i==0?item:make(type);
            if (next==null) throw new IllegalArgumentException("Cannot construct item");
            // Set the native int directly; do not loop billions of upgrade calls.
            if (next.isUpgradable() || next instanceof Trinket || next instanceof com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Artifact) next.level(level);
            next.quantity(next.stackable?count:1);
            next.identify(false);
            if (!next.collect()) Dungeon.level.drop(next,Dungeon.hero.pos);
        }
        GameScene.updateItemDisplays=true;
    }
    public static List<Class<? extends Mob>> mobs() {
        Set<Class<? extends Mob>> result = new LinkedHashSet<>();
        Set<Class<?>> source = new LinkedHashSet<>(ContentGame.registeredMobs());
        for (var category : com.shatteredpixel.shatteredpixeldungeon.journal.Bestiary.values()) source.addAll(category.entities());
        for (Class<?> type : source) {
            if (!Mob.class.isAssignableFrom(type) || Modifier.isAbstract(type.getModifiers()) || !Modifier.isPublic(type.getModifiers())) continue;
            try { type.getConstructor(); result.add(type.asSubclass(Mob.class)); } catch(NoSuchMethodException ignored) {}
        }
        ArrayList<Class<? extends Mob>> sorted = new ArrayList<>(result);
        sorted.sort(Comparator.comparing(Class::getSimpleName));
        return sorted;
    }
    public static boolean spawn(Class<? extends Mob> type) {
        if (!canUse()) return false;
        // Arena-bound entities are unsafe away from their native maps.
        if(com.shatteredpixel.shatteredpixeldungeon.journal.Bestiary.BOSSES.entities().contains(type) || com.shatteredpixel.shatteredpixeldungeon.journal.Bestiary.QUEST.entities().contains(type)) return false;
        Mob mob=Reflection.newInstance(type);
        if (mob==null || mob.spriteClass==null) return false;
        int p=Dungeon.hero.pos;
        for(int off:com.watabou.utils.PathFinder.NEIGHBOURS8) {
            int cell=p+off;
            if (Dungeon.level.insideMap(cell) && Dungeon.level.passable[cell] && !Dungeon.level.solid[cell]
                    && Actor.findChar(cell)==null && Dungeon.level.traps.get(cell)==null && !Dungeon.level.pit[cell]
                    && Dungeon.level.getTransition(cell)==null && (!mob.properties().contains(com.shatteredpixel.shatteredpixeldungeon.actors.Char.Property.LARGE)||Dungeon.level.openSpace[cell])) {
                mob.pos=cell; GameScene.add(mob); Dungeon.observe(); return true;
            }
        }
        return false;
    }
    public static void resetLab(){
        if(!canUse()||!labActive())return;
        InterlevelScene.mode=InterlevelScene.Mode.RESET;
        ShatteredPixelDungeon.switchScene(InterlevelScene.class);
    }
    public static void teleport(int depth) {
        teleport(depth,0);
    }
    public static void teleport(int depth,int branch) { teleport(depth,branch,null); }
    /** Select an alternate variant before generating its first floor, never overwrite saved maps. */
    public static boolean teleport(int depth,int branch,String variant) {
        if (!canUse() || (depth==Dungeon.depth&&branch==Dungeon.branch)
                || com.shatteredpixel.shatteredpixeldungeon.routes.RouteGame.floor(depth,branch)==null) return false;
        if (variant!=null && !ContentGame.debugSelectRegion(depth,branch,variant)) return false;
        InterlevelScene.returnDepth=depth; InterlevelScene.returnBranch=branch; InterlevelScene.returnPos=-1;
        InterlevelScene.mode=InterlevelScene.Mode.RETURN;
        ShatteredPixelDungeon.switchScene(InterlevelScene.class);
        return true;
    }
}
