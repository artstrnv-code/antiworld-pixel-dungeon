// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.plants;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.*;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
/** Gas-producing mushroom. Its lifetime lives in a level-owned Blob, not the hero. */
public class LargeSpores extends Plant {
    { image = 177; seedClass = Seed.class; }
    @Override public void trigger() { /* Stepping on the mushroom does not activate or consume it. */ }
    @Override public void activate(Char ch) { }
    public static class Seed extends Plant.Seed {
        { image = ItemSpriteSheet.SAUCER_LIGHT_SEED; plantClass = LargeSpores.class; }
    }
    public static class MushroomEmitter extends Blob {
        @Override protected void evolve() {
            for (int cell = 0; cell < cur.length; cell++) {
                int left = cur[cell];
                if (left > 0 && Dungeon.level.plants.get(cell) instanceof LargeSpores) {
                    GameScene.add(Blob.seed(cell, 12, ToxicGas.class));
                    if (--left == 0) Dungeon.level.plants.get(cell).wither();
                } else left = 0;
                off[cell] = left;
                volume += left;
            }
        }
    }
}
