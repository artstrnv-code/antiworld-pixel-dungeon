package com.shatteredpixel.shatteredpixeldungeon.actors.hero;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.JasgMobs;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.TargetedCell;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.Trap;
import com.shatteredpixel.shatteredpixeldungeon.plants.*;
import com.watabou.utils.PathFinder;

/** Adds known hazards to the native SPD pathfinder. Only Hero.getCloser uses this API. */
public final class SafePathing {
    private SafePathing() {}
    private static Hero owner;
    private static Level floor;
    private static RouteMemory memory = new RouteMemory();
    private static RouteMemory memory(Hero h){
        if(owner!=h||floor!=Dungeon.level){owner=h;floor=Dungeon.level;memory=new RouteMemory();}
        return memory;
    }
    public static void newGoal(Hero h){memory(h).newGoal();}

    public static PathFinder.Path find(Hero hero, int goal) {
        Level level = Dungeon.level;
        if (goal < 0 || goal >= level.length() || goal == hero.pos) return null;
        boolean[] knownPassable = new boolean[level.length()];
        for (int p = 0; p < level.length(); p++) {
            // Revealed traps are AVOID rather than PASSABLE in SPD. They are
            // physically walkable, but the danger mask controls when to use them.
            Trap trap = level.traps.get(p);
            boolean knownTrap = trap != null && trap.visible && trap.active
                    && level.avoid[p] && !level.pit[p] && !level.solid[p];
            knownPassable[p] = (level.passable[p] || knownTrap) && (level.visited[p] || level.mapped[p]);
        }
        // First let SPD apply flight, character occupancy and class-specific passability.
        // Apply safety LAST so those modifiers cannot silently reopen hazardous cells.
        boolean[] normal = Dungeon.findPassable(hero, knownPassable, hero.fieldOfView, true);
        DangerMask mask = new DangerMask(level.width(), level.height(), goal);
        terrain(hero, level, mask);
        HeroAction action = hero.curAction;
        boolean forced = action != null && action.hazardOverride();
        boolean approach = action != null && action.approachOnly() && !level.adjacent(hero.pos, goal);
        RouteMemory route=memory(hero);route.begin(goal,forced);
        enemies(hero, level, mask, route);
        effects(hero, level, mask);
        bombs(hero, level, mask);
        warnings(hero, mask);
        // Keep native flight/occupancy rules; override removes only the risk overlay.
        PathFinder.Path path = HazardEscapePolicy.find(level.width(), level.height(),
                hero.pos, goal, normal, mask.hazards(), forced, approach);
        if(path!=null&&!path.isEmpty()&&!route.accept(hero.pos,path.getFirst()))return null;
        return path;
    }

    /** Publicly observable environmental risks for script navigation, without enemy memory. */
    public static boolean[] environmentalHazards(Hero hero) {
        Level level = Dungeon.level;
        DangerMask mask = new DangerMask(level.width(), level.height(), hero.pos);
        terrain(hero, level, mask);
        effects(hero, level, mask);
        bombs(hero, level, mask);
        warnings(hero, mask);
        return mask.hazards();
    }

    private static boolean sees(Hero hero, int cell) {
        return cell >= 0 && cell < hero.fieldOfView.length && hero.fieldOfView[cell];
    }

    private static void terrain(Hero hero, Level level, DangerMask mask) {
        for (int p = 0; p < level.length(); p++) {
            boolean seen = sees(hero, p);
            boolean known = seen || level.visited[p] || level.mapped[p];
            // MechanicalHunterAPI.wet applies corrosion even during flight.
            if (known && level.water[p] && MechanicalHunterAPI.robot(hero)
                    && !hero.isImmune(Corrosion.class)) mask.mark(p);
            if (hero.flying) continue;
            if (known && level.map[p] == com.shatteredpixel.shatteredpixeldungeon.levels.Terrain.MAGMA
                    && !hero.isImmune(Burning.class)) mask.mark(p);
            Trap trap = level.traps.get(p);
            if (known && trap != null && trap.visible && trap.active) mask.mark(p);
            // Plants may change off-screen. Never reveal an unseen plant by routing around it.
            if (seen && dangerousPlant(hero, level.plants.get(p))) mask.mark(p);
        }
    }

    private static boolean dangerousPlant(Hero hero, Plant plant) {
        if (plant instanceof Devilberry || plant instanceof Firebloom) return !hero.isImmune(Fire.class) && !hero.isImmune(Burning.class);
        if (plant instanceof Sorrowmoss) return !hero.isImmune(Poison.class);
        if (plant instanceof Rotberry) return hero.subClass != HeroSubClass.WARDEN && !hero.isImmune(ToxicGas.class);
        if (plant instanceof Icecap) return hero.subClass != HeroSubClass.WARDEN && coldDanger(hero);
        if (plant instanceof Stormvine) return hero.subClass != HeroSubClass.WARDEN && !hero.isImmune(Vertigo.class);
        if (plant instanceof Blindweed) return hero.subClass != HeroSubClass.WARDEN
                && (!hero.isImmune(Blindness.class) || !hero.isImmune(Cripple.class));
        return false;
    }

