// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.items.*;
import com.shatteredpixel.shatteredpixeldungeon.items.keys.IronKey;
import com.shatteredpixel.shatteredpixeldungeon.levels.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.watabou.utils.Bundle;
import com.watabou.utils.Point;

/** A normal SPD door, secret door or locked door, with a region-themed interior. */
public class StructureVaultRoom extends SpecialRoom {
    public enum Kind {LOCKED, SECRET, THEMED}
    private Kind kind=Kind.LOCKED;
    public StructureVaultRoom(){}
    public StructureVaultRoom(Kind kind){this.kind=kind;}
    @Override public boolean canPlaceCharacter(Point p,Level l){return false;}
    @Override public boolean canPlaceItem(Point p,Level l){return false;}
    @Override public void paint(Level l){
        Painter.fill(l,this,Terrain.WALL);Painter.fill(l,this,1,Terrain.EMPTY_SP);
        entrance().set(kind==Kind.LOCKED?Door.Type.LOCKED:kind==Kind.SECRET?Door.Type.HIDDEN:Door.Type.REGULAR);
        if(kind==Kind.LOCKED)l.addItemToSpawn(new IronKey(Dungeon.depth,Dungeon.branch));
        int a=l.pointToCell(new Point(left+1,top+1)),b=l.pointToCell(new Point(right-1,bottom-1));
        if(kind==Kind.THEMED){
            int terrain=l instanceof GardenersTowerLevel?Terrain.HIGH_GRASS:l instanceof CityOfTearsLevel?Terrain.WATER:l instanceof ResinCaveLevel?Terrain.EMPTY_DECO:Terrain.BOOKSHELF;
            l.map[a]=terrain;l.map[b]=terrain;
            if(l instanceof GardenersTowerLevel&&!Dungeon.isChallenged(com.shatteredpixel.shatteredpixeldungeon.Challenges.NO_HERBALISM)){l.map[a]=Terrain.GRASS;l.plants.put(a,GardenersTowerLevel.useful().couch(a,l));}
        }else{l.map[a]=Terrain.STATUE_SP;l.map[b]=Terrain.EMPTY_DECO;}
        int c=l.pointToCell(center());l.map[c]=Terrain.PEDESTAL;
        Item reward=Generator.randomUsingDefaults();
        if(reward!=null)l.drop(reward,c).type=Heap.Type.CHEST;
        l.drop(new Gold(50),c).type=Heap.Type.CHEST;
    }
    @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("structure_kind",kind);}
    @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);if(b.contains("structure_kind"))kind=b.getEnum("structure_kind",Kind.class);}
}
