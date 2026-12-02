// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.levels;
import com.shatteredpixel.shatteredpixeldungeon.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.*;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.*;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.watabou.utils.*;
import com.shatteredpixel.shatteredpixeldungeon.content.RegionMusic;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.*;
import com.shatteredpixel.shatteredpixeldungeon.items.*;
import com.shatteredpixel.shatteredpixeldungeon.items.keys.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.StandardRoom;
/** Native prison generation with local spawn substitutions and extra hazards. */
public class GehennaLevel extends PrisonLevel {
 public static class First extends GehennaLevel{} public static class Second extends GehennaLevel{} public static class Third extends GehennaLevel{} public static class Fourth extends GehennaLevel{}
 {color1=0x8a4430;color2=0xc47640;}
 @Override public String tilesTex(){return "environment/tiles_gehenna.png";}
 @Override public String waterTex(){return "environment/water_gehenna.png";}
 @Override public void playLevelMusic(){RegionMusic.play("gehenna",false);}
 @Override public void updateWandmakerQuestMusic(){} // same region theme throughout quest
 @Override protected int nTraps(){return 2*super.nTraps();}
 @Override protected Class<?>[] trapClasses(){return new Class<?>[]{BurningTrap.class,BlazingTrap.class,GrippingTrap.class,PoisonDartTrap.class,BearTrap.class};}
 @Override protected float[] trapChances(){return new float[]{5,2,4,3,4};}
 @Override public Mob createMob(){Mob m=super.createMob();if(m.getClass()==Skeleton.class&&Random.Int(2)==0)return new BurntSkeleton();if(m.getClass()==DM100.class&&Random.Int(2)==0)return new DM50();if(m.getClass()==Thief.class)return com.shatteredpixel.shatteredpixeldungeon.content.Alpha81.replace(new AngryThief());return m;}
 @Override protected void createItems(){super.createItems();placeContainer(Heap.Type.IRON_MAIDEN);if(Random.Int(3)==0)placeContainer(Heap.Type.IMPOSSIBLE_CHEST);}
 private void placeContainer(Heap.Type type){int p=randomDropCell(StandardRoom.class);if(p>=0&&p!=entrance()&&p!=exit()&&heaps.get(p)==null&&findMob(p)==null&&traps.get(p)==null)drop(new Gold(type==Heap.Type.IRON_MAIDEN?Random.IntRange(30,80):1),p).type=type;}
}
