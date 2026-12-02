// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.actors.mobs;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.sprites.SteelCrabSprite;
import java.util.ArrayList;
import com.watabou.utils.Random;
public class SteelCrab extends FrozenQuestEnemy {
    {spriteClass=SteelCrabSprite.class;HP=HT=32;properties.add(Property.INORGANIC);}
    @Override protected boolean canAttack(Char enemy){return false;}
    @Override public int damageRoll(){return Random.NormalIntRange(14,22);}
    @Override protected boolean act(){
        if(paralysed>0)return super.act();if(warned.length>0){if(sprite instanceof SteelCrabSprite)((SteelCrabSprite)sprite).special("sweep");return resolve(14,22);}
        if(seesHero()&&Dungeon.level.distance(pos,Dungeon.hero.pos)<=2){
            ArrayList<Integer> cells=new ArrayList<>();int w=Dungeon.level.width();int dx=Integer.signum(Dungeon.hero.pos%w-pos%w),dy=Integer.signum(Dungeon.hero.pos/w-pos/w);
            for(int y=-2;y<=2;y++)for(int x=-2;x<=2;x++){int p=pos+x+y*w;if(com.shatteredpixel.shatteredpixeldungeon.levels.FrozenRules.sweepCell(dx,dy,x,y)&&Dungeon.level.insideMap(p)&&!Dungeon.level.solid[p]&&Math.abs(p%w-pos%w)<=2&&new com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica(pos,p,com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica.STOP_TARGET|com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica.STOP_SOLID).collisionPos==p)cells.add(p);}
            if(sprite instanceof SteelCrabSprite)((SteelCrabSprite)sprite).special("windup");return warn(cells.stream().mapToInt(i->i).toArray());
        }return super.act();
    }
}
