// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.actors.blobs;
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
import com.watabou.utils.Bundle;
import com.shatteredpixel.shatteredpixeldungeon.effects.BlobEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
/** Smog exposure is tracked on each actor and survives save/restore. */
public class GuardianSmog extends Blob {
    @Override public void use(BlobEmitter emitter) {
        super.use(emitter); emitter.pour(Speck.factory(Speck.TOXIC), .4f);
    }
    public static class Dose extends Buff {
        private int dose, remaining;
        @Override public boolean act() {
            if (Blob.volumeAt(target.pos, GuardianSmog.class) > 0) {
                dose = Math.min(60, dose + 2);
            } else {
                remaining += dose; dose = 0;
                if (remaining == 0) { detach(); return true; }
                int damage = Math.min(3, remaining); remaining -= damage;
                target.damage(damage, this);
            }
            spend(TICK); return true;
        }
        @Override public void storeInBundle(Bundle b) { super.storeInBundle(b); b.put("dose", dose); b.put("remaining", remaining); }
        @Override public void restoreFromBundle(Bundle b) { super.restoreFromBundle(b); dose=b.getInt("dose"); remaining=b.getInt("remaining"); }
    }
    @Override protected void evolve() {
        super.evolve();
        for (Char ch : Actor.chars()) if (off[ch.pos] > 0) Buff.affect(ch, Dose.class);
    }
    public static class Inhalation extends Buff {
        private int remaining = 200;
        @Override public boolean act() {
            GameScene.add(Blob.seed(target.pos, 36, GuardianSmog.class));
            if (--remaining <= 0) detach(); else spend(TICK);
            return true;
        }
        public void refresh() { remaining = 200; }
        @Override public void storeInBundle(Bundle b) { super.storeInBundle(b); b.put("remaining", remaining); }
        @Override public void restoreFromBundle(Bundle b) { super.restoreFromBundle(b); remaining=b.getInt("remaining"); }
    }
}
