package com.shatteredpixel.shatteredpixeldungeon.actors.buffs;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
public class Buff { public static <T> T affect(Hero h,Class<T> type){return type.cast(h.hunger);} }
