package com.shatteredpixel.shatteredpixeldungeon.content;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.difficulty.DifficultyAPI;
import com.shatteredpixel.shatteredpixeldungeon.items.EnemyExtract;
import com.shatteredpixel.shatteredpixeldungeon.items.EnemyCounterPotion;
import com.shatteredpixel.shatteredpixeldungeon.items.EnemyResource;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.Recipe;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.Potion;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfFrost;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfInvisibility;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfLiquidFlame;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfParalyticGas;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfPurity;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfToxicGas;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.PotionOfCorrosiveGas;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.PotionOfShroudingFog;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.PotionOfSnapFreeze;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.PotionOfStormClouds;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.ArrayList;

/**
 * Run-local enemy resource and alchemy API.
 *
 * The API deliberately keeps family matching in one place. Mob classes only
 * need to call dropFor(), while items and combat code use the same family
 * definitions for recipes and permanent run bonuses.
 */
public final class EnemyAlchemyAPI {

    private EnemyAlchemyAPI() {}

    public enum Family {
        RODENT("rat_pelt", "blood_gland", "Шкура крысы", "Кровяная железа крысы", "Rat pelt", "Rat blood gland", ItemSpriteSheet.ENEMY_RAT_PELT, ItemSpriteSheet.ENEMY_RAT_RARE),
        GNOLL("gnoll_tail_fur", "scent_gland", "Мех из хвоста гнолла", "Пахучая железа гнолла", "Gnoll tail fur", "Gnoll scent gland", ItemSpriteSheet.ENEMY_GNOLL_FUR, ItemSpriteSheet.ENEMY_GNOLL_RARE),
        SKELETON("bone_shard", "bone_core", "Костяной осколок", "Костяное ядро", "Bone shard", "Bone core", ItemSpriteSheet.ENEMY_BONE_SHARD, ItemSpriteSheet.ENEMY_BONE_RARE),
        SPIDER("spider_chelicera", "spider_silk", "Хелицера паука", "Паучий шёлк", "Spider chelicera", "Spider silk", ItemSpriteSheet.ENEMY_SPIDER_CHELICERA, ItemSpriteSheet.ENEMY_SPIDER_RARE),
        DEMON("demon_hide", "infernal_heart", "Демоническая кожа", "Инфернальное сердце", "Demon hide", "Infernal heart", ItemSpriteSheet.ENEMY_DEMON_HIDE, ItemSpriteSheet.ENEMY_DEMON_RARE),
        UNDEAD("necrotic_fragment", "grave_ash", "Некротический фрагмент", "Прах могилы", "Necrotic fragment", "Grave ash", ItemSpriteSheet.ENEMY_NECROTIC_FRAGMENT, ItemSpriteSheet.ENEMY_UNDEAD_RARE),
        CONSTRUCT("metal_scrap", "arc_core", "Металлический лом", "Дуговое ядро", "Metal scrap", "Arc core", ItemSpriteSheet.ENEMY_METAL_SCRAP, ItemSpriteSheet.ENEMY_CONSTRUCT_RARE),
        GENERIC("monster_remnant", null, "Осколок останков", null, "Monster remnant", null, ItemSpriteSheet.ENEMY_GENERIC_REMAINS, -1),
        // Appended after the original families so old mastery arrays keep their ordinals.
        ELEMENTAL("elemental_fragment", "elemental_core", "Осколок элементаля", "Ядро элементаля", "Elemental fragment", "Elemental core", ItemSpriteSheet.ENEMY_ELEMENTAL_FRAGMENT, ItemSpriteSheet.ENEMY_ELEMENTAL_RARE);

        public final String key;
        public final String rareKey;
        public final String russianName;
        public final String rareRussianName;
        public final String englishName;
        public final String rareEnglishName;
        public final int image;
        public final int rareImage;

        Family(String key, String rareKey, String russianName, String rareRussianName,
               String englishName, String rareEnglishName, int image, int rareImage) {
            this.key = key;
            this.rareKey = rareKey;
            this.russianName = russianName;
            this.rareRussianName = rareRussianName;
            this.rareEnglishName = rareEnglishName;
            this.englishName = englishName;
            this.image = image;
            this.rareImage = rareImage;
        }
    }

    private static final String MASTERY = "enemy_alchemy_mastery";
    private static final int[] extracts = new int[Family.values().length];
    private static int quintessences;

    public static void reset() {
        java.util.Arrays.fill(extracts, 0);
        quintessences = 0;
    }

    public static void store(Bundle bundle) {
        bundle.put(MASTERY, extracts.clone());
        bundle.put(MASTERY + "_quint", quintessences);
    }

    public static void restore(Bundle bundle) {
        reset();
        if (bundle.contains(MASTERY)) {
            int[] saved = bundle.getIntArray(MASTERY);
            if (saved != null) {
                System.arraycopy(saved, 0, extracts, 0, Math.min(saved.length, extracts.length));
            }
        }
        quintessences = bundle.contains(MASTERY + "_quint") ? bundle.getInt(MASTERY + "_quint") : 0;
    }

