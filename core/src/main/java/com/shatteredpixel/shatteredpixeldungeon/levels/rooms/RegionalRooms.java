// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.levels.rooms;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.levels.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.builders.RegionalBuilder;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.*;
import com.watabou.utils.Random;
import java.util.ArrayList;

/** One registry for native builder rooms and optional annexes on non-RegularLevel maps. */
public final class RegionalRooms {
    private RegionalRooms(){}
    public static Room at(Level l,int c){
        if(c<0||c>=l.length())return null;
        if(l instanceof RegularLevel)return ((RegularLevel)l).room(c);
        for(SpecialRoom r:l.regionalSpecials)if(r.inside(l.cellToPoint(c)))return r;return null;
    }
    public static boolean puzzle(Level l,int c){Room r=at(l,c);return r instanceof PuzzleRoom||r instanceof PoolRoom||r instanceof SentryRoom||r instanceof TrapsRoom||r instanceof ToxicGasRoom||r instanceof MagicalFireRoom||r instanceof CrystalChoiceRoom||r instanceof CrystalPathRoom||r instanceof CrystalVaultRoom||r instanceof WeakFloorRoom||r instanceof PitRoom;}
    public static boolean crystal(Level l,int c){Room r=at(l,c);if(!(r instanceof RegionalRoom))return false;RegionalRoom.Kind k=((RegionalRoom)r).kind();return k==RegionalRoom.Kind.CRYSTAL_DEPOSIT||k==RegionalRoom.Kind.GOLD_VEIN;}
    /** Only new puzzle masonry and mining-room obstacles are eligible outside MiningLevel. */
    public static boolean mineable(Level l,int c){Room r=at(l,c);if(r instanceof StoneBarrierRoom)return l.map[c]==Terrain.CATACOMB_CRACKED;return r instanceof RegionalRoom&&(crystal(l,c)&&l.map[c]==Terrain.MINE_CRYSTAL||((RegionalRoom)r).kind()==RegionalRoom.Kind.COLLAPSE&&l.map[c]==Terrain.MINE_BOULDER);}
    public static RegionalRoom pick(int first,int last){
        ArrayList<RegionalRoom.Kind> pool=new ArrayList<>();RegionalRoom.Kind[] kinds=RegionalRoom.Kind.values();
        for(int i=first;i<=last;i++)for(int j=0;j<(kinds[i].rare()?1:4);j++)pool.add(kinds[i]);
        return new RegionalRoom(Random.element(pool));
    }
    public static void addNative(RegularLevel l,ArrayList<Room> rooms){
        if(!(l instanceof GnomeRegularLevel||l instanceof GehennaLevel||l instanceof DinosaurCavesLevel)||Dungeon.bossLevel()||Random.Int(5)>=3)return;
        if(l instanceof GnomeRegularLevel)rooms.add(pick(0,4));
        else if(l instanceof GehennaLevel)rooms.add(pick(5,9));
        else if(l instanceof DinosaurCavesLevel)rooms.add(pick(10,15));
    }
    public static void bounds(Level l,SpecialRoom room,RegionalBuilder.Annex a){
        RegionalBuilder.Chamber b=a.bounds;room.left=b.x;room.top=b.y;room.right=b.x+b.w-1;room.bottom=b.y+b.h-1;
        room.connected.put(null,new Room.Door(a.door%l.width(),a.door/l.width()));l.regionalSpecials.add(room);
    }
    public static void paint(Level l,SpecialRoom room){
        room.paint(l);Room.Door door=room.entrance();int c=l.pointToCell(door);
        switch(door.type){case LOCKED:l.map[c]=Terrain.LOCKED_DOOR;break;case BARRICADE:l.map[c]=Terrain.BARRICADE;break;case EMPTY:case TUNNEL:l.map[c]=Terrain.EMPTY;break;case HIDDEN:l.map[c]=Terrain.SECRET_DOOR;break;case CRYSTAL:l.map[c]=Terrain.CRYSTAL_DOOR;break;default:l.map[c]=Terrain.DOOR;}
    }
    public static void reserve(Level l,RegionalBuilder.Annex a){bounds(l,new RegionalRoom(RegionalRoom.Kind.RESERVED_VAULT),a);}
    public static void addAlien(Level l,RegionalBuilder.Layout layout){
        if(Random.Int(5)>=3)return;RegionalBuilder.Annex a=layout.annex(9,Random::Int);if(a==null)return;
        RegionalRoom room=pick(22,28);bounds(l,room,a);paint(l,room);
    }
    public static void addPuzzle(Level l,RegionalBuilder.Layout layout){
        if(Random.Int(5)!=0)return;RegionalBuilder.Annex a=layout.annex(9,Random::Int);if(a==null)return;
        SpecialRoom room;switch(Random.Int(6)){case 0:room=new MinedPassageRoom();break;case 1:room=new StoneBarrierRoom();break;case 2:room=new AttractionPortalRoom();break;case 3:room=new TrapsRoom();break;case 4:room=new ToxicGasRoom();break;default:room=new MagicalFireRoom();}
        bounds(l,room,a);paint(l,room);
    }
    public static void addForge(ForgeLevel l){
        if(Random.Int(5)>=3)return;int x=Random.element(new Integer[]{9,15,27,33});
        RegionalRoom room=pick(16,21);room.left=x-1;room.right=x+5;room.top=1;room.bottom=7;
        room.connected.put(null,new Room.Door(x+2,7));l.regionalSpecials.add(room);paint(l,room);
    }
}
