// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.content;

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfRainbow;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.PotionOfSideEffects;
import com.shatteredpixel.shatteredpixeldungeon.meta.MetaGame;
import com.shatteredpixel.shatteredpixeldungeon.meta.MetaProgress;
import com.shatteredpixel.shatteredpixeldungeon.routes.RouteRegistry;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

/** Guardian rewards use stable profile IDs and the existing per-run content snapshot. */
public final class GuardianRewards {
    public static final String RAINBOW = "item.guardian_rainbow";
    public static final String SIDE_EFFECTS = "item.guardian_side_effects";
    public static final String THISTLE="item.guardian_thistle", SPORES="item.guardian_spores",
        IMMOBILIZATION="item.guardian_immobilization", SNEEZING="item.guardian_sneezing", INHALATION="item.guardian_inhalation";
    public static final String TWISTING="item.guardian_twisting", MADNESS="item.guardian_madness", DUSTING="item.guardian_dusting",
        SANCTIFICATION="item.guardian_sanctification", CORRUPTION="item.guardian_corruption";
    private GuardianRewards() {}
    public static boolean permitted(Class<?> type) {
        if (type == PotionOfRainbow.class) return opened(RAINBOW);
        if(type==com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTwisting.class)return opened(TWISTING);
        if(type==com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ScrollOfMadness.class)return opened(MADNESS);
        if(type==com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.PotionOfDusting.class)return opened(DUSTING);
        if(type==com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfSanctification.class)return opened(SANCTIFICATION);
        if(type==com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ScrollOfCorruption.class)return opened(CORRUPTION);
        if (type == PotionOfSideEffects.class) return opened(SIDE_EFFECTS);
        if (type == com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfImmobilization.class) return opened(IMMOBILIZATION);
        if (type == com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfSneezing.class) return opened(SNEEZING);
        if (type == com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.PotionOfInhalation.class) return opened(INHALATION);
        return true;
    }
    private static void reward(String id, HeroClass hero, Generator.Category pool, Class<? extends com.shatteredpixel.shatteredpixeldungeon.items.Item> item, int weight, int icon) {
        registerReward(id, hero);
        ContentGame.registerItem(id, pool, item, id, weight, RouteRegistry.always());
        Alpha71.ICONS.put(id, icon);
    }

    public static boolean opened(String id) {
        return ContentGame.enabled() && ContentGame.unlockedForRun(id);
    }
    public static boolean rainbowLabel() {
        return opened(RAINBOW) || opened(SIDE_EFFECTS);
    }
    public static void registerReward(String id, HeroClass hero) {
        MetaGame.registerUnlock(MetaProgress.Unlock.forHeroEvent(id, "boss." + AlienContent.BOSS, hero.name()));
        MetaGame.registerHeroMarkUnlock(id, AlienContent.BOSS, hero);
    }
    public static void register() {
        reward(THISTLE, HeroClass.HUNTRESS, Generator.Category.SEED, com.shatteredpixel.shatteredpixeldungeon.plants.Thistle.Seed.class, 6, ItemSpriteSheet.SEED_BLINDWEED);
        reward(SPORES, HeroClass.TAINTED_HUNTRESS, Generator.Category.SEED, com.shatteredpixel.shatteredpixeldungeon.plants.LargeSpores.Seed.class, 2, ItemSpriteSheet.SAUCER_LIGHT_SEED);
        reward(IMMOBILIZATION, HeroClass.ROGUE, Generator.Category.POTION, com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfImmobilization.class, 8, ItemSpriteSheet.POTION_SERBURMALINE);
        reward(SNEEZING, HeroClass.DUELIST, Generator.Category.POTION, com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfSneezing.class, 8, ItemSpriteSheet.POTION_BLACK);
        reward(INHALATION, HeroClass.TAINTED_DUELIST, Generator.Category.POTION, com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.PotionOfInhalation.class, 5, ItemSpriteSheet.POTION_BLACK+16);
        reward(TWISTING, HeroClass.MAGE, Generator.Category.SCROLL, com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTwisting.class, 8, ItemSpriteSheet.SCROLL_ARDUINO);
        reward(MADNESS, HeroClass.TAINTED_MAGE, Generator.Category.SCROLL, com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ScrollOfMadness.class, 5, ItemSpriteSheet.SCROLL_ARDUINO+16);
        reward(DUSTING, HeroClass.TAINTED_ROGUE, Generator.Category.POTION, com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.PotionOfDusting.class, 5, ItemSpriteSheet.POTION_SERBURMALINE+16);
        reward(SANCTIFICATION, HeroClass.CLERIC, Generator.Category.SCROLL, com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfSanctification.class, 8, ItemSpriteSheet.SCROLL_SLIVSHA);
        reward(CORRUPTION, HeroClass.TAINTED_CLERIC, Generator.Category.SCROLL, com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ScrollOfCorruption.class, 5, ItemSpriteSheet.SCROLL_SLIVSHA+16);
        registerReward(RAINBOW, HeroClass.WARRIOR);
        registerReward(SIDE_EFFECTS, HeroClass.TAINTED_WARRIOR);
        ContentGame.registerItem("item.potion_of_rainbow", Generator.Category.POTION,
                PotionOfRainbow.class, RAINBOW, 8, RouteRegistry.always());
        ContentGame.registerItem("item.potion_of_side_effects", Generator.Category.POTION,
                PotionOfSideEffects.class, SIDE_EFFECTS, 5, RouteRegistry.always());
        Alpha71.ICONS.put(RAINBOW, ItemSpriteSheet.POTION_ACID);
        Alpha71.ICONS.put(SIDE_EFFECTS, ItemSpriteSheet.POTION_ACID + 16);
    }
}
