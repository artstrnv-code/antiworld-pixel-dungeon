// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.levels;

/** Same Goo fight, stairs and completion mark, with frozen regional visuals. */
public class FrozenSewerBossLevel extends SewerBossLevel {
    { color1 = 0x497d9a; color2 = 0x8ec9dd; }
    @Override protected boolean build(){if(!super.build())return false;FrozenEnvironment.generate(this);return true;}
    @Override public void playLevelMusic(){com.shatteredpixel.shatteredpixeldungeon.content.RegionMusic.play("frozen_sewers",locked);}
    @Override public String tilesTex() { return FrozenSewerLevel.TILES; }
    @Override public String waterTex() { return FrozenSewerLevel.WATER; }
}
