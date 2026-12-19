// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.levels.painters;

import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.RagnarokExtraLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.connection.ConnectionRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.EmptyRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.StandardRoom;
import com.watabou.utils.Reflection;
import com.watabou.utils.Rect;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

/** Expands the usable map without moving quest rooms, stairs, or scripted cells.
 * The new wing attaches only to an ordinary room, never bypassing a puzzle lock. */
public final class RagnarokMapExpansion {
    private RagnarokMapExpansion() {}
    private static int cell(int x,int y,int w){return x+y*w;}
    private static void line(Level l,int x,int y,int xx,int yy){
        while(x!=xx){l.map[cell(x,y,l.width())]=Terrain.EMPTY;x+=Integer.signum(xx-x);}
        while(y!=yy){l.map[cell(x,y,l.width())]=Terrain.EMPTY;y+=Integer.signum(yy-y);}
        l.map[cell(x,y,l.width())]=Terrain.EMPTY;
    }

    /**
     * Makes a translated copy of an ordinary room for one of the three new
     * quadrants.  The old implementation filled these quadrants with a
     * RoomGraphAPI map, which produced large featureless rectangles instead of
     * actual dungeon rooms.
     */
    @SuppressWarnings("unchecked")
    private static Room copyRoom(Room source, int ox, int oy){
        Room copy;
        if (source instanceof StandardRoom){
            StandardRoom standard = Reflection.newInstance((Class<? extends StandardRoom>)source.getClass());
            standard.sizeCat = ((StandardRoom)source).sizeCat;
            copy = standard;
        } else {
            copy = Reflection.newInstance((Class<? extends Room>)source.getClass());
        }
        copy.set(new Rect(source.left + ox, source.top + oy,
                source.right + ox, source.bottom + oy));
        return copy;
    }

    /** Copies the ordinary-room graph and its already chosen door types. */
    private static ArrayList<Room> copyOrdinaryRooms(
            Level level, ArrayList<Room> rooms, int ox, int oy){
        Map<Room, Room> copies = new HashMap<>();
        for (Room room : rooms){
            if (!(room instanceof StandardRoom || room instanceof ConnectionRoom)
                    || room.isEntrance()
                    || room.isExit()) continue;
            Room copy = copyRoom(room, ox, oy);
            copies.put(room, copy);
        }

        // Connection-room painters use the neighbour list as well as the
        // door map (notably bridge and walkway rooms).
        for (Map.Entry<Room, Room> entry : copies.entrySet()){
            Room copy = entry.getValue();
            for (Room neighbour : entry.getKey().neigbours){
                Room other = copies.get(neighbour);
                if (other != null && !copy.neigbours.contains(other)) copy.neigbours.add(other);
            }
        }

        // Recreate only connections between ordinary rooms.  Story rooms and
        // stairs stay in the original quadrant and are never duplicated.
        for (Map.Entry<Room, Room> entry : copies.entrySet()){
            Room source = entry.getKey();
            Room copy = entry.getValue();
            for (Map.Entry<Room, Room.Door> link : source.connected.entrySet()){
                Room other = copies.get(link.getKey());
                if (other == null || copy.connected.containsKey(other) || link.getValue() == null) continue;
                Room.Door originalDoor = link.getValue();
                Room.Door door = new Room.Door(originalDoor.x + ox, originalDoor.y + oy);
                door.type = originalDoor.type;
                copy.connected.put(other, door);
                other.connected.put(copy, door);
            }
        }

        ArrayList<Room> result = new ArrayList<>(copies.values());
        for (Room room : result){
            room.paint(level);
            paintDoors(level, room);
        }
        return result;
    }

    private static void paintDoors(Level level, Room room){
        for (Room.Door door : room.connected.values()){
            int c = cell(door.x, door.y, level.width());
            switch (door.type){
                case EMPTY:     level.map[c] = Terrain.EMPTY; break;
                case TUNNEL:    level.map[c] = level.tunnelTile(); break;
                case WATER:     level.map[c] = Terrain.WATER; break;
                case REGULAR:
                case UNLOCKED:  level.map[c] = Terrain.DOOR; break;
                case HIDDEN:    level.map[c] = Terrain.SECRET_DOOR; break;
                case BARRICADE: level.map[c] = Terrain.BARRICADE; break;
                case LOCKED:    level.map[c] = Terrain.LOCKED_DOOR; break;
                case CRYSTAL:   level.map[c] = Terrain.CRYSTAL_DOOR; break;
                case WALL:      level.map[c] = Terrain.WALL; break;
            }
        }
    }

