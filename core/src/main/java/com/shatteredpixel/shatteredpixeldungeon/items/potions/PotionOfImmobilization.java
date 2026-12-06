// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.items.potions;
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
/** A thrown potion roots hostile creatures without preventing attacks. */
public class PotionOfImmobilization extends Potion {
    @Override public void shatter(int cell) {
        splash(cell);
        if (Dungeon.level.heroFOV[cell]) identify();
        for (Char ch : Actor.chars()) {
            if (ch.alignment == Char.Alignment.ENEMY && Dungeon.level.distance(cell, ch.pos) <= 2)
                Buff.prolong(ch, Roots.class, 12f);
        }
    }
}