    private static void enemies(Hero hero, Level level, DangerMask mask,RouteMemory route) {
        java.util.Set<Integer> observed=new java.util.HashSet<>();
        for (Mob mob : level.mobs) {
            if (!mob.isAlive() || mob.alignment != Char.Alignment.ENEMY || mob.invisible > 0) continue;
            // Stationary non-attacking obstacles do not threaten adjacent tiles.
            if(mob instanceof JasgMobs.Strongman||mob instanceof JasgMobs.Fort||com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.tainted.Crown32.blocked(hero,mob))continue;
            if (mob instanceof JasgMobs.Player) {
                for (int cell : ((JasgMobs.Player)mob).occupied()) if (sees(hero, cell)) {
                    mask.mark(cell);observed.add(cell);
                }
            } else if(mob instanceof com.shatteredpixel.shatteredpixeldungeon.actors.MultiCellBody){
                for(int cell:((com.shatteredpixel.shatteredpixeldungeon.actors.MultiCellBody)mob).occupied(level))if(sees(hero,cell)){mask.mark(cell);observed.add(cell);}
            } else if (sees(hero, mob.pos)) observed.add(mob.pos);
        }
        for(int p:observed)route.observe(p,hero.apdActions);
        for(int p:route.threats(hero.apdActions,hero.fieldOfView,observed))mask.enemy(p);
    }

    private static void effects(Hero hero, Level level, DangerMask mask) {
        for (Blob blob : level.blobs.values()) {
            if (blob.cur == null || blob.volume <= 0 || !dangerousBlob(hero, blob)) continue;
            for (int p = 0; p < blob.cur.length; p++) {
                if (blob.cur[p] > 0 && (p == hero.pos || sees(hero, p))) {
                    mask.mark(p);
                    // Eternal fire also burns the four adjacent cells, unlike ordinary fire.
                    if(blob instanceof com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.MagicalFireRoom.EternalFire){
                        int x=p%level.width(),y=p/level.width();
                        if(x>0)mask.mark(p-1);if(x+1<level.width())mask.mark(p+1);
                        if(y>0)mask.mark(p-level.width());if(y+1<level.height())mask.mark(p+level.width());
                    }
                }
            }
        }
    }

    private static boolean dangerousBlob(Hero hero, Blob blob) {
        if (blob instanceof GooWarn) return true;
        if(blob instanceof HydrogenSulfide)return !hero.isImmune(Poison.class);
        if(blob instanceof CrownGas.ColdGas)return !hero.isImmune(com.shatteredpixel.shatteredpixeldungeon.items.AlchemistEffects.BurningCold.class);
        if (blob instanceof com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.MagicalFireRoom.EternalFire) return !hero.isImmune(blob.getClass());
        if (blob instanceof Fire || blob instanceof Inferno) return !hero.isImmune(Fire.class) && !hero.isImmune(Burning.class);
        if (blob instanceof Freezing || blob instanceof Blizzard) return coldDanger(hero);
        if (blob instanceof Web) return !hero.flying && !hero.isImmune(Roots.class);
        if (blob instanceof GardenSlimes.Poisonous) return !hero.flying && !hero.isImmune(Poison.class);
        if (blob instanceof GardenSlimes.Ordinary) return !hero.flying && !hero.isImmune(Ooze.class);
        if (blob instanceof SnailTrail) return true;
        if (blob instanceof VaultFlameTraps) return !hero.isImmune(Fire.class) && !hero.isImmune(Burning.class);
        return (blob instanceof ToxicGas || blob instanceof CorrosiveGas || blob instanceof ParalyticGas
                || blob instanceof ConfusionGas || blob instanceof Electricity || blob instanceof StenchGas
                || blob instanceof IndorGas || blob instanceof BonusBlobs.WhiteCloud
                || blob instanceof BonusBlobs.Slime)
                && !hero.isImmune(blob.getClass());
    }

    private static boolean coldDanger(Hero hero) {
        return !hero.isImmune(Freezing.class) && (!hero.isImmune(Chill.class) || !hero.isImmune(Frost.class));
    }

    private static void bombs(Hero hero, Level level, DangerMask mask) {
        for (Heap heap : level.heaps.valueList()) {
            if (!sees(hero, heap.pos)) continue;
            for (Item item : heap.items) {
                if (!(item instanceof Bomb)) continue;
                Bomb bomb = (Bomb)item;
                if (bomb.fuse != null && !(bomb instanceof Noisemaker) && !(bomb instanceof SmokeBomb)
                        && !(bomb instanceof RegrowthBomb) && !(bomb instanceof WoollyBomb)) {
                    // Conservative radius: do not depend on a wall surviving the blast.
                    mask.radius(heap.pos, bomb.navigationBlastRange());
                }
            }
        }
    }

    private static void warnings(Hero hero, DangerMask mask) {
        // Shared by vanilla and APD bosses; only active, visible red warning tiles.
        synchronized (TargetedCell.cells) {
            for (TargetedCell cell : TargetedCell.cells.valueList()) {
                if (cell.time >= Actor.now() && sees(hero, cell.pos)) mask.mark(cell.pos);
            }
        }
    }
}
