package com.shatteredpixel.shatteredpixeldungeon.levels;
import com.shatteredpixel.shatteredpixeldungeon.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.content.ForgeContent;
import com.shatteredpixel.shatteredpixeldungeon.routes.RouteGame;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.watabou.utils.Random;
/** Open ring around a furnace, surrounded by individual rooms. */
public class ForgeLevel extends RatCityLevel {
 {color1=0x795329;color2=0xe9bf69;}
 @Override public String tilesTex(){return "environment/tiles_wish_forge.png";}
 @Override public String waterTex(){return Assets.Environment.WATER_CITY;}
 @Override public void playLevelMusic(){com.watabou.noosa.audio.Music.INSTANCE.play(Assets.Music.CITY_1,true);}
 @Override protected void stairs(int entry,int exit){map[entry]=Terrain.ENTRANCE;map[exit]=Terrain.EXIT;LevelTransition a=new LevelTransition(this,entry,LevelTransition.Type.REGULAR_ENTRANCE);transitions.add(a);RouteGame.anchor(RouteGame.bind(this,a,Dungeon.depth==16?ForgeContent.RETURN:ForgeContent.up(Dungeon.depth)),"entry");if(Dungeon.depth==20){LevelTransition b=new LevelTransition(this,exit,LevelTransition.Type.REGULAR_EXIT);transitions.add(b);RouteGame.anchor(RouteGame.bind(this,b,com.shatteredpixel.shatteredpixeldungeon.content.CatacombContent.ENTER),"exit");}else{LevelTransition b=new LevelTransition(this,exit,LevelTransition.Type.REGULAR_EXIT);transitions.add(b);RouteGame.anchor(RouteGame.bind(this,b,ForgeContent.down(Dungeon.depth)),"exit");}}
 @Override protected boolean build(){feeling=Feeling.NONE;setSize(ForgeRules.W,ForgeRules.W);Painter.fill(this,8,8,29,29,Terrain.EMPTY);for(int p=0;p<length();p++)if(ForgeRules.hole(p%width(),p/width()))map[p]=Terrain.CHASM;
 // Four sides, separate rooms with doorways to the ring.
 for(int i=9;i<=33;i+=6){Painter.fill(this,i,2,5,6,Terrain.EMPTY);map[i+2+7*width()]=Terrain.DOOR;Painter.fill(this,i,37,5,6,Terrain.EMPTY);map[i+2+37*width()]=Terrain.DOOR;Painter.fill(this,2,i,6,5,Terrain.EMPTY);map[7+(i+2)*width()]=Terrain.DOOR;Painter.fill(this,37,i,6,5,Terrain.EMPTY);map[37+(i+2)*width()]=Terrain.DOOR;}
 decorateForge();stairs(22+39*width(),22+5*width());com.shatteredpixel.shatteredpixeldungeon.levels.rooms.RegionalRooms.addForge(this);return true;}
 protected void decorateForge(){for(int p=width();p<length()-width();p++){if(!insideMap(p))continue;if(map[p]==Terrain.EMPTY&&Random.Int(12)==0)map[p]=Terrain.EMPTY_DECO;else if(map[p]==Terrain.WALL&&(map[p+width()]==Terrain.EMPTY||map[p+width()]==Terrain.EMPTY_DECO)&&Random.Int(5)==0)map[p]=Terrain.WALL_DECO;}}
 @Override public Mob createMob(){switch(Random.Int(4)){case 0:return new ForgeMobs.Smith();case 1:return new ForgeMobs.Machine();case 2:return new ForgeMobs.IndorElemental();default:return new ForgeMobs.Melting();}}
 @Override public int mobLimit(){return com.shatteredpixel.shatteredpixeldungeon.difficulty.DifficultyAPI.count(12+Dungeon.depth-16);}
}
