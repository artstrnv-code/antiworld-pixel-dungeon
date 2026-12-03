// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.levels;

import com.shatteredpixel.shatteredpixeldungeon.difficulty.DifficultyAPI;
import com.shatteredpixel.shatteredpixeldungeon.difficulty.HardRules;

import com.shatteredpixel.shatteredpixeldungeon.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.*;
import com.shatteredpixel.shatteredpixeldungeon.content.RatCityContent;
import com.shatteredpixel.shatteredpixeldungeon.levels.builders.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.entrance.EntranceRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.exit.ExitRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.secret.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.ratcity.*;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.ShadowCaster;
import com.shatteredpixel.shatteredpixeldungeon.routes.RouteGame;
import com.watabou.utils.*;
import java.util.ArrayList;
import java.util.Arrays;

/** New floors use the SPD room lifecycle; ALPHA5's saved maps and arena keep their original class. */
public class RatCityTownLevel extends RegularLevel {
    { color1=0x6e5136; color2=0xc69b63; feeling=Feeling.CHASM; }
    @Override public String tilesTex(){return Assets.Environment.TILES_SEWERS;}
    @Override public String waterTex(){return Assets.Environment.WATER_SEWERS;}
    @Override public void playLevelMusic(){com.shatteredpixel.shatteredpixeldungeon.content.RegionMusic.play("rat_city",false);}
    @Override protected ArrayList<Room> initRooms(){
        ArrayList<Room> result=new ArrayList<>();
        result.add(roomEntrance=new EntranceRoom()); result.add(roomExit=new ExitRoom());
        // Enclosed houses, cover and bridges. All are real StandardRooms.
        for(int i=0;i<DifficultyAPI.count(12);i++) {
            StandardRoom room=i%4==0?new ChasmBridgeRoom():i%4==1?new PillarsRoom():i%4==2?new CellBlockRoom():new EmptyRoom();
            result.add(room);
        }
        if(Dungeon.shopOnLevel()) result.add(new RatShopRoom());
        // Keep regional pools independent of the vanilla run-wide weak-floor/pit scheduler.
        if(Dungeon.depth==8) {
            result.add(new LaboratoryRoom());
            Dungeon.LimitedDrops.LAB_ROOM.count=Math.max(Dungeon.LimitedDrops.LAB_ROOM.count,2);
        }
        else RegionRooms.add(result,1,Arrays.asList(ArmoryRoom::new,TreasuryRoom::new,StorageRoom::new,TrapsRoom::new,LibraryRoom::new,CrystalChoiceRoom::new),Random::Int);
        RegionRooms.add(result,1,Arrays.asList(RatRooms.Warehouse::new,RatRooms.Armory::new,RatRooms.Lab::new,RatRooms.BridgeCache::new,RatRooms.Treasury::new,RatRooms.Nest::new),Random::Int);
        RegionRooms.add(result,1,Arrays.asList(SecretLibraryRoom::new,SecretLarderRoom::new,SecretLaboratoryRoom::new,SecretHoardRoom::new,SecretMazeRoom::new),Random::Int);
        RegionRooms.add(result,1,Arrays.asList(RatRooms.Hideout::new,RatRooms.Home::new,RatRooms.HiddenLab::new,RatRooms.HiddenBridge::new,RatRooms.RoyalCache::new),Random::Int);
        return result;
    }
    @Override protected Builder builder(){return new LoopBuilder().setLoopShape(2,0.4f,Random.Float(0f,0.5f));}
    @Override protected Painter painter(){return new RatCityPainter();}
    @Override protected boolean build(){
        feeling=Feeling.CHASM;
        if(!super.build())return false;
        LevelTransition a=getTransition(LevelTransition.Type.REGULAR_ENTRANCE), b=getTransition(LevelTransition.Type.REGULAR_EXIT);
        RouteGame.anchor(RouteGame.bind(this,a,Dungeon.depth==6?RatCityContent.RETURN:RatCityContent.up(Dungeon.depth)),"entry");
        RouteGame.anchor(RouteGame.bind(this,b,RatCityContent.down(Dungeon.depth)),"exit");
        return true;
    }
    @Override public Mob createMob(){return RatCityLevel.newCityMob();}
    @Override public int mobLimit(){return DifficultyAPI.count(RatCityRules.mobLimit(Dungeon.depth));}
    @Override public float respawnCooldown(){return RatCityRules.respawnCooldown(super.respawnCooldown());}
    @Override protected void createMobs(){
        // A finite pool prevents hangs on small or heavily obstructed seeds.
        ArrayList<Integer> cells=new ArrayList<>();
        boolean[] fov=new boolean[length()]; Point e=cellToPoint(entrance());
        ShadowCaster.castShadow(e.x,e.y,width(),fov,losBlocking,8);
        for(Room room:rooms) if(room instanceof StandardRoom && room!=roomEntrance)
            for(Point p:room.charPlaceablePoints(this)){
                int c=pointToCell(p);
                if(passable[c]&&!solid[c]&&!pit[c]&&!fov[c]&&distance(c,entrance())>=5&&c!=exit()&&findMob(c)==null&&traps.get(c)==null&&!cells.contains(c))cells.add(c);
            }
        Random.shuffle(cells);
        int remaining=mobLimit();
        for(Mob m:mobs)if(m.alignment==Char.Alignment.ENEMY)remaining--;
        for(int i=0;i<remaining&&!cells.isEmpty();i++){
            Mob m=com.shatteredpixel.shatteredpixeldungeon.content.HardBestiary.replace(this,createMob()); rollForChampion(m);
            int n=cells.size()-1;
            if(Char.hasProp(m,Char.Property.LARGE))while(n>=0&&!openSpace[cells.get(n)])n--;
            if(n>=0){m.pos=cells.remove(n);mobs.add(m);}
        }
    }
    @Override protected boolean spawnNativeRegionLore(){return false;}
    @Override protected int randomDropCell(){
        int c=super.randomDropCell();if(c>=0)return c;
        // Native room placement can exhaust its attempts. Mandatory items must still be reachable.
        for(Room room:rooms)if(room instanceof StandardRoom && room!=roomEntrance)
            for(Point p:room.itemPlaceablePoints(this)){
                int cell=pointToCell(p);
                if(passable[cell]&&!solid[cell]&&!pit[cell]&&cell!=exit()&&traps.get(cell)==null&&findMob(cell)==null&&heaps.get(cell)==null)return cell;
            }
        return entrance();
    }
    @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);RatCityLevel.restoreCityRats(mobs);}
    @Override public int fallCell(boolean intoPit){int cell=super.fallCell(intoPit);return cell<0?entrance():cell;}
}