    public static Family familyOf(Mob mob) {
        String name = mob.getClass().getSimpleName().toLowerCase();
        if (name.contains("rat")) return Family.RODENT;
        if (name.contains("gnoll")) return Family.GNOLL;
        if (name.contains("skeleton")) return Family.SKELETON;
        if (name.contains("spider") || name.contains("spinner")) return Family.SPIDER;
        if (name.contains("demon") || name.contains("imp")) return Family.DEMON;
        if (name.contains("elemental") || name.contains("fireelemental")) return Family.ELEMENTAL;
        if (mob.properties().contains(Char.Property.UNDEAD)) return Family.UNDEAD;
        if (mob.properties().contains(Char.Property.INORGANIC)) return Family.CONSTRUCT;
        return Family.GENERIC;
    }

    /** Drops one guaranteed common material and an optional rare material. */
    public static void dropFor(Mob mob) {
        if (!DifficultyAPI.hard() || mob == null || mob.alignment != Char.Alignment.ENEMY || Dungeon.level == null || mob.pos < 0) return;
        Family family = familyOf(mob);
        Dungeon.level.drop(new EnemyResource(family, false), mob.pos).sprite.drop();

        if (family.rareKey != null && Random.Float() < 0.10f) {
            Dungeon.level.drop(new EnemyResource(family, true), mob.pos).sprite.drop();
        }
    }

    public static void addExtract(Family family, int amount) {
        extracts[family.ordinal()] += Math.max(0, amount);
    }

    public static int extractCount(Family family) {
        return extracts[family.ordinal()];
    }

    public static void consume(Hero hero, Family family, boolean quintessence) {
        addExtract(family, quintessence ? 2 : 1);
        if (quintessence) quintessences++;
        if (hero != null && hero.sprite != null) {
            GLog.p("" + (quintessence ? "Квинтэссенция" : "Вытяжка") + " впитана: " + family.russianName);
        }
    }

    public static int outgoingBonus(Char attacker, Char target) {
        if (!(attacker instanceof Hero) || !(target instanceof Mob)) return 0;
        return extractCount(familyOf((Mob) target));
    }

    public static int incomingReduction(Char defender, Char attacker) {
        if (!(defender instanceof Hero) || !(attacker instanceof Mob)) return 0;
        return extractCount(familyOf((Mob) attacker));
    }

    /** Multiplier used by Hero.attackDelay(). */
    public static float attackSpeedFactor(Hero hero) {
        return 1f + Math.min(0.20f, quintessences * 0.02f);
    }

    public static void addRecipes(ArrayList<Recipe> recipes, ArrayList<Item> ingredients) {
        if (!DifficultyAPI.hard()) return;
        Recipe extract = new ExtractRecipe();
        if (extract.testIngredients(ingredients)) recipes.add(extract);
        Recipe quintessence = new QuintessenceRecipe();
        if (quintessence.testIngredients(ingredients)) recipes.add(quintessence);
        Recipe counter = new CounterRecipe(false);
        if (counter.testIngredients(ingredients)) recipes.add(counter);
        Recipe enhancedCounter = new CounterRecipe(true);
        if (enhancedCounter.testIngredients(ingredients)) recipes.add(enhancedCounter);
    }

    private static boolean matchingPotion(Family family, Potion potion) {
        if (potion == null || potion instanceof EnemyExtract || potion instanceof EnemyCounterPotion) return false;
        switch (family) {
            case RODENT: return potion instanceof PotionOfParalyticGas || potion instanceof PotionOfToxicGas;
            case GNOLL: return potion instanceof PotionOfShroudingFog || potion instanceof PotionOfInvisibility;
            case SKELETON: return potion instanceof PotionOfLiquidFlame;
            case SPIDER: return potion instanceof PotionOfFrost;
            case DEMON: return potion instanceof PotionOfPurity;
            case UNDEAD: return potion instanceof PotionOfLiquidFlame || potion instanceof PotionOfFrost;
            case CONSTRUCT: return potion instanceof PotionOfCorrosiveGas || potion instanceof PotionOfStormClouds;
            case ELEMENTAL: return potion instanceof PotionOfFrost || potion instanceof PotionOfSnapFreeze;
            default: return false;
        }
    }

    /** Component + matching potion. The enhanced recipe additionally consumes the rare component. */
    public static class CounterRecipe extends Recipe {
        private final boolean enhanced;

        public CounterRecipe(boolean enhanced) { this.enhanced = enhanced; }

        private EnemyResource common(ArrayList<Item> ingredients) {
            for (Item item : ingredients) if (item instanceof EnemyResource
                    && !((EnemyResource) item).rare()) return (EnemyResource) item;
            return null;
        }

        private EnemyResource rare(ArrayList<Item> ingredients) {
            for (Item item : ingredients) if (item instanceof EnemyResource
                    && ((EnemyResource) item).rare()) return (EnemyResource) item;
            return null;
        }

