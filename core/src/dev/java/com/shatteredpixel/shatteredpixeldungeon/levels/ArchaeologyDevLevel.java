// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.levels;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.LoreRoom;
import com.watabou.noosa.Group;
import java.util.Arrays;

/** DEV-only fixed map. Native LoreRoom.paint is shared with ordinary generation. */
public class ArchaeologyDevLevel extends ArchaeologyMemoryLevel {
    @Override protected boolean build(){
        setSize(15,13);viewDistance=8;Arrays.fill(map,Terrain.WALL);
        LoreRoom room=new LoreRoom(Dungeon.depth-16);
        room.set(1,1,13,11);room.paint(this);
        int entry=3+5*width();map[entry]=Terrain.EMPTY_SP;
        transitions.add(new LevelTransition(this,entry,LevelTransition.Type.REGULAR_ENTRANCE));
        return true;
    }
    @Override public Group addVisuals(){return new Group();}
}
