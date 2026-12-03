// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.jpm;

import java.util.List;

/** Strict validation shared by native libraries. No coercion to executable Java objects. */
public final class JpmArguments {
    private JpmArguments() {}
    public static void arity(List<?> a,int min,int max){if(a.size()<min||a.size()>max)throw new IllegalArgumentException("Expected "+min+(min==max?"":".."+max)+" arguments");}
    public static int integer(Object v,int min,int max){if(!(v instanceof Long)||(Long)v<min||(Long)v>max)throw new IllegalArgumentException("Integer outside "+min+".."+max);return ((Long)v).intValue();}
    public static String text(Object v,int max){if(!(v instanceof String)||((String)v).length()>max)throw new IllegalArgumentException("Invalid text or length");return (String)v;}
    public static boolean bool(Object v){if(!(v instanceof Boolean))throw new IllegalArgumentException("Expected bool");return (Boolean)v;}
    public static String address(Object v){return JpmHash.address(text(v,128));}
}
