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
    private static boolean nextRun, unlockAll, god;
    public static boolean unlockAll(){return unlockAll && !Dungeon.daily && !Dungeon.dailyReplay;}
    public static void toggleUnlockAll(){unlockAll=!unlockAll;if(unlockAll)nextRun=true;}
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
    public static boolean available() { return true; }
    public static boolean pending() { return nextRun; }
    public static void nextRun(boolean debug, String variant) {
        if (!available()) return;
        nextRun=debug;
        ContentGame.forceSewersForNextRun(debug ? variant : null);
    }
    public static boolean consumeNextRun() {
        god=false;
        boolean debug=available() && (nextRun||unlockAll) && !Dungeon.daily && !Dungeon.dailyReplay;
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
        Item item=make(type);
        if (item==null) throw new IllegalArgumentException("Cannot construct item");
        for(int i=0;i<(item.stackable?1:count);i++) {
            Item next=i==0?item:make(type);
            if (next==null) throw new IllegalArgumentException("Cannot construct item");
            int max=next instanceof Trinket?3:10;
            if (next instanceof com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Artifact) {
                var artifact=(com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Artifact)next;
                artifact.transferUpgrade(Math.max(0,level-artifact.visiblyUpgraded()));
            } else if (next.isUpgradable() || next instanceof Trinket) {
                next.upgrade(Math.max(0,Math.min(max,level)-next.level()));
            }
            next.quantity(next.stackable?count:1);
            next.identify(false);
            if (!next.collect()) Dungeon.level.drop(next,Dungeon.hero.pos);
        }
        GameScene.updateItemDisplays=true;
    }
    public static boolean spawn(Class<? extends Mob> type) {
        if (!canUse()) return false;
        Mob mob=Reflection.newInstance(type);
        if (mob==null) return false;
        int p=Dungeon.hero.pos;
        for(int off:com.watabou.utils.PathFinder.NEIGHBOURS8) {
            int cell=p+off;
            if (Dungeon.level.insideMap(cell) && Dungeon.level.passable[cell] && !Dungeon.level.solid[cell]
                    && Actor.findChar(cell)==null && Dungeon.level.traps.get(cell)==null && !Dungeon.level.pit[cell]) {
                mob.pos=cell; GameScene.add(mob); Dungeon.observe(); return true;
            }
        }
        return false;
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
