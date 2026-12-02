// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.items.food;
import com.shatteredpixel.shatteredpixeldungeon.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.*;
import com.shatteredpixel.shatteredpixeldungeon.difficulty.DifficultyAPI;
import com.shatteredpixel.shatteredpixeldungeon.items.*;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
public class SpoiledAle extends Food {
    {image=ItemSpriteSheet.SPOILED_ALE;energy=0;}
    @Override protected void satisfy(Hero hero){for(int p:com.watabou.utils.PathFinder.NEIGHBOURS8){int cell=hero.pos+p;if(Dungeon.level.insideMap(cell)&&!Dungeon.level.solid[cell])GameScene.add(Blob.seed(cell,12,CorrosiveGas.class).setStrength(1));}}
}
