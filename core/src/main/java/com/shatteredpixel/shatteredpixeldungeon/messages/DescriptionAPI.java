package com.shatteredpixel.shatteredpixeldungeon.messages;

/** Shared convention for optional verbose descriptions. No game mechanics depend on it. */
public final class DescriptionAPI {
    private DescriptionAPI() {}
    public static boolean isDescription(String key) {
        return key.endsWith(".desc") || key.endsWith("_desc");
    }
    public static String detailedKey(String key) { return key + "_detailed"; }
}
