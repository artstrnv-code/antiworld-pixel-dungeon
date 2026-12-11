package com.shatteredpixel.shatteredpixeldungeon.levels;
import com.shatteredpixel.shatteredpixeldungeon.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.content.AncientContent;
import com.shatteredpixel.shatteredpixeldungeon.items.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.routes.RouteGame;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Random;
import java.util.ArrayList;

/** Playable walking city floors 26–29. Floor 30 remains reserved for the castle. */
public class WalkingCityLevel extends AncientExpansionLevel {
    @Override protected int kind(){return 3;}
    @Override protected String bossId(){return "walking_castle";}
    @Override protected Mob boss(){throw new IllegalStateException("Castle not implemented");}
    @Override public String tilesTex(){return "environment/tiles_walking_city.png";}
    @Override public String waterTex(){return Assets.Environment.WATER_SEWERS;}
    @Override public void playLevelMusic(){com.watabou.noosa.audio.Music.INSTANCE.play(Assets.Music.WALKING_CITY,true);}
    @Override protected boolean build(){
        WalkingCityLayout g=WalkingCityLayout.make(Random.Long());setSize(g.w,g.h);
        int[] types={Terrain.WALL,Terrain.CITY_STREET,Terrain.CITY_PLAZA,Terrain.CITY_COURT,Terrain.EMPTY,Terrain.DOOR,Terrain.STASIS_DOOR,Terrain.STASIS_WATER,Terrain.STASIS_GRASS,Terrain.WALL_DECO};
        for(int c=0;c<map.length;c++)map[c]=types[g.cells[c]];
        map[g.entry]=Terrain.ENTRANCE;map[g.exit]=Terrain.EXIT;
        LevelTransition in=new LevelTransition(this,g.entry,LevelTransition.Type.REGULAR_ENTRANCE);transitions.add(in);
        RouteGame.anchor(RouteGame.bind(this,in,AncientContent.up(Dungeon.depth)),"entry");
        if(Dungeon.depth==AncientContent.LAST)RouteGame.anchor(RouteGame.reserveExit(this,g.exit,AncientContent.FUTURE),"exit");
        else{LevelTransition out=new LevelTransition(this,g.exit,LevelTransition.Type.REGULAR_EXIT);transitions.add(out);RouteGame.anchor(RouteGame.bind(this,out,AncientContent.down(Dungeon.depth)),"exit");}
        return true;
    }
    @Override protected ArrayList<Integer> free(boolean far){
        ArrayList<Integer> spots=super.free(far);
        for(int p=0;p<length();p++)if((map[p]==Terrain.CITY_STREET||map[p]==Terrain.CITY_PLAZA||map[p]==Terrain.CITY_COURT)&&findMob(p)==null&&heaps.get(p)==null&&(!far||distance(p,entrance())>6))spots.add(p);
        return spots;
    }
    @Override public void restoreFromBundle(com.watabou.utils.Bundle b){
        super.restoreFromBundle(b);
        // Existing TEST 01 floor: outside = empty cells reachable without crossing building doors.
        if(Dungeon.depth==29)for(LevelTransition t:transitions)if(AncientContent.FUTURE.equals(t.forkReserved)){
            t.forkReserved=null;t.type=LevelTransition.Type.REGULAR_EXIT;RouteGame.bind(this,t,AncientContent.down(29));
        }
        if(!b.getBoolean("city_street_v2")&&!(this instanceof WalkingCastleLevel)){
            boolean[] seen=new boolean[length()];java.util.ArrayDeque<Integer> q=new java.util.ArrayDeque<>();q.add(entrance());seen[entrance()]=true;
            while(!q.isEmpty()){int c=q.remove();if(map[c]==Terrain.EMPTY){map[c]=Terrain.CITY_STREET;updateCellFlags(c);}
                for(int n:AncientGeometry.neighbors8(width(),height(),c))if(!seen[n]&&(map[n]==Terrain.EMPTY||map[n]==Terrain.CITY_PLAZA||map[n]==Terrain.CITY_COURT||map[n]==Terrain.ENTRANCE||map[n]==Terrain.EXIT)){seen[n]=true;q.add(n);}}
            for(int p=0;p<length();p++)if((map[p]==Terrain.CITY_COURT&&!seen[p])||map[p]==Terrain.WALL_DECO){map[p]=map[p]==Terrain.WALL_DECO?Terrain.WALL:Terrain.EMPTY;updateCellFlags(p);}
        }
    }
    @Override public void storeInBundle(com.watabou.utils.Bundle b){super.storeInBundle(b);b.put("city_street_v2",true);}
    @Override public Mob createMob(){
        switch(Random.Int(6)){
            case 0:return new WalkingCityMobs.Gnome();case 1:return new WalkingCityMobs.Mage();
            case 2:return new WalkingCityMobs.Fire();case 3:return new WalkingCityMobs.Frost();
            case 4:return new WalkingCityMobs.Shock();default:return new WalkingCityMobs.MonkHouse();
        }
    }
    @Override protected void createItems(){
        super.createItems();
        ArrayList<Integer> spots=free(false);Random.shuffle(spots);
        // Test distribution: three sealed chests per floor, never on a stair.
        for(int i=0;i<3&&!spots.isEmpty();i++){
            Item item=Generator.random();if(item!=null){Heap heap=drop(item,spots.remove(spots.size()-1));heap.type=Heap.Type.STASIS_CHEST;}
        }
    }
    @Override public boolean activateTransition(Hero h,LevelTransition t){
        if(AncientContent.FUTURE.equals(t.forkReserved)){GLog.i(Messages.get(AncientSewerBossLevel.class,"future"));return false;}
        return super.activateTransition(h,t);
    }
    @Override public String tileName(int t){if(t==Terrain.STASIS_DOOR)return Messages.get(this,"sealed_door");if(t==Terrain.CITY_PLAZA||t==Terrain.CITY_COURT)return Messages.get(this,"city_floor");return super.tileName(t);}
    @Override public String tileDesc(int t){if(t==Terrain.STASIS_DOOR)return Messages.get(this,"sealed_door_desc");if(t==Terrain.CITY_PLAZA||t==Terrain.CITY_COURT)return Messages.get(this,"city_floor");return super.tileDesc(t);}
}
