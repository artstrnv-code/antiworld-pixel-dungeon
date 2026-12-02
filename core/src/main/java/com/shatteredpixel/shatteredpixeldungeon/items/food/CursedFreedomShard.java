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
public class CursedFreedomShard extends Food {
    {image=ItemSpriteSheet.CURSED_FREEDOM_SHARD;energy=0;}
    @Override protected void satisfy(Hero hero){Item i=Generator.random(Generator.Category.RING);if(!i.collect())Dungeon.level.drop(i,hero.pos);java.util.ArrayList<Integer> cells=DifficultyAPI.freeCells(hero.pos,5);for(int j=0;j<Math.min(4,cells.size());j++){Mob m=Dungeon.level.createMob();if(m!=null)DifficultyAPI.spawn(m,cells.get(j));}}
}