        private Potion potion(ArrayList<Item> ingredients) {
            for (Item item : ingredients) if (item instanceof Potion
                    && !(item instanceof EnemyExtract) && !(item instanceof EnemyCounterPotion)) return (Potion) item;
            return null;
        }

        @Override public boolean testIngredients(ArrayList<Item> ingredients) {
            if (!DifficultyAPI.hard()) return false;
            EnemyResource common = common(ingredients);
            Potion potion = potion(ingredients);
            EnemyResource rare = rare(ingredients);
            if (common == null || common.quantity() < 1 || potion == null || !potion.isIdentified()) return false;
            if (common.family() == Family.GENERIC || !matchingPotion(common.family(), potion)) return false;
            if (enhanced) return rare != null && rare.quantity() >= 1 && rare.family() == common.family();
            return rare == null;
        }

        @Override public int cost(ArrayList<Item> ingredients) { return 4; }

        @Override public Item brew(ArrayList<Item> ingredients) {
            if (!testIngredients(ingredients)) return null;
            EnemyResource common = common(ingredients);
            Potion potion = potion(ingredients);
            common.quantity(common.quantity() - 1);
            potion.quantity(potion.quantity() - 1);
            if (enhanced) rare(ingredients).quantity(rare(ingredients).quantity() - 1);
            return new EnemyCounterPotion(common.family(), enhanced);
        }

        @Override public Item sampleOutput(ArrayList<Item> ingredients) {
            EnemyResource common = common(ingredients);
            return common == null ? null : new EnemyCounterPotion(common.family(), enhanced);
        }
    }

    private static Family familyFromBase(ArrayList<Item> ingredients, boolean rare) {
        Family family = null;
        int amount = 0;
        for (Item item : ingredients) {
            if (!(item instanceof EnemyResource)) continue;
            EnemyResource resource = (EnemyResource) item;
            if (resource.rare() != rare) continue;
            if (family == null) family = resource.family();
            if (family == resource.family()) amount += resource.quantity();
        }
        return amount > 0 ? family : null;
    }

    public static class ExtractRecipe extends Recipe {
        @Override public boolean testIngredients(ArrayList<Item> ingredients) {
            Family family = familyFromBase(ingredients, false);
            if (family == null) return false;
            int amount = 0;
            for (Item item : ingredients) {
                if (item instanceof EnemyResource && !((EnemyResource) item).rare()
                        && ((EnemyResource) item).family() == family) amount += item.quantity();
            }
            return amount >= 3;
        }

        @Override public int cost(ArrayList<Item> ingredients) { return 4; }

        @Override public Item brew(ArrayList<Item> ingredients) {
            if (!testIngredients(ingredients)) return null;
            Family family = familyFromBase(ingredients, false);
            int needed = 3;
            for (Item item : ingredients) {
                if (needed <= 0) break;
                if (item instanceof EnemyResource && !((EnemyResource) item).rare()
                        && ((EnemyResource) item).family() == family) {
                    int used = Math.min(needed, item.quantity());
                    item.quantity(item.quantity() - used);
                    needed -= used;
                }
            }
            return new EnemyExtract(family, false);
        }

        @Override public Item sampleOutput(ArrayList<Item> ingredients) {
            Family family = familyFromBase(ingredients, false);
            return family == null ? null : new EnemyExtract(family, false);
        }
    }

    public static class QuintessenceRecipe extends Recipe {
        @Override public boolean testIngredients(ArrayList<Item> ingredients) {
            EnemyExtract extract = null;
            EnemyResource rare = null;
            for (Item item : ingredients) {
                if (item instanceof EnemyExtract && !((EnemyExtract) item).quintessence()) extract = (EnemyExtract) item;
                if (item instanceof EnemyResource && ((EnemyResource) item).rare()) rare = (EnemyResource) item;
            }
            return extract != null && rare != null && extract.family() == rare.family();
        }

        @Override public int cost(ArrayList<Item> ingredients) { return 4; }

        @Override public Item brew(ArrayList<Item> ingredients) {
            if (!testIngredients(ingredients)) return null;
            EnemyExtract extract = null;
            EnemyResource rare = null;
            for (Item item : ingredients) {
                if (item instanceof EnemyExtract && !((EnemyExtract) item).quintessence()) extract = (EnemyExtract) item;
                if (item instanceof EnemyResource && ((EnemyResource) item).rare()) rare = (EnemyResource) item;
            }
            if (extract == null || rare == null) return null;
            extract.quantity(extract.quantity() - 1);
            rare.quantity(rare.quantity() - 1);
            return new EnemyExtract(extract.family(), true);
        }

        @Override public Item sampleOutput(ArrayList<Item> ingredients) {
            for (Item item : ingredients) if (item instanceof EnemyExtract) {
                EnemyExtract extract = (EnemyExtract) item;
                return new EnemyExtract(extract.family(), true);
            }
            return null;
        }
    }
}
