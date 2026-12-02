// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.sprites;

import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.noosa.Image;
import com.watabou.noosa.tweeners.PosTweener;
import com.watabou.utils.Callback;
import com.watabou.utils.PointF;

/** Native animation layouts, new hand-authored atlases. */
public final class ShadowSprites {
    private ShadowSprites() {}
    public static class Incubus extends SuccubusSprite {
        private final Animation cast;
        public Incubus() {
            super("sprites/incubus.png");
            // Separate from attack: a heal must not invoke a physical attack callback.
            cast = attack.clone();
        }
        public void castAt(int cell) { turnTo(ch.pos, cell); play(cast); }
        @Override public void onComplete(Animation anim) {
            if (anim == cast) idle(); else super.onComplete(anim);
        }
    }
    public static class Scorpio extends ScorpioSprite {
        public Scorpio() { super("sprites/shadow_scorpio.png"); }
        @Override protected void launchShot(int cell, Callback done) {
            if (parent == null) { done.call(); return; }
            Image bolt = new Image("effects/shadow_charge.png");
            PointF from = center(), to = DungeonTilemap.raisedTileCenterToWorld(cell);
            float duration = Math.max(0.04f, PointF.distance(from, to) / 240f);
            bolt.point(new PointF(from.x - bolt.width()/2, from.y - bolt.height()/2));
            parent.add(bolt);
            PosTweener travel = new PosTweener(bolt,
                new PointF(to.x - bolt.width()/2, to.y - bolt.height()/2), duration);
            travel.listener = tweener -> { bolt.killAndErase(); done.call(); };
            parent.add(travel);
        }
    }
    public static class Ripper extends RipperSprite {
        public Ripper() { super("sprites/shadow_ripper.png"); }
    }
    public static class Spawner extends SpawnerSprite {
        public Spawner() { super("sprites/shadow_spawner.png"); }
    }
}
