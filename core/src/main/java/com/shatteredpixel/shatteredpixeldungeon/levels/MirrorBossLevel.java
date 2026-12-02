// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.levels;
import com.shatteredpixel.shatteredpixeldungeon.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.*;
import com.shatteredpixel.shatteredpixeldungeon.content.MirrorContent;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.entrance.EntranceRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.exit.ExitRoom;
import com.shatteredpixel.shatteredpixeldungeon.routes.RouteGame;
import com.watabou.noosa.audio.Music;
import java.util.ArrayList;
/** An empty labyrinth; boss waits in the former exit room. */
public class MirrorBossLevel extends MirrorLevel {
    private int bossCell;
    @Override protected ArrayList<Room> initRooms(){ArrayList<Room> r=new ArrayList<>();r.add(roomEntrance=new EntranceRoom());r.add(roomExit=new ArenaRoom());for(int i=0;i<24;i++)r.add(new EmptyRoom());return r;}
    @Override protected boolean build(){
        feeling=Feeling.CHASM;
        // use parent builder but skip binding the nonexistent downward route via an explicit hook
        if(!super.build())return false;
        LevelTransition b=getTransition(LevelTransition.Type.REGULAR_EXIT);bossCell=pointToCell(roomExit.center());map[b.cell()]=Terrain.EMPTY;transitions.remove(b);return true;
    }
    public static class ArenaRoom extends ExitRoom {
        @Override public int minWidth(){return 13;} @Override public int minHeight(){return 13;}
        @Override public int maxWidth(){return 15;} @Override public int maxHeight(){return 15;}
    }
    @Override public boolean spawnMob(int limit){return false;}
    @Override protected void createMobs(){YouBoss b=new YouBoss();b.pos=bossCell;mobs.add(b);}
    @Override protected void createItems(){}
    @Override public Mob createMob(){return null;}
    @Override public int mobLimit(){return 0;}
    @Override public Actor addRespawner(){return null;}
    @Override public int fallCell(boolean pitRoom){return entrance();}
    @Override public void playLevelMusic(){int phase=0;for(Mob m:mobs)if(m instanceof YouBoss){if(((YouBoss)m).intermission()){Music.INSTANCE.stop();return;}phase=((YouBoss)m).musicPhase();break;}Music.INSTANCE.play(phase==2?"music/apd_you_phase2.ogg":phase==1?"music/apd_you_phase1.ogg":"music/apd_mirror_room.ogg",true);}
}
