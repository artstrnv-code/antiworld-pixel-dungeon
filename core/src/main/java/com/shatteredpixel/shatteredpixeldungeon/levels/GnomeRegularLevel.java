package com.shatteredpixel.shatteredpixeldungeon.levels;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.TaintedHuntressAPI;
import com.shatteredpixel.shatteredpixeldungeon.content.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.RockerGuitarRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.CavesPainter;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.routes.RouteGame;
import com.watabou.utils.Random;
import java.util.ArrayList;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.*;
/** Native cave room pool, loot and secrets; no dwarf blacksmith quest on this branch. */
public class GnomeRegularLevel extends RegularLevel {
 {color1=0x394451;color2=0x96b6c4;}
 @Override public String tilesTex(){return "environment/tiles_gnome_mines.png";}
 @Override public String waterTex(){return "environment/water_gnome_mines.png";}
 @Override public void playLevelMusic(){RegionMusic.play(GnomeContent.REGION,false);}
 @Override protected int standardRooms(boolean max){return max?7:6+Random.chances(new float[]{2,1});}
 @Override protected int specialRooms(boolean max){return max?3:2+Random.chances(new float[]{4,1});}
 @Override protected Painter painter(){return new CavesPainter().setWater(feeling==Feeling.WATER?.85f:.30f,6).setGrass(feeling==Feeling.GRASS?.65f:.15f,3).setTraps(nTraps(),trapClasses(),trapChances());}
 @Override protected ArrayList<Room> initRooms(){ArrayList<Room> r=super.initRooms();if(Dungeon.depth==13&&!TaintedHuntressAPI.huntress(Dungeon.hero))r.add(new RockerGuitarRoom());return r;}
 @Override protected boolean build(){if(!super.build())return false;for(LevelTransition t:transitions){if(t.type==LevelTransition.Type.REGULAR_ENTRANCE)RouteGame.anchor(RouteGame.bind(this,t,Dungeon.depth==11?GnomeContent.RETURN:GnomeContent.up(Dungeon.depth)),"entry");else if(t.type==LevelTransition.Type.REGULAR_EXIT)RouteGame.anchor(RouteGame.bind(this,t,GnomeContent.down(Dungeon.depth)),"exit");}// Already-solid native decorations can become crystal clusters without obstructing loot routes.
 for(int i=0;i<length();i++)if(map[i]==Terrain.REGION_DECO||map[i]==Terrain.REGION_DECO_ALT&&Random.Int(2)==0)map[i]=Terrain.MINE_CRYSTAL;
 return true;}
 @Override public Mob createMob(){switch(Random.Int(5)){case 0:return new Spinner();case 1:return new Bat();case 2:return new GnomeMobs.Scurrying();case 3:return new GnomeMobs.Fat();default:return new GnomeMobs.Tamer();}}
 @Override protected void createMobs(){super.createMobs();for(Mob m:new ArrayList<>(mobs))if(m instanceof GnomeMobs.Tamer){Bat b=new Bat();if(DinosaurMob.spawnNear(this,m.pos,b,false)>=0)((GnomeMobs.Tamer)m).pair(b);}if(Dungeon.depth==13){GnomeRocker r=new GnomeRocker();int p=randomRespawnCell(r);if(p<0||findMob(p)!=null){p=-1;for(int i=0;i<length();i++)if(insideMap(i)&&passable[i]&&!pit[i]&&findMob(i)==null&&getTransition(i)==null&&!(room(i) instanceof RockerGuitarRoom)){p=i;break;}}if(p>=0){r.pos=p;mobs.add(r);}}}
 @Override protected void createItems(){super.createItems();for(Room r:rooms)if(r instanceof RockerGuitarRoom){Level.set(pointToCell(((RockerGuitarRoom)r).entrance()),Terrain.RED_DOOR,this);}}
	@Override
	protected Class<?>[] trapClasses() {
		return new Class[]{
				BurningTrap.class, PoisonDartTrap.class, FrostTrap.class, StormTrap.class, CorrosionTrap.class,
				GrippingTrap.class, RockfallTrap.class,  GuardianTrap.class,
				ConfusionTrap.class, SummoningTrap.class, WarpingTrap.class, PitfallTrap.class, GatewayTrap.class, GeyserTrap.class };
	}

	@Override
	protected float[] trapChances() {
		return new float[]{
				4, 4, 4, 4, 4,
				2, 2, 2,
				1, 1, 1, 1, 1, 1 };
	}
	
}
