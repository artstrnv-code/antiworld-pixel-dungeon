package com.shatteredpixel.shatteredpixeldungeon.levels;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.*;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.tiles.CustomTilemap;
import com.watabou.utils.Bundle;
/** Original arena and pedestals, with a separate locked Team Lead room. */
public class ServerBossLevel extends CityBossLevel {
    private boolean serverDead,teamLeadDead;
    private int finalGate(){return ServerRules.gateCell(width());}
    private int teamLeadCell(){return ServerRules.leadCell(width());}
    @Override public void playLevelMusic(){
        // Server death, including save/reload before Team Lead, always means silence.
        if(serverDead || !locked) com.watabou.noosa.audio.Music.INSTANCE.end();
        else playArenaMusic();
    }
    @Override protected void playArenaMusic(){
        if(!serverDead) com.shatteredpixel.shatteredpixeldungeon.content.RegionMusic.play("dwarf_server",true);
    }
    @Override public String tilesTex(){return "environment/tiles_server_room.png";}
    @Override protected DwarfKing createBoss(){return new ServerMobs.Server();}
    @Override protected CustomTilemap groundVisuals(){return new ServerGround();}
    @Override protected CustomTilemap terrainVisuals(){return new ServerTerrain();}
    @Override protected CustomTilemap wallVisuals(){return new ServerWall();}
    @Override protected boolean build(){
        if(!super.build())return false;
        // A small chamber replaces the short corridor immediately north of the arena.
        for(int y=21;y<=24;y++)for(int x=4;x<=10;x++)map[y*width()+x]=(y==21||x==4||x==10)?Terrain.WALL:Terrain.EMPTY;
        map[finalGate()]=Terrain.LOCKED_DOOR;
        return true;
    }
    @Override public boolean activateTransition(com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero hero,com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition t){
        if(!ServerRules.canExit(teamLeadDead) && t.type==com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition.Type.REGULAR_EXIT)return false;
        return super.activateTransition(hero,t);
    }
    @Override public boolean invalidHeroPos(int tile){
        if(!teamLeadDead && tile<=finalGate())return true;
        return super.invalidHeroPos(tile);
    }
    public void serverDestroyed(){
        if(!ServerRules.canRevealLead(serverDead))return;serverDead=true;
        com.watabou.noosa.Game.runOnRenderThread(() -> {
            if(Dungeon.level == this) com.watabou.noosa.audio.Music.INSTANCE.end();
        });
        set(topDoor,Terrain.DOOR);GameScene.updateMap(topDoor);
        ServerMobs.TeamLead lead=new ServerMobs.TeamLead();lead.pos=teamLeadCell();GameScene.add(lead);occupyCell(lead);
        Dungeon.observe();
    }
    public boolean finishTeamLead(){
        if(!ServerRules.canComplete(serverDead,teamLeadDead))return false;
        teamLeadDead=true;set(finalGate(),Terrain.DOOR);GameScene.updateMap(finalGate());return true;
    }
    @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("server_dead",serverDead);b.put("team_lead_dead",teamLeadDead);}
    @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);serverDead=b.getBoolean("server_dead");teamLeadDead=b.getBoolean("team_lead_dead");}
    public static class ServerGround extends CustomGroundVisuals {{texture="environment/server_boss.png";}}
    public static class ServerTerrain extends CustomTerrainVisuals {{texture="environment/server_boss.png";}}
    public static class ServerWall extends CustomWallVisuals {{texture="environment/server_boss.png";}}
}
