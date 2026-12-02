// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.content;

import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.StoneSkull;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.FusedVessel;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.SvyatozarGlory;
import com.shatteredpixel.shatteredpixeldungeon.meta.MetaGame;
import com.shatteredpixel.shatteredpixeldungeon.meta.MetaProgress;
import com.shatteredpixel.shatteredpixeldungeon.routes.RouteGame;
import com.shatteredpixel.shatteredpixeldungeon.routes.RouteRegistry;

/** ALPHA 1 registrations and shop event adapter. Stable IDs are part of save compatibility. */
public final class AlphaItems {
    public static final String VESSEL = "item.fused_vessel";
    public static final String GLORY = "item.svyatozar_glory";
    private static final String ANKH_FIRST = "purchase.ankh.first";
    private static final String ANKH_SECOND = "purchase.ankh.second";
    private AlphaItems() {}
    public static void register() {
        MetaGame.registerUnlock(new MetaProgress.Unlock(VESSEL, e -> e.id.equals("boss.goo")));
        MetaGame.registerUnlock(new MetaProgress.Unlock(GLORY, e -> e.id.equals(ANKH_SECOND)));
        MetaGame.registerMarkUnlock(VESSEL, "goo");
        ContentGame.registerItem(VESSEL, Generator.Category.TRINKET, FusedVessel.class, VESSEL, 6, RouteRegistry.always());
        ContentGame.registerItem(GLORY, Generator.Category.WEP_T3, SvyatozarGlory.class, GLORY, 12, RouteRegistry.always());
        ContentGame.registerItem("item.stone_skull", Generator.Category.ARTIFACT, StoneSkull.class, null, 3, RouteRegistry.always());
        ContentGame.registerCraftedItem("item.astronomers_snack", com.shatteredpixel.shatteredpixeldungeon.items.food.AstronomersSnack.class);
        ContentGame.setItemChanceBonus(FusedVessel::bonusPercent);
        ContentGame.setMissingItemSprite(com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet.MISSING_ITEM);
    }
    public static void ankhPurchased() {
        if (!RouteGame.context().event(ANKH_FIRST)) MetaGame.event(ANKH_FIRST);
        else if (!RouteGame.context().event(ANKH_SECOND)) MetaGame.event(ANKH_SECOND);
    }
}
