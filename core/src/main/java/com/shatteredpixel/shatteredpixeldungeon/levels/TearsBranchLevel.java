// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.levels;
import com.shatteredpixel.shatteredpixeldungeon.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.content.TearsContent;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.routes.RouteGame;
import com.watabou.utils.Random;
import java.util.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.builders.RegionalBuilder;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.RegionalRooms;
/** Connected room grid with variable interior decoration; bosses use a single arena. */
public abstract class TearsBranchLevel extends Level {
    protected final ArrayList<RegionalBuilder.Chamber> generatedRooms=new ArrayList<>();
    protected boolean arena(){return false;}
    protected abstract boolean garden();
    protected int p(int x,int y){return x+y*width();}
    @Override protected boolean build(){
        feeling=Feeling.NONE;int ground=garden()?Terrain.GRASS:Terrain.EMPTY;
        int in,out;
        generatedRooms.clear();
        if(arena()){
            setSize(TearsLayout.SIZE,TearsLayout.SIZE);
            for(int y=0;y<height();y++)for(int x=0;x<width();x++)if(TearsLayout.open(x,y,true))map[p(x,y)]=ground;
            in=p(7,7);out=p(31,31);
        }else{
            RegionalBuilder.Layout layout=RegionalGeneration.build(this,garden()?RegionalBuilder.Profile.GARDEN:RegionalBuilder.Profile.TEARS,ground);
            generatedRooms.addAll(layout.rooms);in=layout.entry;out=layout.exit;
            for(RegionalBuilder.Chamber room:layout.rooms)for(int n=0;n<4;n++){
                int c=p(room.x+Random.Int(room.w),room.y+Random.Int(room.h));if(map[c]==ground&&!layout.protectedCell(c))map[c]=garden()?Terrain.HIGH_GRASS:Terrain.EMPTY_DECO;
            }
            DungeonStructure.populate(this,layout);
        }
        map[in]=Terrain.ENTRANCE;
        LevelTransition t=new LevelTransition(this,in,LevelTransition.Type.REGULAR_ENTRANCE);transitions.add(t);
        if(Dungeon.depth!=21)RouteGame.bind(this,t,Dungeon.depth==16?TearsContent.RETURN:TearsContent.up(Dungeon.depth));
        RouteGame.anchor(t,"entry");
        if(Dungeon.depth!=25){map[out]=Terrain.EXIT;RouteGame.anchor(RouteGame.place(this,out,TearsContent.down(Dungeon.depth)),"exit");}
        return true;
    }
    public int free(int minDist){ArrayList<Integer> cells=new ArrayList<>();for(int c=0;c<length();c++)if(open(c)&&distance(c,entrance())>=minDist&&findMob(c)==null&&heaps.get(c)==null&&plants.get(c)==null)cells.add(c);return cells.isEmpty()?-1:Random.element(cells);}
    public boolean open(int c){return RegionalGeneration.ordinary(this,c)&&passable[c]&&!solid[c]&&getTransition(c)==null;}
    protected void put(Mob m,int c){if(c>=0){m.pos=c;mobs.add(m);}}
    @Override public int exit(){return arena()?p(31,31):RegionalGeneration.exit(this,p(31,31));}
    @Override public int mobLimit(){return 0;}
    @Override public boolean spawnMob(int n){return false;}
    @Override public Actor addRespawner(){return null;}
    @Override public int fallCell(boolean pit){return entrance();}
    @Override public String tilesTex(){return garden()?"environment/tiles_apd_gardeners_tower.png":"environment/tiles_apd_city_of_tears.png";}
    @Override public String waterTex(){return garden()?Assets.Environment.WATER_CITY:"environment/water_apd_city_of_tears.png";}
    @Override public void playLevelMusic(){com.watabou.noosa.audio.Music.INSTANCE.play(garden()?"music/apd_gardeners_tower.ogg":"music/apd_city_of_tears.ogg",true);}
}
