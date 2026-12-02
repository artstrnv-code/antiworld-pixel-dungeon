// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.levels;
import com.shatteredpixel.shatteredpixeldungeon.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.*;
import com.shatteredpixel.shatteredpixeldungeon.content.MirrorContent;
import com.shatteredpixel.shatteredpixeldungeon.difficulty.DifficultyAPI;
import com.shatteredpixel.shatteredpixeldungeon.items.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.builders.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.entrance.EntranceRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.exit.ExitRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.secret.*;
import com.shatteredpixel.shatteredpixeldungeon.routes.RouteGame;
import com.watabou.noosa.audio.Music;
import com.watabou.utils.*;
import java.util.ArrayList;
/** Endgame region. The native effective depth is 21..25; local depth is 1..5. */
public class MirrorLevel extends RegularLevel {
    {color1=0x586d86;color2=0x9bb9c7;}
    public int localDepth(){return Dungeon.depth-MirrorContent.FIRST+1;}
    @Override public String tilesTex(){return "environment/tiles_mirror.png";}
    @Override public String waterTex(){return "environment/water_mirror.png";}
    @Override public void playLevelMusic(){Music.INSTANCE.play("music/apd_mirror_room.ogg",true);}
    private static final Class<?>[] STANDARD={EmptyRoom.class,AquariumRoom.class,BurnedRoom.class,CaveRoom.class,CavesFissureRoom.class,CellBlockRoom.class,ChasmBridgeRoom.class,ChasmRoom.class,CircleBasinRoom.class,CirclePitRoom.class,CircleWallRoom.class,FissureRoom.class,GrassyGraveRoom.class,HallwayRoom.class,LibraryHallRoom.class,LibraryRingRoom.class,MinefieldRoom.class,PillarsRoom.class,PlantsRoom.class,PlatformRoom.class,RegionDecoBridgeRoom.class,RegionDecoLineRoom.class,RegionDecoPatchRoom.class,RingRoom.class,RitualRoom.class,RuinsRoom.class,SegmentedLibraryRoom.class,SegmentedRoom.class,SewerPipeRoom.class,SkullsRoom.class,StatueLineRoom.class,StatuesRoom.class,StripedRoom.class,StudyRoom.class,SuspiciousChestRoom.class,WaterBridgeRoom.class};
    private static final Class<?>[] SPECIAL={ArmoryRoom.class,CryptRoom.class,CrystalChoiceRoom.class,CrystalPathRoom.class,CrystalVaultRoom.class,GardenRoom.class,LaboratoryRoom.class,LibraryRoom.class,MagicWellRoom.class,MagicalFireRoom.class,PoolRoom.class,RunestoneRoom.class,SacrificeRoom.class,SentryRoom.class,ShopRoom.class,StatueRoom.class,StorageRoom.class,ToxicGasRoom.class,TrapsRoom.class,TreasuryRoom.class,FreezerRoom.class,com.shatteredpixel.shatteredpixeldungeon.levels.rooms.ratcity.RatRooms.Warehouse.class,com.shatteredpixel.shatteredpixeldungeon.levels.rooms.ratcity.RatRooms.BridgeCache.class,com.shatteredpixel.shatteredpixeldungeon.levels.rooms.ratcity.RatRooms.Nest.class};
    private static final Class<?>[] SECRET={SecretArtilleryRoom.class,SecretChestChasmRoom.class,SecretGardenRoom.class,SecretHoardRoom.class,SecretHoneypotRoom.class,SecretLaboratoryRoom.class,SecretLarderRoom.class,SecretLibraryRoom.class,SecretMazeRoom.class,SecretRunestoneRoom.class,SecretSummoningRoom.class,SecretWellRoom.class,FrozenLaboratoryRoom.class,com.shatteredpixel.shatteredpixeldungeon.levels.rooms.ratcity.RatRooms.Hideout.class,com.shatteredpixel.shatteredpixeldungeon.levels.rooms.ratcity.RatRooms.HiddenBridge.class,com.shatteredpixel.shatteredpixeldungeon.levels.rooms.ratcity.RatRooms.RoyalCache.class};
    private static Room sample(Class<?>[] pool){return (Room)Reflection.newInstance(pool[Random.Int(pool.length)]);}
    @Override protected ArrayList<Room> initRooms(){
        ArrayList<Room> r=new ArrayList<>();r.add(roomEntrance=new EntranceRoom());r.add(roomExit=new ExitRoom());
        for(int i=0;i<DifficultyAPI.count(18);i++)r.add(i%4==0?new ChasmBridgeRoom():sample(STANDARD));
        for(int i=0,n=Random.IntRange(9,18);i<n;i++)r.add(sample(SPECIAL));
        for(int i=0,n=Random.IntRange(5,12);i<n;i++)r.add(sample(SECRET));
        return r;
    }
    @Override protected Builder builder(){return new LoopBuilder().setLoopShape(2,.45f,Random.Float(0f,.4f));}
    @Override protected Painter painter(){return new RatCityPainter();}
    @Override protected boolean build(){
        feeling=Feeling.CHASM;
        if(!super.build())return false;
        LevelTransition a=getTransition(LevelTransition.Type.REGULAR_ENTRANCE),b=getTransition(LevelTransition.Type.REGULAR_EXIT);
        RouteGame.anchor(a,"entry");
        if(Dungeon.depth>MirrorContent.FIRST)RouteGame.bind(this,a,MirrorContent.up(Dungeon.depth));
        else {a.forkReserved="mirror.no_return";a.destDepth=Dungeon.depth;a.destBranch=Dungeon.branch;}
        if(Dungeon.depth<MirrorContent.LAST)RouteGame.anchor(RouteGame.bind(this,b,MirrorContent.down(Dungeon.depth)),"exit");return true;
    }
    @Override public Mob createMob(){return MirrorMobs.random();}
    @Override public int mobLimit(){return DifficultyAPI.count(28+localDepth()*2);}
    @Override public float respawnCooldown(){return Math.min(12f,super.respawnCooldown()*.5f);}
    @Override protected void createMobs(){
        // Retain friendly shopkeepers, but replace room-generated monsters with reflections.
        replaceRoomMonsters();
        ArrayList<Integer> cells=new ArrayList<>();
        for(Room r:rooms)if(r instanceof StandardRoom && r!=roomEntrance)for(Point p:r.charPlaceablePoints(this)){
            int c=pointToCell(p);if(passable[c]&&!solid[c]&&!pit[c]&&distance(c,entrance())>=8&&getTransition(c)==null&&findMob(c)==null&&traps.get(c)==null&&!cells.contains(c))cells.add(c);
        }
        Random.shuffle(cells);int n=mobLimit();for(int i=0;i<n&&!cells.isEmpty();i++){Mob m=createMob();rollForChampion(m);m.pos=cells.remove(cells.size()-1);mobs.add(m);}
    }
    private void replaceRoomMonsters(){
        for(Mob m:new ArrayList<>(mobs)){
            if(m instanceof MirrorMobs.Serpent||m instanceof MirrorMobs.Robber||m instanceof MirrorMobs.Sorcerer||m instanceof MirrorMobs.Revenant||m instanceof MirrorMobs.Gaze)continue;
            if(m.alignment!=Char.Alignment.ENEMY && !(m instanceof Mimic) && !(m instanceof Statue))continue;
            if(m instanceof Mimic && ((Mimic)m).items!=null){for(Item it:((Mimic)m).items)drop(it,m.pos);}
            if(m instanceof Statue && ((Statue)m).weapon()!=null)drop(((Statue)m).weapon(),m.pos);
            Mob replacement=createMob();replacement.pos=m.pos;mobs.remove(m);mobs.add(replacement);
        }
    }
    @Override protected boolean spawnNativeRegionLore(){return false;}
    @Override protected int randomDropCell(){int c=super.randomDropCell();if(c>=0)return c;for(Room r:rooms)if(r instanceof StandardRoom && r!=roomEntrance)for(Point p:r.itemPlaceablePoints(this)){int cell=pointToCell(p);if(passable[cell]&&!pit[cell]&&!solid[cell]&&getTransition(cell)==null&&heaps.get(cell)==null&&findMob(cell)==null&&traps.get(cell)==null)return cell;}return entrance();}
    @Override protected void createItems(){
        // Room keys/mandatory drops use the standard allocator, extra treasure uses the full generator.
        super.createItems();
        for(int i=0;i<DifficultyAPI.count(Random.IntRange(com.shatteredpixel.shatteredpixeldungeon.content.MirrorRules.EXTRA_MIN,com.shatteredpixel.shatteredpixeldungeon.content.MirrorRules.EXTRA_MAX));i++){Item it=mirrorLoot();if(it!=null)drop(it,randomDropCell());}
        for(Room room:rooms)if(room instanceof StandardRoom && room!=roomEntrance && Random.Int(com.shatteredpixel.shatteredpixeldungeon.content.MirrorRules.RICH_ROOM_CHANCE)==0){ArrayList<Point> cells=new ArrayList<>(room.itemPlaceablePoints(this));if(!cells.isEmpty())for(int i=0,n=Random.IntRange(4,9);i<n;i++) {Point p=cells.get(Random.Int(cells.size()));int cell=pointToCell(p);if(passable[cell]&&!pit[cell]&&!solid[cell]&&getTransition(cell)==null&&traps.get(cell)==null)drop(mirrorLoot(),cell);}}
        replaceRoomMonsters();
    }
    private Item mirrorLoot(){
        int roll=Random.Int(100);Item item;
        if(roll<6)item=new com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfUpgrade();
        else if(roll<12)item=new com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfStrength();
        else if(roll<18)item=Generator.random(Generator.Category.TRINKET);
        else if(roll<24)item=Generator.mirrorArtifact();
        else item=Generator.random();
        for(int i=0;i<8 && com.shatteredpixel.shatteredpixeldungeon.actors.hero.TaintedHeroAPI.blocked(item);i++)item=Generator.random();
        return com.shatteredpixel.shatteredpixeldungeon.actors.hero.TaintedHeroAPI.blocked(item)?Generator.random(Generator.Category.GOLD):item;
    }
    @Override public int fallCell(boolean pitRoom){int p=super.fallCell(false);return p<0?entrance():p;}
}
