// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.levels;
import com.shatteredpixel.shatteredpixeldungeon.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.*;
import com.shatteredpixel.shatteredpixeldungeon.content.AlienContent;
import com.shatteredpixel.shatteredpixeldungeon.items.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.*;
import com.shatteredpixel.shatteredpixeldungeon.routes.RouteGame;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.noosa.audio.Music;
import com.watabou.utils.*;
import java.util.ArrayList;
import com.shatteredpixel.shatteredpixeldungeon.levels.builders.RegionalBuilder;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.RegionalRooms;
/** Four sparse cave floors and a shelf-filled arena. The center and connecting corridors are guaranteed open. */
public class AlienLevel extends Level {
    private static final int SIZE=35;
    protected boolean arena(){return false;}
    private int c(int x,int y){return x+y*width();}
    private void floor(int x,int y){map[c(x,y)]=Random.Int(7)==0?Terrain.EMPTY_DECO:Terrain.EMPTY;}
    @Override protected boolean build(){
        feeling=Feeling.NONE;setSize(SIZE,SIZE);
        int in=c(4,4),out=c(30,30);
        if(arena()){
            for(int y=2;y<SIZE-2;y++)for(int x=2;x<SIZE-2;x++)floor(x,y);
            // Rows of steel leave pedestrian aisles, but not clearance for a 5x5 body.
            for(int y=5;y<30;y+=3)for(int x=3;x<32;x++)if(x!=4&&x!=30&&!(Math.abs(x-17)<=2&&Math.abs(y-17)<=2))map[c(x,y)]=Terrain.ALIEN_SHELF;
            for(int y=15;y<=19;y++)for(int x=15;x<=19;x++)map[c(x,y)]=Terrain.EMPTY;
        }else{
            RegionalBuilder.Layout layout=RegionalGeneration.build(this,RegionalBuilder.Profile.ALIEN,Terrain.EMPTY);
            in=layout.entry;out=layout.exit;
            for(int p=0;p<length();p++)if(map[p]==Terrain.EMPTY&&Random.Int(7)==0)map[p]=Terrain.EMPTY_DECO;
            for(RegionalBuilder.Chamber room:layout.rooms){
                int y=room.y+1;for(int x=room.x+1;x<room.x+room.w-1;x+=2)
                    if(Random.Int(3)==0)RegionalGeneration.fixture(this,layout,c(x,y),Terrain.ALIEN_SHELF);
            }
            DungeonStructure.populate(this,layout);
        }
        map[in]=Terrain.ENTRANCE;map[out]=Terrain.EXIT;
        LevelTransition t=new LevelTransition(this,in,LevelTransition.Type.REGULAR_ENTRANCE);transitions.add(t);
        RouteGame.bind(this,t,Dungeon.depth==AlienContent.FIRST?AlienContent.RETURN:"alien.up."+Dungeon.depth);RouteGame.anchor(t,"entry");
        RouteGame.anchor(RouteGame.place(this,out,arena()?AlienContent.EXIT:"alien.down."+Dungeon.depth),"exit");return true;
    }
    @Override public int exit(){return arena()?c(30,30):RegionalGeneration.exit(this,c(28,28));}
    private int free(int distance){ArrayList<Integer> cells=new ArrayList<>();for(int p=0;p<length();p++)if(RegionalGeneration.ordinary(this,p)&&map[p]==Terrain.EMPTY&&getTransition(p)==null&&findMob(p)==null&&heaps.get(p)==null&&traps.get(p)==null&&distance(p,entrance())>=distance&&distance(p,exit())>=2)cells.add(p);return cells.isEmpty()?-1:Random.element(cells);}
    @Override public Mob createMob(){int n=Random.Int(10);return n<4?new AlienMobs.Rolling():n<7?new AlienMobs.Linear():n<9?new AlienMobs.Aimed():new AlienMobs.Scatter();}
    @Override protected void createMobs(){if(arena()){AlienMobs.Guardian g=new AlienMobs.Guardian();g.pos=c(17,17);mobs.add(g);}else for(int i=0;i<RegionalGeneration.population(this,6,330);i++){int p=free(5);if(p>=0){Mob m=createMob();m.pos=p;mobs.add(m);}}}
    @Override protected void createItems(){
        if(!arena()){
            for(int i=0;i<RegionalGeneration.population(this,14,330);i++){int p=free(4);if(p<0)break;Trap trap=i%14<8?new SummoningTrap():i%14<12?new AlienMobs.Spikes():new AlienMobs.GasTrap();trap.visible=i%3!=0;Level.set(p,trap.visible?Terrain.TRAP:Terrain.SECRET_TRAP,this);setTrap(trap,p);}
            for(int i=0;i<3;i++){int p=free(4);if(p>=0)Blob.seed(p,40,HydrogenSulfide.class,this);}
            for(int i=0;i<RegionalGeneration.population(this,3,330);i++){int p=free(3);if(p>=0)drop(Generator.randomUsingDefaults(),p);}
        }
        for(Item item:itemsToSpawn){int p=free(2);if(p>=0)drop(item,p);}itemsToSpawn.clear();
    }
    @Override public int mobLimit(){return 0;}
    @Override public boolean spawnMob(int n){return false;}
    @Override public Actor addRespawner(){return null;}
    @Override public int fallCell(boolean pit){return entrance();}
    @Override public String tilesTex(){return "environment/tiles_alien.png";}
    @Override public String waterTex(){return Assets.Environment.WATER_CITY;}
    @Override public void playLevelMusic(){Music.INSTANCE.play(arena()&&!((Arena)this).defeated()?"music/apd_alien_guardian_boss.ogg":"music/apd_alien_place.ogg",true);}
    @Override public String tileName(int tile){return tile==Terrain.ALIEN_SHELF?com.shatteredpixel.shatteredpixeldungeon.messages.Messages.get(AlienLevel.class,"shelf"):super.tileName(tile);}
    @Override public String tileDesc(int tile){return tile==Terrain.ALIEN_SHELF?com.shatteredpixel.shatteredpixeldungeon.messages.Messages.get(AlienLevel.class,"shelf_desc"):super.tileDesc(tile);}
    public static class Arena extends AlienLevel {
        private boolean defeated;
        public boolean defeated(){return defeated;}
        @Override protected boolean arena(){return true;}
        @Override public boolean activateTransition(com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero hero,LevelTransition t){if(!defeated)return false;return super.activateTransition(hero,t);}
        public void victory(){if(defeated)return;defeated=true;unseal();GameScene.bossSlain();RouteGame.bossDefeated(AlienContent.BOSS);}
        @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("alien_defeated",defeated);}
        @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);defeated=b.getBoolean("alien_defeated");
            for(LevelTransition t:transitions)if(AlienContent.EXIT.equals(t.forkRoute)&&t.destDepth==16&&t.destBranch==0){t.destDepth=AlienContent.FIRST;t.destBranch=AlienContent.SAUCER_BRANCH;t.destType=LevelTransition.Type.REGULAR_ENTRANCE;t.type=LevelTransition.Type.BRANCH_EXIT;}}
    }
}
