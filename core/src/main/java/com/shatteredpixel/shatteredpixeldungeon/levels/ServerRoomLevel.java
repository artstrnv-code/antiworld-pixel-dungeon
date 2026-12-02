package com.shatteredpixel.shatteredpixeldungeon.levels;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.*;
/** Keep native Metropolis rooms, Imp quest, traps and elemental rotation. */
public class ServerRoomLevel extends CityLevel {
    public static class First extends ServerRoomLevel{}
    public static class Second extends ServerRoomLevel{}
    public static class Third extends ServerRoomLevel{}
    public static class Fourth extends ServerRoomLevel{}
    @Override public void playLevelMusic(){com.shatteredpixel.shatteredpixeldungeon.content.RegionMusic.play("dwarf_server",false);}
 @Override public String tilesTex(){return "environment/tiles_server_room.png";}
    @Override public Mob createMob(){return ServerMobs.variant(super.createMob());}
}
