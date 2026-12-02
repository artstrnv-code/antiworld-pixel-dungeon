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
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfLiquidFlame;
/** Six connected chambers. All six fossil cells are reachable without melting any other fossil. */
public class ResinCaveLevel extends Level {
 public boolean defeated;
 @Override public String tilesTex(){return "environment/tiles_resin_caves.png";}
 @Override public String waterTex(){return Assets.Environment.WATER_CAVES;}
 @Override protected boolean build(){feeling=Feeling.NONE;setSize(33,25);for(int row=0;row<2;row++)for(int col=0;col<3;col++)Painter.fill(this,2+10*col,2+11*row,9,9,Terrain.EMPTY);for(int row=0;row<2;row++)Painter.fill(this,6,6+11*row,21,1,Terrain.EMPTY);for(int col=0;col<3;col++)Painter.fill(this,6+10*col,6,1,12,Terrain.EMPTY);int p=3+3*width();map[p]=Terrain.ENTRANCE;transitions.add(new LevelTransition(this,p,LevelTransition.Type.BRANCH_ENTRANCE,Dungeon.depth,0,LevelTransition.Type.BRANCH_EXIT));return true;}
 @Override protected void createMobs(){for(int i=0;i<6;i++){int p=8+10*(i%3)+(8+11*(i/3))*width();Mob m=i%2==0?new DinosaurMob.Tyrannosaurus():new DinosaurMob.Triceratops();m.pos=p;mobs.add(m);}Mob p=new DinosaurMob.Pterodactyl();p.pos=26+17*width();mobs.add(p);}
 @Override protected void createItems(){for(int i=0;i<6;i++){int x=4+10*(i%3),y=4+11*(i/3);DinosaurTerrain.place(this,x+y*width(),DinosaurTerrain.Kind.FOSSIL,false);DinosaurTerrain.place(this,x+1+y*width(),DinosaurTerrain.Kind.AMBER,false);DinosaurTerrain.place(this,x+(y+1)*width(),DinosaurTerrain.Kind.RESIN,false);drop(new PotionOfLiquidFlame().quantity(2),x+3+(y+2)*width());}}
 @Override public void playLevelMusic(){com.shatteredpixel.shatteredpixeldungeon.content.RegionMusic.play("dinosaur_caves",false);}
 @Override public Mob createMob(){return new DinosaurMob.Tyrannosaurus();}
 @Override public Actor addRespawner(){return null;}
 @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("pterodactyl_defeated",defeated);}
 @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);defeated=b.getBoolean("pterodactyl_defeated");}
}
