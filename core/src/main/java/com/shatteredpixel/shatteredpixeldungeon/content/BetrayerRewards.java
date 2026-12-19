// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.content;

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.brews.BetrayerExtracts;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.BetrayerMissiles;
import com.shatteredpixel.shatteredpixeldungeon.meta.MetaGame;
import com.shatteredpixel.shatteredpixeldungeon.meta.MetaProgress;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

/** Permanent rewards, snapshotted at the beginning of the next run. */
public final class BetrayerRewards {
    private BetrayerRewards() {}
    public static final Class<? extends Item>[] MISSILES = new Class[]{
        BetrayerMissiles.Aurelia.class, BetrayerMissiles.SleepyChakram.class,
        BetrayerMissiles.TenguShuriken.class, BetrayerMissiles.CriminalKnives.class,
        BetrayerMissiles.CupidArrow.class, BetrayerMissiles.ThrowingPear.class
    };
    public static final Class<? extends Item>[] EXTRACTS = new Class[]{
        BetrayerExtracts.Darkness.class, BetrayerExtracts.ExtractOfExtract.class,
        BetrayerExtracts.Nightmare.class, BetrayerExtracts.Dreams.class,
        BetrayerExtracts.Jumping.class, BetrayerExtracts.Pain.class
    };
    public static String id(Class<?> type) { return "item.betrayer_" + RewardClassId.leaf(type); }
    public static boolean available(Class<?> type) { return CommanderRewards.opened(id(type)); }
    public static boolean missileAllowed(Class<?> type) {
        for (Class<?> reward : MISSILES) if (type == reward) return available(type);
        return true;
    }
    public static void register() {
        MetaGame.registerMark("betrayer", "boss.betrayer");
        for (int i=0; i<6; i++) {
            register(MISSILES[i], HeroClass.valueOf(VampireGearRules.rewardHero(i,false)), i);
            register(EXTRACTS[i], HeroClass.valueOf(VampireGearRules.rewardHero(i,true)), 6+i);
        }
    }
    private static void register(Class<? extends Item> type, HeroClass hero, int icon) {
        String id = id(type);
        MetaGame.registerUnlock(MetaProgress.Unlock.forHeroEvent(id, "boss.betrayer", hero.name()));
        MetaGame.registerHeroMarkUnlock(id, "betrayer", hero);
        // Missiles already belong to native tier decks, extracts are crafted only.
        ContentGame.registerCraftedItem(id, type);
        Alpha71.ICONS.put(id, ItemSpriteSheet.BETRAYER_REWARD_BASE + icon);
    }
}
