// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.levels;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Multirat;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.routes.RouteGame;

/** Two genuine routes lead out after Multirat: native Caves and Gnome Mines. */
public class RatCityBossLevel extends RatCityLevel {
    @Override protected boolean build(){
        RatCityLayout layout=RatCityLayout.arena();applyLayout(layout);stairs(layout.entry,layout.exit);
        map[layout.future]=Terrain.EXIT;
        RouteGame.anchor(RouteGame.place(this,layout.future,com.shatteredpixel.shatteredpixeldungeon.content.GnomeContent.ENTER),"gnome_mines.door");
        return true;
    }
    @Override public boolean activateTransition(Hero hero,LevelTransition t){
        if("rat_city.future".equals(t.forkReserved)){
            if(RouteGame.context().event("boss.multirat"))GLog.i(Messages.get(this,"future"));
            return false;
        }
        return super.activateTransition(hero,t);
    }
    @Override public void playLevelMusic(){
        com.shatteredpixel.shatteredpixeldungeon.content.RegionMusic.play("rat_city",locked);
    }
    @Override public void seal(){super.seal();playLevelMusic();}
    @Override public void unseal(){super.unseal();playLevelMusic();}
    @Override protected void createMobs(){
        // A resurrection/reset must not award a second Rat Dream after victory.
        if(RouteGame.context().event("boss.multirat"))return;
        Multirat m=new Multirat();m.pos=RatCityLayout.arena().boss;mobs.add(m);
    }
    @Override protected void createItems(){}
    @Override public Mob createMob(){return null;}
    @Override public int mobLimit(){return 0;}
    @Override public Actor addRespawner(){return null;}
    @Override public int fallCell(boolean pitRoom){return entrance();}
}
