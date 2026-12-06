// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.content;

import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.FrozenSlime;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.StiffGnoll;
import com.shatteredpixel.shatteredpixeldungeon.levels.*;
import java.util.Map;

/** All frozen-sewer registrations and provisional balance in one place. */
public final class FrozenContent {
    public static final String ID = "region.frozen_sewers";
    public static final int SLIME_HP = 30;
    public static final float GNOLL_SPEED = .5f;
    public static final int EXPLOSION_MIN = 4, EXPLOSION_MAX = 8;
    public static final float ICE_SPEED = 1.5f;
    public static final int REGION_WEIGHT = 100;
    private FrozenContent() {}
    public static void register() {
        ContentGame.registerRegionVariant(ID, "sewers", Map.of(
            "sewers.1", FrozenSewerLevel.First.class, "sewers.2", FrozenSewerLevel.Second.class,
            "sewers.3", FrozenSewerLevel.Third.class, "sewers.4", FrozenSewerLevel.Fourth.class,
            "sewers.5", IceGolemBossLevel.class), null, REGION_WEIGHT);
        ContentGame.registerBossForVariant("ice_golem", "sewers.5", IceGolemBossLevel.class);
        ContentGame.registerCraftedItem("item.forget_me_not",com.shatteredpixel.shatteredpixeldungeon.items.artifacts.ForgetMeNot.class);
        ContentGame.registerCraftedItem("item.forget_me_not_petal",com.shatteredpixel.shatteredpixeldungeon.items.artifacts.ForgetMeNot.Petal.class);
        ContentGame.registerCraftedItem("item.potion_metamorphosis",com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.PotionOfMetamorphosis.class);
        ContentGame.registerMob("mob.frozen_slime", "sewers.4", false, FrozenSlime.class, null, 40,
            ctx -> ContentGame.regionVariantSelected(ID));
        ContentGame.registerMob("mob.stiff_gnoll", "sewers", true, StiffGnoll.class, null, 40,
            ctx -> ContentGame.regionVariantSelected(ID));
    }
}
