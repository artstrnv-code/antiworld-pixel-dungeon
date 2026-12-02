package com.shatteredpixel.shatteredpixeldungeon.levels;
import com.shatteredpixel.shatteredpixeldungeon.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.*;
import com.shatteredpixel.shatteredpixeldungeon.items.*;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.utils.*;
import java.util.ArrayList;
/** Same wide arena geometry as DM-300; the breeding machine is present from generation. */
public class DinosaurBossLevel extends CavesBossLevel {
 @Override public void playLevelMusic(){
     if(locked) playArenaMusic();
     else if(map[14+13*width()]==Terrain.CUSTOM_DECO) com.watabou.noosa.audio.Music.INSTANCE.end();
     else com.shatteredpixel.shatteredpixeldungeon.content.RegionMusic.play("dinosaur_caves",false);
 }
 @Override protected void playArenaMusic(){com.shatteredpixel.shatteredpixeldungeon.content.RegionMusic.play("dinosaur_caves",true);}
 @Override public String tilesTex(){return "environment/tiles_dinosaur_caves.png";}
 @Override protected void createMobs(){if(map[gate.top*width()+gate.left]!=Terrain.CUSTOM_DECO)return;for(Mob existing:mobs)if(existing instanceof BreedingMachine)return;BreedingMachine m=new BreedingMachine();m.pos=16+25*width();mobs.add(m);}
 @Override protected void spawnArenaBoss(){for(Mob m:mobs)if(m instanceof BreedingMachine){((BreedingMachine)m).awaken();break;}}
 @Override public void occupyCell(Char ch){super.occupyCell(ch);if(ch==Dungeon.hero&&!locked)for(Mob m:mobs)if(m instanceof BreedingMachine&&distance(m.pos,ch.pos)<=7){seal();break;}}
 public int openClutch(int stage){int total=0;int corner=pylonPositions[stage==1?0:3];for(int i=0;i<4;i++){DinosaurMob.FreshEgg egg=new DinosaurMob.FreshEgg();egg.clutch=stage;if(DinosaurMob.spawnNear(this,corner,egg,true)>=0)total++;}return total;}
}
