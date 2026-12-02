// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.content;

import com.shatteredpixel.shatteredpixeldungeon.levels.ShadowZoneLevel;
import java.util.Map;

/** The native Yog floor is deliberately not in this region override. */
public final class ShadowContent {
    public static final String ID = "region.shadow_zone";
    private ShadowContent() {}
    public static void register() {
        ContentGame.registerRegionVariant(ID, "halls", Map.of(
            "halls.21", ShadowZoneLevel.First.class,
            "halls.22", ShadowZoneLevel.Second.class,
            "halls.23", ShadowZoneLevel.Third.class,
            "halls.24", ShadowZoneLevel.Fourth.class), null, 100);
    }
}
