// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.world.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.watabou.utils.*;
/** A private neutral NPC chamber with no random monsters/traps. */
public class WorldNPCRoom extends SpecialRoom {
    private boolean cactus;
    public WorldNPCRoom(){} public WorldNPCRoom(boolean cactus){this.cactus=cactus;}
    @Override public boolean canPlaceCharacter(Point p,Level l){return false;}
    @Override public boolean canPlaceItem(Point p,Level l){return false;}
    @Override public boolean canPlaceWater(Point p){return false;}
    @Override public boolean canPlaceGrass(Point p){return false;}
    @Override public boolean canPlaceTrap(Point p){return false;}
    @Override public void paint(Level l){Painter.fill(l,this,Terrain.WALL);Painter.fill(l,this,1,Terrain.EMPTY_SP);entrance().set(Door.Type.REGULAR);WorldPopulation.roomSpawn(l,cactus?new CactusNPC():new WoundedWarrior(),l.pointToCell(center()));}
    @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("cactus",cactus);}
    @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);cactus=b.getBoolean("cactus");}
}
