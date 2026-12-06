// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.levels;
import com.shatteredpixel.shatteredpixeldungeon.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.*;
import com.shatteredpixel.shatteredpixeldungeon.content.*;
import com.shatteredpixel.shatteredpixeldungeon.items.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.routes.RouteGame;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.noosa.audio.Music;
import com.watabou.utils.*;
import com.watabou.utils.Random;
import java.util.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.builders.RegionalBuilder;
import com.shatteredpixel.shatteredpixeldungeon.levels.builders.ReactorBuilder;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.RegionalRooms;
/** Four abandoned machine halls and one collider chamber. */
public class ReactorLevel extends Level {
    private static final int SIZE=35;
    private final Set<Integer> moved=new HashSet<>();
    public boolean arenaFloor(){return false;}
    protected int cell(int x,int y){return x+y*width();}
    @Override protected boolean build(){
        feeling=Feeling.NONE;setSize(SIZE,SIZE);
        int in=cell(2,32),out=cell(32,2);
        if(arenaFloor()){
            for(int y=2;y<33;y++)for(int x=2;x<33;x++)map[cell(x,y)]=Terrain.EMPTY;
        }else{
            RegionalBuilder.Layout layout=RegionalGeneration.paint(this,com.shatteredpixel.shatteredpixeldungeon.levels.builders.DungeonStructureBuilder.reactor(Random::Int),Terrain.EMPTY);
            in=layout.entry;out=layout.exit;
            // Puddles, not impassable barriers; the central corridors always connect both stairs.
            for(int i=0;i<42;i++){
                int p=cell(Random.IntRange(3,width()-4),Random.IntRange(3,height()-4));int t=Terrain.ELECTROMEN+Random.Int(3);
                for(int q:AlienGeometry.square(p,Random.Int(2),width(),height()))if(map[q]==Terrain.EMPTY&&distance(q,in)>3&&distance(q,out)>3)map[q]=t;
            }
            for(int i=0;i<24;i++){int p=Random.Int(length());if(map[p]==Terrain.EMPTY)map[p]=Terrain.ENERGY_REMAINS;}
            DungeonStructure.populate(this,layout);
        }
        map[in]=Terrain.ENTRANCE;map[out]=Terrain.EXIT;
        int logical=Dungeon.depth+10;
        LevelTransition t=new LevelTransition(this,in,LevelTransition.Type.REGULAR_ENTRANCE);transitions.add(t);
        RouteGame.anchor(RouteGame.bind(this,t,"alien.up."+logical),"entry");
        RouteGame.anchor(RouteGame.place(this,out,arenaFloor()?"reactor.exit":"alien.down."+logical),"exit");return true;
    }
    @Override public int exit(){return arenaFloor()?cell(32,2):RegionalGeneration.exit(this,cell(32,2));}
    private int free(){ArrayList<Integer> cells=new ArrayList<>();for(int p=0;p<length();p++)if(RegionalGeneration.ordinary(this,p)&&map[p]==Terrain.EMPTY&&findMob(p)==null&&heaps.get(p)==null&&getTransition(p)==null&&distance(p,entrance())>4)cells.add(p);return cells.isEmpty()?-1:Random.element(cells);}
    @Override public Mob createMob(){switch(Random.Int(5)){case 0:return new ReactorMobs.ThirdArm();case 1:return new ReactorMobs.Atomic();case 2:return new ReactorMobs.Cleaner();case 3:return new ReactorMobs.Temporal();default:return new ReactorMobs.SlimedSkeleton();}}
    @Override protected void createMobs(){if(arenaFloor()){if(((Arena)this).defeated()||!((Arena)this).parts().isEmpty())return;Mob boss=new ReactorMobs.Survivor();boss.pos=cell(17,9);mobs.add(boss);}else{for(int i=0;i<RegionalGeneration.population(this,9,500);i++){int p=free();if(p<0)break;Mob m=i==0?new ReactorMobs.Atomic():i==1?new ReactorMobs.Cleaner():createMob();m.pos=p;mobs.add(m);}}}
    @Override protected void createItems(){if(!arenaFloor())for(int i=0;i<5;i++){int p=free();if(p>=0)drop(Generator.randomUsingDefaults(),p);}for(Item item:itemsToSpawn){int p=free();if(p>=0)drop(item,p);}itemsToSpawn.clear();}
    @Override public int mobLimit(){return 0;} @Override public boolean spawnMob(int n){return false;} @Override public Actor addRespawner(){return null;}
    @Override public int fallCell(boolean pit){return entrance();}
    @Override public String tilesTex(){return "environment/tiles_reactor.png";} @Override public String waterTex(){return Assets.Environment.WATER_CITY;}
    @Override public void playLevelMusic(){Music.INSTANCE.play(arenaFloor()?"music/apd_old_commander_boss.ogg":"music/apd_flying_saucer.ogg",true);}
    @Override public String tileName(int t){return t>=Terrain.ELECTROMEN&&t<=Terrain.ENERGY_REMAINS?com.shatteredpixel.shatteredpixeldungeon.messages.Messages.get(ReactorLevel.class,"tile_"+t):super.tileName(t);}
    @Override public String tileDesc(int t){return t>=Terrain.ELECTROMEN&&t<=Terrain.ENERGY_REMAINS?com.shatteredpixel.shatteredpixeldungeon.messages.Messages.get(ReactorLevel.class,"tile_"+t+"_desc"):super.tileDesc(t);}
    public void markMoved(int id){moved.add(id);}
    public void nextTurn(){ReactorLiquids.pull(this,moved);moved.clear();}
    @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("reactor_moved",moved.stream().mapToInt(Integer::intValue).toArray());}
    @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);moved.clear();if(b.contains("reactor_moved"))for(int id:b.getIntArray("reactor_moved"))moved.add(id);}
    public static class Arena extends ReactorLevel {
        public static final int TOTAL_HP=2400;
        private int stage;private boolean defeated,endingDone;private int seconds=7;
        @Override public boolean arenaFloor(){return true;}
        public int stage(){return stage;}public boolean defeated(){return defeated;}public boolean endingDone(){return endingDone;}
        public int seconds(){return seconds;} public void rollTime(){if(!defeated)seconds=Random.IntRange(2,20);else if(!endingDone)seconds=Math.max(1,seconds-2);}
        public ArrayList<ReactorMobs.Survivor> parts(){ArrayList<ReactorMobs.Survivor> result=new ArrayList<>();for(Mob m:mobs)if(m instanceof ReactorMobs.Survivor&&m.isAlive())result.add((ReactorMobs.Survivor)m);result.sort(java.util.Comparator.comparingInt(Actor::id));return result;}
        public int totalHealth(){int n=0;for(ReactorMobs.Survivor m:parts())n+=m.HP;return n;}
        public int totalMax(){return TOTAL_HP;}
        @Override public boolean activateTransition(Hero h,LevelTransition t){return defeated&&endingDone&&super.activateTransition(h,t);}
        private boolean splitCell(int p){
            int[] footprint=AlienGeometry.square(p,1,width(),height());if(footprint.length!=9)return false;
            for(int q:footprint)if(!HardBestiary.free(this,q,true)||q==Dungeon.hero.pos)return false;
            return true;
        }
        public void balanceParts(){
            if(defeated||stage>=2)return;ArrayList<ReactorMobs.Survivor> current=parts();int hp=totalHealth();if(current.isEmpty())return;
            int threshold=stage==0?TOTAL_HP/2:TOTAL_HP/4;
            if(hp<=threshold){
                ArrayList<Integer> available=new ArrayList<>();for(int p=0;p<length();p++)if(splitCell(p))available.add(p);
                if(available.size()<current.size())return;
                ArrayList<Integer> sites=new ArrayList<>();
                for(ReactorMobs.Survivor m:new ArrayList<>(current)){
                    if(available.isEmpty())return;
                    int best=available.get(0);for(int p:available)if(distance(p,m.pos)<distance(best,m.pos))best=p;
                    final int placed=best;available.removeIf(p->distance(p,placed)<=2);sites.add(best);
                }
                for(int site:sites){ReactorMobs.Survivor child=new ReactorMobs.Survivor();child.HP=1;child.HT=Math.max(1,threshold/(current.size()*2));child.EXP=0;HardBestiary.add(this,child,site,true);
                }
                stage++;current=parts();
            }
            // Before the second split, pool damage is evenly distributed. After it each part is independent.
            int cap=stage==0?TOTAL_HP:stage==1?TOTAL_HP/2:TOTAL_HP/4;
            for(int i=0;i<current.size();i++){ReactorMobs.Survivor m=current.get(i);m.HT=Math.max(1,cap/current.size());m.HP=Math.max(1,hp/current.size()+(i<hp%current.size()?1:0));if(stage>0)m.EXP=stage==2?(i==0?9:8):0;}
        }
        public void victory(){if(defeated||!parts().isEmpty())return;defeated=true;seconds=20;unseal();GameScene.bossSlain();RouteGame.bossDefeated("last_survivor");ReactorTime.beginFinal(this);}
        public void markEndingDone(){endingDone=true;seconds=7;}
        public void retryEnding(){endingDone=false;seconds=1;}
        @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("reactor_stage",stage);b.put("reactor_defeated",defeated);b.put("reactor_ending",endingDone);b.put("reactor_seconds",seconds);}
        @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);stage=b.getInt("reactor_stage");defeated=b.getBoolean("reactor_defeated");endingDone=b.getBoolean("reactor_ending");seconds=endingDone?7:b.contains("reactor_seconds")?Math.max(1,b.getInt("reactor_seconds")):7;}
    }
}
