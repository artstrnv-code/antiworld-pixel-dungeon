// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.plants;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.*;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
public class Devilberry extends Rotberry {
 {image=15;seedClass=Seed.class;}
 @Override public void activate(Char ch){GameScene.add(Blob.seed(pos,100,Inferno.class));}
 @Override public void wither(){Dungeon.level.uproot(pos);Dungeon.level.drop(new Seed(),pos).sprite.drop();}
 public static class Seed extends Rotberry.Seed {{image=ItemSpriteSheet.DEVILBERRY_SEED;plantClass=Devilberry.class;}}
}
