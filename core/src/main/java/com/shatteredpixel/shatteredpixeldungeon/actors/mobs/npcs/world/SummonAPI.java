// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.world;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;
import java.util.ArrayList;
/** Reusable adjacent-cell summon placement. A failed placement does not consume an item. */
public final class SummonAPI {
    private SummonAPI(){}
    public static boolean adjacent(Hero hero,Mob ally){
        Level level=Dungeon.level;ArrayList<Integer> cells=new ArrayList<>();
        for(int offset:PathFinder.NEIGHBOURS8){int p=hero.pos+offset;
            if(p>=0&&p<level.length()&&level.insideMap(p)&&level.adjacent(hero.pos,p)&&level.passable[p]&&!level.solid[p]&&!level.pit[p]&&!level.avoid[p]&&Actor.findChar(p)==null&&level.findMob(p)==null)cells.add(p);
        }
        if(cells.isEmpty())return false;
        ally.pos=Random.element(cells);GameScene.add(ally);com.shatteredpixel.shatteredpixeldungeon.journal.Bestiary.setSeen(ally.getClass());return true;
    }
}
