/* SPDX-License-Identifier: GPL-3.0-or-later */
package com.shatteredpixel.shatteredpixeldungeon.items;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.futhark.FutharkRune;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.Potion;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.Scroll;
import com.shatteredpixel.shatteredpixeldungeon.items.spells.Spell;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.Runestone;
import com.shatteredpixel.shatteredpixeldungeon.items.tarot.TarotCard;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.CursedWand;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.watabou.utils.Reflection;
import com.watabou.utils.Random;

import java.util.ArrayList;

/**
 * Shared, synchronous replay adapter for magic items.
 *
 * <p>The adapter is intentionally independent from the Archaeologist class:
 * Tarot cards, scripted rewards and future content can replay an effect
 * without pretending that the current hero owns an archaeology well. The
 * Archaeologist keeps its own queue and may call this API later, but the
 * ordinary Tarot effects do not depend on that class.</p>
 */
public final class MagicReplayAPI {

    private MagicReplayAPI() {}

    private enum Kind {
        SCROLL, DRINK, WAND, CURSED_WAND, STONE, RUNE, SPELL, TAROT
    }

    /**
     * Selects a visible target for a replayed effect. Enemies are preferred,
     * while a visible free cell is used when no enemy is available.
     */
    public static int target(Hero hero) {
        if (hero == null || Dungeon.level == null) return -1;

        Level level = Dungeon.level;
        ArrayList<Integer> enemies = new ArrayList<>();
        for (Mob mob : level.mobs) {
            if (mob.isAlive()
                    && mob.alignment == Char.Alignment.ENEMY
                    && level.heroFOV[mob.pos]) {
                enemies.add(mob.pos);
            }
        }
        if (!enemies.isEmpty() && Random.Int(2) == 0) {
            return Random.element(enemies);
        }

        ArrayList<Integer> cells = new ArrayList<>();
        for (int cell = 0; cell < level.length(); cell++) {
            if (cell != hero.pos
                    && level.heroFOV[cell]
                    && !level.solid[cell]
                    && !level.pit[cell]) {
                cells.add(cell);
            }
        }
        return cells.isEmpty() ? hero.pos : Random.element(cells);
    }

    /**
     * Replays one magic item without consuming the source item.
     *
     * @return true when the native effect requests a floor transition
     */
    public static boolean replay(Hero hero, Item source, int cell) {
        if (hero == null || source == null || Dungeon.level == null) return false;

        Kind kind = kindOf(source);
        if (kind == null) return false;

        Item replay = (Item) Reflection.newInstance(source.getClass());
        if (replay == null) return false;
        replay.level(source.trueLevel());

        final boolean[] travelling = {false};
        Item.withEffectContext(hero, replay, () -> {
            switch (kind) {
                case SCROLL:
                    travelling[0] = ((Scroll) replay).archaeologyReplay(hero, cell);
                    break;
                case DRINK:
                    ((Potion) replay).archaeologyReplay(hero, cell);
                    break;
                case WAND:
                    ((Wand) replay).archaeologyReplay(hero, cell);
                    break;
                case CURSED_WAND:
                    travelling[0] = CursedWand.archaeologyReplay(replay, hero, cell, null);
                    break;
                case STONE:
                    ((Runestone) replay).archaeologyReplay(hero, cell);
                    break;
                case RUNE:
                    travelling[0] = ((FutharkRune) replay).archaeologyReplay(hero);
                    break;
                case SPELL:
                    ((Spell) replay).archaeologyReplay(hero, cell);
                    break;
                case TAROT:
                    travelling[0] = ((TarotCard) replay).archaeologyReplay(hero, cell);
                    break;
                default:
                    break;
            }
        });
        return travelling[0];
    }

    private static Kind kindOf(Item item) {
        if (item instanceof Scroll) return Kind.SCROLL;
        if (item instanceof Potion) return Kind.DRINK;
        if (item instanceof Wand) return ((Wand) item).cursed ? Kind.CURSED_WAND : Kind.WAND;
        if (item instanceof Runestone) return Kind.STONE;
        if (item instanceof FutharkRune) return Kind.RUNE;
        if (item instanceof Spell && ((Spell) item).archaeologySupported()) return Kind.SPELL;
        if (item instanceof TarotCard) return Kind.TAROT;
        return null;
    }
}
