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
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.*;
/** Keep native caves' rooms, shop, loot curve, bats and shamans. */
public class DinosaurCavesLevel extends CavesLevel {
 public static class First extends DinosaurCavesLevel{} public static class Second extends DinosaurCavesLevel{} public static class Third extends DinosaurCavesLevel{} public static class Fourth extends DinosaurCavesLevel{}
 @Override public void playLevelMusic(){com.shatteredpixel.shatteredpixeldungeon.content.RegionMusic.play("dinosaur_caves",false);}
 @Override public String tilesTex(){return "environment/tiles_dinosaur_caves.png";}
 @Override public Mob createMob(){Mob m=super.createMob();if(m instanceof Spinner)return new DinosaurMob.Stegosaurus();if(m instanceof DM200)return new DinosaurMob.Incubator();if(!(m instanceof Bat)&&!(m instanceof Shaman)&&Random.Int(40)==0)return new DinosaurMob.FossilTyrannosaurus();return m;}
 @Override protected void createMobs(){super.createMobs();for(Mob m:new ArrayList<>(mobs))if(m instanceof Blacksmith){DwarfScientist n=new DwarfScientist();n.pos=m.pos;mobs.remove(m);mobs.add(n);}for(int i=0;i<2;i++){int p=randomRespawnCell(null);if(p>=0){for(int j=0;j<3;j++)DinosaurMob.spawnNear(this,p,new DinosaurMob.Hatchling(),false);}}}
 @Override protected void createItems(){super.createItems();for(int i=0;i<5;i++){int p=randomRespawnCell(null);if(p>=0)DinosaurMob.spawnNear(this,p,com.shatteredpixel.shatteredpixeldungeon.content.HardBestiary.egg(),false);}for(int i=0;i<12;i++){int p=randomRespawnCell(null);if(p>=0)DinosaurTerrain.place(this,p,DinosaurTerrain.Kind.RESIN,false);}}
 @Override protected boolean allowBranchEntry(Hero hero,LevelTransition t){if(t.type!=LevelTransition.Type.BRANCH_EXIT)return true;for(Mob m:mobs)if(m instanceof DwarfScientist&&((DwarfScientist)m).given&&!((DwarfScientist)m).completed)return true;return false;}
}
