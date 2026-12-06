// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.levels;
import com.shatteredpixel.shatteredpixeldungeon.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.*;
import com.shatteredpixel.shatteredpixeldungeon.content.AlienContent;
import com.shatteredpixel.shatteredpixeldungeon.items.*;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.Bomb;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.plants.SaucerPlants;
import com.shatteredpixel.shatteredpixeldungeon.routes.RouteGame;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.noosa.audio.Music;
import com.watabou.utils.*;
import java.util.ArrayList;
import com.shatteredpixel.shatteredpixeldungeon.levels.builders.RegionalBuilder;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.RegionalRooms;
/** City blocks surround a connected street grid; sealed reward rooms are never mandatory. */
public class SaucerLevel extends Level {
    static final int SIZE=35;
    private final ArrayList<Integer> rewards=new ArrayList<>();
    public boolean arenaFloor(){return false;}
    protected int c(int x,int y){return x+y*width();}
    @Override protected boolean build(){feeling=Feeling.NONE;setSize(SIZE,SIZE);rewards.clear();int in=c(2,32),out=c(32,2);
        if(arenaFloor()){for(int y=2;y<33;y++)for(int x=2;x<33;x++)map[c(x,y)]=Terrain.EMPTY;}
        else {
            RegionalBuilder.Layout layout=RegionalGeneration.build(this,RegionalBuilder.Profile.SAUCER,Terrain.EMPTY);
            in=layout.entry;out=layout.exit;
            for(RegionalBuilder.Chamber room:layout.rooms){
                RegionalGeneration.fixture(this,layout,c(room.x+1,room.y+1),Terrain.SAUCER_PANEL);
                RegionalGeneration.fixture(this,layout,c(room.x+room.w-2,room.y+1),Terrain.SAUCER_GARDEN);
                RegionalGeneration.fixture(this,layout,c(room.x+1,room.y+room.h-2),Terrain.SAUCER_REMAINS);
            }
            // Optional sealed rooms are annexes, never part of the connected main route.
            for(int i=0,n=Random.IntRange(1,2);i<n;i++){
                RegionalBuilder.Annex annex=layout.annex(8,Random::Int);if(annex==null)break;
                RegionalBuilder.Chamber b=annex.bounds;
                for(int y=b.y+1;y<b.y+b.h-1;y++)for(int x=b.x+1;x<b.x+b.w-1;x++)map[c(x,y)]=Terrain.EMPTY;
                map[annex.door]=Random.Int(2)==0?Terrain.SAUCER_GLASS:Terrain.SAUCER_METAL;
                rewards.add(b.center(width()));
                // Keep random teleport, monsters and ordinary loot out of sealed vaults.
                RegionalRooms.reserve(this,annex);
            }
            DungeonStructure.populate(this,layout);
        }
        map[in]=Terrain.ENTRANCE;map[out]=Terrain.EXIT;
        LevelTransition t=new LevelTransition(this,in,LevelTransition.Type.REGULAR_ENTRANCE);transitions.add(t);RouteGame.bind(this,t,"alien.up."+(Dungeon.depth+5));RouteGame.anchor(t,"entry");
        RouteGame.anchor(RouteGame.place(this,out,arenaFloor()?"saucer.exit":"alien.down."+(Dungeon.depth+5)),"exit");return true;
    }
    @Override public int exit(){return arenaFloor()?c(32,2):RegionalGeneration.exit(this,c(32,2));}
    private int free(){ArrayList<Integer> cells=new ArrayList<>();for(int p=0;p<length();p++)if(RegionalGeneration.ordinary(this,p)&&map[p]==Terrain.EMPTY&&findMob(p)==null&&heaps.get(p)==null&&plants.get(p)==null&&getTransition(p)==null&&distance(p,entrance())>3)cells.add(p);return cells.isEmpty()?-1:Random.element(cells);}
    @Override public Mob createMob(){switch(Random.Int(5)){case 0:return new SaucerMobs.Crawler();case 1:return new SaucerMobs.Jumper();case 2:return new SaucerMobs.Spitter();case 3:return new SaucerMobs.Builder();default:return new SaucerMobs.Vendor();}}
    @Override protected void createMobs(){if(arenaFloor()){Mob boss=new SaucerMobs.Commander();boss.pos=c(17,5);mobs.add(boss);}else for(int i=0;i<RegionalGeneration.population(this,8,300);i++){int p=free();if(p>=0){Mob m=createMob();m.pos=p;mobs.add(m);}}}
    @Override protected void createItems(){if(!arenaFloor()){
        for(int p:rewards)drop(Generator.randomUsingDefaults(),p);
        // Ten bombs, grouped in four supply caches rather than ten separate heaps.
        for(int i=0;i<4;i++){int p=free();if(p>=0)drop(new Bomb().quantity(i<2?3:2),p);}
        for(int i=0;i<4;i++){int p=free();if(p>=0){PlantAt(i,p);}}
        for(int i=0;i<4;i++){int p=free();if(p>=0)drop(i%2==0?new SaucerPlants.Cosmo.Seed():new SaucerPlants.Light.Seed(),p);}}
        for(Item i:itemsToSpawn){int p=free();if(p>=0)drop(i,p);}itemsToSpawn.clear();}
    private void PlantAt(int i,int p){com.shatteredpixel.shatteredpixeldungeon.plants.Plant plant=i%2==0?new SaucerPlants.Cosmo():new SaucerPlants.Light();plant.pos=p;plants.put(p,plant);}
    @Override public int mobLimit(){return 0;} @Override public boolean spawnMob(int n){return false;} @Override public Actor addRespawner(){return null;}
    @Override public int fallCell(boolean pit){return entrance();}
    @Override public String tilesTex(){return "environment/tiles_saucer.png";} @Override public String waterTex(){return Assets.Environment.WATER_CITY;}
    @Override public void playLevelMusic(){Music.INSTANCE.play(arenaFloor()&&!((Arena)this).defeated?"music/apd_old_commander_boss.ogg":"music/apd_flying_saucer.ogg",true);}
    @Override public String tileName(int t){return (com.shatteredpixel.shatteredpixeldungeon.content.SaucerTerrain.breakable(t)||t==Terrain.SAUCER_REMAINS)?com.shatteredpixel.shatteredpixeldungeon.messages.Messages.get(SaucerLevel.class,"tile_"+t):super.tileName(t);}
    @Override public String tileDesc(int t){return (com.shatteredpixel.shatteredpixeldungeon.content.SaucerTerrain.breakable(t)||t==Terrain.SAUCER_REMAINS)?com.shatteredpixel.shatteredpixeldungeon.messages.Messages.get(SaucerLevel.class,"tile_"+t+"_desc"):super.tileDesc(t);}
    public static class Arena extends SaucerLevel {private boolean defeated;public boolean defeated(){return defeated;}@Override public boolean arenaFloor(){return true;}
        @Override public boolean activateTransition(Hero h,LevelTransition t){return defeated&&super.activateTransition(h,t);}
        public void victory(){if(defeated)return;defeated=true;unseal();GameScene.bossSlain();RouteGame.bossDefeated("old_commander");playLevelMusic();}
        @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("saucer_defeated",defeated);}
        @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);defeated=b.getBoolean("saucer_defeated");
            for(LevelTransition t:transitions) if("saucer.exit".equals(t.forkRoute)){
                t.destDepth=21;t.destBranch=AlienContent.REACTOR_BRANCH;t.destType=LevelTransition.Type.REGULAR_ENTRANCE;t.type=LevelTransition.Type.BRANCH_EXIT;
            }}
    }
}
