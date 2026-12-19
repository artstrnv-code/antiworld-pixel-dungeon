package com.shatteredpixel.shatteredpixeldungeon.actors.hero;

import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClassArmor;

/**
 * Chooses the visual strip used by a tainted hero.
 *
 * This is intentionally cosmetic.  It does not change armour statistics,
 * robot modules, or the hero's actual inventory.  The sprite atlas contains
 * several strips so an armourless hero can have a readable costume progression
 * without pretending that the costume is an equipment item.
 */
public final class TaintedHeroSpriteAPI {

    /** Native complete class-armour strip in the 12x15 hero atlas. */
    public static final int CLASS_ARMOUR_ROW = 6;
    /** Highest costume strip currently available to the tainted duelist. */
    public static final int MAX_COSTUME_ROW = 5;

    private TaintedHeroSpriteAPI() {
    }

    /**
     * Returns the atlas row that should be used for a hero's world sprite.
     * Ordinary heroes continue to use their native armour tier unchanged.
     */
    public static int row(Hero hero) {
        if (hero == null) {
            return 0;
        }

        if (hero.heroClass == HeroClass.TAINTED_DUELIST && !hasClassArmour(hero)) {
            return duelistCostumeRow(hero);
        }

        // The tainted mage has no armour slot.  Its crown ability still gets a
        // dedicated visual strip, while the actual mechanic remains armourless.
        if (hasClassArmour(hero)
                || (hero.heroClass == HeroClass.TAINTED_MAGE && hero.armorAbility != null)) {
            return CLASS_ARMOUR_ROW;
        }

        return hero.tier();
    }

    /**
     * The robot starts visibly rusty and cleans one costume strip at every
     * level.  It never changes the robot's modules or defensive ledger.
     */
    public static int duelistCostumeRow(Hero hero) {
        if (hero == null) {
            return 0;
        }
        return Math.min(MAX_COSTUME_ROW, Math.max(0, hero.lvl - 1));
    }

    private static boolean hasClassArmour(Hero hero) {
        return hero.belongings != null && hero.belongings.armor() instanceof ClassArmor;
    }
}
