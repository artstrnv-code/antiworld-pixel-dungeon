// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.content;

import java.util.Locale;

/** Stable leaf name for named reward classes, including nested classes on Android. */
public final class RewardClassId {
    private RewardClassId() {}

    public static String leaf(Class<?> reward) {
        // R8 may strip InnerClasses metadata, causing getSimpleName() to return
        // Outer$Reward. The binary name is retained by the Android keep rules.
        // Keep the original desktop IDs: only the final named component matters.
        String binaryName = reward.getName();
        int separator = Math.max(binaryName.lastIndexOf('.'), binaryName.lastIndexOf('$'));
        return binaryName.substring(separator + 1).toLowerCase(Locale.ROOT);
    }
}
