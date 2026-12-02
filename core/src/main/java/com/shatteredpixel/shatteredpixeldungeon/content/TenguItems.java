// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.content;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.CriminalShadow;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.food.*;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.CriminalShadowTrinket;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.NuclearWand;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.meta.*;
import com.shatteredpixel.shatteredpixeldungeon.routes.RouteRegistry;

/** Class-specific Tengu rewards. Unlocks are global and sampled in subsequent runs. */
public final class TenguItems {
    public static final String ALE="item.sleepy_ale", NUCLEAR="item.nuclear_wand",
        SHADOW="item.criminal_shadow", BERRY="item.blueberry", CHEETOS="item.cheesy_cheetos", MANGO="item.holy_mango";
    public static final int ALE_WEIGHT=8, CHEETOS_WEIGHT=3, MANGO_WEIGHT=3;
    public static final double QUEST_CHANCE=.15, BERRY_CHANCE=.20;
    public static final int BERRY_HEAL=10, BERRY_BLESS=10;
    private TenguItems() {}
    private static void unlock(String id, HeroClass hero) {
        MetaGame.registerUnlock(MetaProgress.Unlock.forHeroEvent(id, "boss.tengu", hero.name()));
        MetaGame.registerHeroMarkUnlock(id, "tengu", hero);
    }
    public static void register() {
        unlock(ALE, HeroClass.WARRIOR); unlock(NUCLEAR, HeroClass.MAGE);
        unlock(SHADOW, HeroClass.ROGUE); unlock(BERRY, HeroClass.HUNTRESS);
        unlock(CHEETOS, HeroClass.DUELIST); unlock(MANGO, HeroClass.CLERIC);
        ContentGame.registerItem(ALE, Generator.Category.FOOD, SleepyAle.class, ALE, ALE_WEIGHT, RouteRegistry.always());
        ContentGame.registerItem(CHEETOS, Generator.Category.FOOD, CheesyCheetos.class, CHEETOS, CHEETOS_WEIGHT, RouteRegistry.always());
        ContentGame.registerItem(MANGO, Generator.Category.FOOD, HolyMango.class, MANGO, MANGO_WEIGHT, RouteRegistry.always());
        ContentGame.registerItem(SHADOW, Generator.Category.TRINKET, CriminalShadowTrinket.class, SHADOW, 6, RouteRegistry.always());
        // Special-source items are visible to the debug catalog but never added to random pools.
        ContentGame.registerCraftedItem(NUCLEAR, NuclearWand.class);
        ContentGame.registerCraftedItem(BERRY, Blueberry.class);
    }
    public static Berry berry() {
        if (ContentGame.specialRoll("harikoto.huntress", .10)) return new Chili();
        return ContentGame.specialRoll(BERRY, BERRY_CHANCE) ? new Blueberry() : new Berry();
    }
    public static Wand questReward() {
        return ContentGame.specialRoll(NUCLEAR, QUEST_CHANCE) ? new NuclearWand() : null;
    }
    /** Before Actor.init(): saved mobs remain on their own floor; never create a duplicate. */
    public static void onArrival(Level level, int heroCell) {
        CriminalShadow shadow = createShadow(level, heroCell);
        if (shadow != null) level.mobs.add(shadow);
    }
    /** Covers mid-floor acquisition, including crafting or debug item grants. */
    public static void onHeroTurn() {
        CriminalShadow shadow = createShadow(Dungeon.level, Dungeon.hero.pos);
        if (shadow != null) com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene.add(shadow);
    }
    private static CriminalShadow createShadow(Level level, int heroCell) {
        if (level instanceof com.shatteredpixel.shatteredpixeldungeon.levels.CatacombLevel || !ContentGame.enabled() || CriminalShadowTrinket.carriedLevel() < 0 || Dungeon.depth > 25) return null;
        for (var mob : level.mobs) if (mob instanceof CriminalShadow) return null;
        int best=-1, distance=-1;
        for (int cell=0; cell<level.length(); cell++) {
            if (cell==heroCell || !level.insideMap(cell) || !level.passable[cell] || level.solid[cell]
                    || level.pit[cell] || level.traps.get(cell)!=null || level.heaps.get(cell)!=null
                    || level.map[cell]==com.shatteredpixel.shatteredpixeldungeon.levels.Terrain.DOOR || level.map[cell]==com.shatteredpixel.shatteredpixeldungeon.levels.Terrain.OPEN_DOOR) continue;
            boolean occupied=false;
            for (var mob : level.mobs) if (mob.pos==cell) { occupied=true; break; }
            if (occupied) continue;
            int d=level.distance(heroCell,cell);
            if (d>distance) { best=cell; distance=d; }
        }
        if (best>=0) {
            CriminalShadow shadow=new CriminalShadow(); shadow.pos=best;
            return shadow;
        }
        return null;
    }
}
