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
public class GhostKettlebell extends Food {
    {image=ItemSpriteSheet.GHOST_KETTLEBELL;energy=0;}
    @Override protected void satisfy(Hero hero){int n=hero.pointsInTalent(Talent.COOL_WEIGHTS);TaintedHeroAPI.GhostStrength b=Buff.append(hero,TaintedHeroAPI.GhostStrength.class,TaintedRules.weightDuration(n));b.amount=TaintedRules.weightStrength(n);}
}