    private static void paintExtraRooms(Level level, ArrayList<Room> rooms, int oldW, int oldH){
        int rootX = oldW + 1;
        int rootY = oldH + 1;
        // Keep a stable source list.  Copies from one quadrant must not be
        // copied again into the next quadrant.
        ArrayList<Room> sourceRooms = new ArrayList<>(rooms);
        for (int quadrant = 1; quadrant < 4; quadrant++){
            int ox = (quadrant % 2) * oldW;
            int oy = (quadrant / 2) * oldH;
            ArrayList<Room> copies = copyOrdinaryRooms(level, sourceRooms, ox, oy);
            rooms.addAll(copies);
            if (!copies.isEmpty()){
                Room anchor = copies.get(0);
                for (Room candidate : copies){
                    if (candidate instanceof StandardRoom){
                        anchor = candidate;
                        break;
                    }
                }
                // A real corridor links this room group to the shared junction.
                // It intentionally replaces only walls in the new quadrant.
                line(level, rootX, rootY,
                        (anchor.left + anchor.right) / 2,
                        (anchor.top + anchor.bottom) / 2);
            }
        }
    }

    public static boolean append(Level l,ArrayList<Room> rooms,int oldW,int oldH){
        int w=l.width(),h=l.height();
        boolean[] occupied=new boolean[l.length()];
        for(Room r:rooms) for(int y=r.top;y<=r.bottom;y++)for(int x=r.left;x<=r.right;x++)occupied[cell(x,y,w)]=true;
        // Search backwards from the new wing through the unoccupied perimeter.
        int root=cell(oldW+1,oldH+1,w);int[] parent=new int[l.length()];Arrays.fill(parent,-1);
        int[] queue=new int[l.length()];int head=0,tail=0;queue[tail++]=root;parent[root]=root;
        while(head<tail){int at=queue[head++],x=at%w,y=at/w;
            for(int d:new int[]{-1,1,-w,w}){int n=at+d,nx=n%w,ny=n/w;
                if(nx<=0||nx>=w-1||ny<=0||ny>=h-1||Math.abs(nx-x)+Math.abs(ny-y)!=1||occupied[n]||parent[n]!=-1)continue;
                parent[n]=at;queue[tail++]=n;
            }
        }
        int door=-1,approach=-1;
        search: for(Room r:rooms)if(r instanceof StandardRoom&&!((StandardRoom)r).isEntrance()&&!r.isExit()){
            for(int y=r.top;y<=r.bottom;y++)for(int x=r.left;x<=r.right;x++){
                boolean side=x==r.left||x==r.right,top=y==r.top||y==r.bottom;if(side==top)continue;
                int dx=x==r.left?-1:x==r.right?1:0,dy=y==r.top?-1:y==r.bottom?1:0;
                int ax=x+dx,ay=y+dy;if(ax<=0||ay<=0||ax>=w-1||ay>=h-1)continue;
                int a=cell(ax,ay,w),inside=cell(x-dx,y-dy,w),p=cell(x,y,w);
                if(parent[a]==-1||l.map[p]!=Terrain.WALL||(Terrain.flags[l.map[inside]]&Terrain.PASSABLE)==0)continue;
                // Shared walls may belong to a second room even if the outside is blank.
                int owners=0;for(Room q:rooms)if(x>=q.left&&x<=q.right&&y>=q.top&&y<=q.bottom)owners++;
                if(owners!=1)continue;door=p;approach=a;break search;
            }
        }
        if(door<0)return false;
        // Do not leave chasm or random decoration in the new wing.
        for(int y=0;y<h;y++)for(int x=0;x<w;x++)if(x>=oldW||y>=oldH)l.map[cell(x,y,w)]=Terrain.WALL;
        if(l instanceof RagnarokExtraLevel){
            // Build the new quadrants from the same ordinary room classes as
            // the original half.  Never replace them with blank BSP boxes.
            paintExtraRooms(l, rooms, oldW, oldH);
            l.map[door]=Terrain.DOOR;for(int c=approach;;c=parent[c]){l.map[c]=Terrain.EMPTY;if(c==root)break;}
            return true;
        }
        l.map[door]=Terrain.DOOR;for(int c=approach;;c=parent[c]){l.map[c]=Terrain.EMPTY;if(c==root)break;}
        // L-shaped public spine, with a grid of connected rooms on each side.
        line(l,oldW+1,1,oldW+1,h-2);line(l,1,oldH+1,w-2,oldH+1);
        for(int cy=4;cy<h-3;cy+=7)for(int cx=4;cx<w-3;cx+=7){
            if(cx-3<oldW&&cy-3<oldH)continue;
            EmptyRoom room=new EmptyRoom();room.set(cx-3,cy-3,cx+3,cy+3);
            for(int y=cy-2;y<=cy+2;y++)for(int x=cx-2;x<=cx+2;x++)l.map[cell(x,y,w)]=Terrain.EMPTY;
            if(cx-3>=oldW)line(l,cx,cy,oldW+1,cy);else line(l,cx,cy,cx,oldH+1);
            rooms.add(room);
        }
        return true;
    }
}
