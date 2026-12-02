// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.content;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.items.spells.DefiledShard;

/** Rare, non-food consumable. One independent roll per generated regular floor. */
public final class DefiledShardLoot {
    public static final String UNLOCK = "tainted.mage.shard";
    public static final String ITEM_ID = "item.defiled_shard";
    // Provisional floor probabilities; Mirror has twice the base rate.
    public static final double NORMAL_CHANCE = .02, MIRROR_CHANCE = .04;

    private DefiledShardLoot() {}

    public static void register() {
        // Catalog registration only: the typed FOOD pool must never contain a spell.
        ContentGame.registerCraftedItem(ITEM_ID, DefiledShard.class);
    }

    public static DefiledShard draw() {
        double chance = Dungeon.branch == MirrorContent.BRANCH ? MIRROR_CHANCE : NORMAL_CHANCE;
        // Uses the run's unlock snapshot and deterministic special-source random stream.
        return ContentGame.specialRoll(UNLOCK, chance) ? new DefiledShard() : null;
    }
}
