// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.scenes;

import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTileSheet;
import com.shatteredpixel.shatteredpixeldungeon.levels.ForgeRules;
import com.watabou.noosa.*;
import java.util.ArrayList;

/** A world-space tile stage using the same 16px atlas and layout as the game.
 *  Owns only visuals, never Dungeon.level, Actor lists or pathfinding. */
public class CutsceneStage extends Group {
    public static final int TILE=16;
    private final Tilemap tiles;
    private final int[] visuals;
    private final ArrayList<Integer> metal=new ArrayList<>();
    private float clock;private int frame;
    private CutsceneStage(String texture,int width,int height){
        tiles=new Tilemap(texture,new TextureFilm(texture,TILE,TILE));
        visuals=new int[width*height];tiles.map(visuals,width);add(tiles);
    }
    public static CutsceneStage forge(){
        int w=ForgeRules.BOSS_W;
        CutsceneStage stage=new CutsceneStage("environment/tiles_wish_forge.png",w,w);
        for(int y=0;y<w;y++)for(int x=0;x<w;x++){
            int cell=x+y*w;
            switch(ForgeRules.arenaPart(x,y,w)){
                case WALL:stage.visuals[cell]=DungeonTileSheet.FLAT_WALL;break;
                case FLOOR:stage.visuals[cell]=(x*17+y*31)%13==0?DungeonTileSheet.FLOOR_DECO:DungeonTileSheet.FLOOR;break;
                case FURNACE:stage.visuals[cell]=260;stage.metal.add(cell);break;
            }
        }
        stage.visuals[w/2+(w-6)*w]=DungeonTileSheet.ENTRANCE;
        stage.visuals[w/2+5*w]=DungeonTileSheet.EXIT;
        stage.tiles.updateMap();return stage;
    }
    public static CutsceneStage voidRoom(){
        int w=23,h=19;CutsceneStage stage=new CutsceneStage("environment/tiles_shadow_zone.png",w,h);
        for(int y=0;y<h;y++)for(int x=0;x<w;x++)stage.visuals[x+y*w]=x<1||y<1||x>=w-1||y>=h-1?DungeonTileSheet.FLAT_WALL:((x*17+y*31)%11==0?DungeonTileSheet.FLOOR_DECO:DungeonTileSheet.FLOOR);
        stage.tiles.updateMap();return stage;
    }
    public static float center(int tile){return (tile+.5f)*TILE;}
    public void follow(float x,float y){Camera.main.snapTo(x,y);}
    @Override public synchronized void update(){
        super.update();if(!visible||metal.isEmpty())return;
        clock+=Game.elapsed;if(clock>=.24f){clock%=.24f;frame=(frame+1)%4;for(int c:metal)visuals[c]=260+frame;tiles.updateMap();}
    }
    public static void at(Image image,float x,float y){image.x=x-image.width()/2f;image.y=y-image.height()/2f;}
}
