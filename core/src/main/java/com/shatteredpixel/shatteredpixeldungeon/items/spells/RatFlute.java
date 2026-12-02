// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.items.spells;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Rat;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.*;
import java.util.ArrayList;
public class RatFlute extends Spell {
    {image=ItemSpriteSheet.RAT_FLUTE;}
    @Override protected void onCast(Hero hero){
        ArrayList<Integer> cells=new ArrayList<>();
        for(int d:PathFinder.NEIGHBOURS8){int p=hero.pos+d;if(Dungeon.level.insideMap(p)&&Dungeon.level.passable[p]&&!Dungeon.level.pit[p]&&Actor.findChar(p)==null)cells.add(p);}
        if(cells.isEmpty()){GLog.w(Messages.get(this,"no_space"));return;}
        Random.shuffle(cells);
        for(int i=0;i<Math.min(3,cells.size());i++){
            Rat r=new Rat();r.pos=cells.get(i);r.alignment=Char.Alignment.ALLY;r.state=r.HUNTING;r.EXP=0;
            Buff.affect(r,AscensionChallenge.AscensionBuffBlocker.class);GameScene.add(r);ScrollOfTeleportation.appearVFX(r);
        }
        consumeCast(hero);Invisibility.dispel(hero);hero.sprite.operate(hero.pos);hero.spendAndNext(Actor.TICK);
    }
    @Override public int value(){return 15*quantity;}
}
