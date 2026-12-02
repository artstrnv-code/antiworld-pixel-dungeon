// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.actors.mobs;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.sprites.FrozenRatSprite;
import com.watabou.utils.Random;
public class FrozenRat extends FrozenQuestEnemy {
    {spriteClass=FrozenRatSprite.class;HP=HT=38;baseSpeed=.5f;properties.add(Property.ICY);}
    @Override public int damageRoll(){return Random.NormalIntRange(3,7);}
    @Override protected boolean act(){if(paralysed>0)return super.act();if(resolve(5,9))return true;if(cooldown>0)cooldown--;else if(seesHero()){
        if(sprite instanceof FrozenRatSprite)((FrozenRatSprite)sprite).special("cast");return warn(new int[]{Dungeon.hero.pos});}return super.act();}
}
