// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.levels.painters;
import com.shatteredpixel.shatteredpixeldungeon.levels.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.StandardRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.connection.ConnectionRoom;
import com.watabou.utils.Point;
import com.watabou.utils.Random;
import java.util.ArrayList;

/** Preserve puzzle terrain; use original sewer wooden floor for ordinary houses and connections. */
public class RatCityPainter extends RegularPainter {
    @Override protected boolean mergeRooms(Level l,Room r,Room n,Point start,int terrain){return false;}
    @Override public float hiddenDoorChance(Level l){return 0;}
    @Override protected void decorate(Level level,ArrayList<Room> rooms){
        for(Room room:rooms) if(room instanceof StandardRoom || room instanceof ConnectionRoom){
            boolean stone=room instanceof StandardRoom && Random.Int(6)==0;
            if(!stone)for(Point p:room.getPoints()){
                int c=level.pointToCell(p);
                if(level.map[c]==Terrain.EMPTY)level.map[c]=Terrain.EMPTY_SP;
            }
        }
    }
}
