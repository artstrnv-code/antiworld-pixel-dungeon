package com.shatteredpixel.shatteredpixeldungeon.levels;

import com.shatteredpixel.shatteredpixeldungeon.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.VoidStatue;
import com.shatteredpixel.shatteredpixeldungeon.content.*;
import com.shatteredpixel.shatteredpixeldungeon.items.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.routes.RouteGame;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.tiles.VoidDecoration;
import com.watabou.noosa.Game;
import com.watabou.noosa.audio.Music;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;
import java.util.*;

/** Three playable floors and a separate junction. Portal edges are persisted as cell pairs. */
public class VoidLevel extends Level {
    {viewDistance=7;color1=0x21182f;color2=0x8e79b0;}
    private int[] portals;
    private boolean defeated;
    private int stage(){return Dungeon.depth-VoidRouteAPI.origin().start;}
    private int p(int x,int y){return x+y*width();}
    @Override public String tilesTex(){return "environment/tiles_shadow_zone.png";}
    @Override public String waterTex(){return "environment/water_shadow_zone.png";}
    @Override public void playLevelMusic(){Music.INSTANCE.play("music/apd_void.ogg",true);}
    private void entry(int cell){map[cell]=Terrain.ENTRANCE;LevelTransition t=new LevelTransition(this,cell,LevelTransition.Type.REGULAR_ENTRANCE);transitions.add(t);RouteGame.anchor(t,"entry");}
    private void exit(int cell,String id){map[cell]=Terrain.EXIT;RouteGame.place(this,cell,id);}
    private void pair(int a,int b,int i){portals[a]=b;portals[b]=a;for(int c:new int[]{a,b}){VoidDecoration t=new VoidDecoration(i);t.pos(c,this);customTiles.add(t);}}
    @Override protected boolean build(){
        feeling=Feeling.NONE;int s=stage();
        if(s<=1){
            setSize(39,39);Arrays.fill(map,Terrain.WALL);portals=new int[length()];Arrays.fill(portals,-1);
            int[][] rooms={{2,2},{22,2},{22,22},{2,22}};
            ArrayList<Integer> order=new ArrayList<>(Arrays.asList(0,1,2,3));Random.shuffle(order);
            for(int[] room:rooms){int w=Random.IntRange(11,14),h=Random.IntRange(11,14);Painter.fill(this,room[0],room[1],w,h,Terrain.EMPTY);}
            for(int i=0;i<3;i++){int[] a=rooms[order.get(i)],b=rooms[order.get(i+1)];pair(p(a[0]+8,a[1]+7),p(b[0]+2,b[1]+2),i);}
            int[] a=rooms[order.get(0)],b=rooms[order.get(3)];entry(p(a[0]+4,a[1]+4));exit(p(b[0]+5,b[1]+5),VoidRouteAPI.origin().link(s));
        }else{
            setSize(23,19);Arrays.fill(map,Terrain.WALL);portals=new int[length()];Arrays.fill(portals,-1);Painter.fill(this,1,1,21,17,Terrain.EMPTY);entry(p(11,15));
            if(s==2){Painter.fill(this,5,7,2,2,Terrain.WALL);Painter.fill(this,16,7,2,2,Terrain.WALL);exit(p(11,3),VoidRouteAPI.origin().link(2));}
            else{String[] exits=VoidRouteAPI.origin().exits;for(int i=0;i<exits.length;i++)exit(p(3+i*4,5),VoidRouteAPI.origin().exit(i));}
        }
        return true;
    }
    @Override public boolean activateTransition(com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero h,LevelTransition t){return stage()!=2||defeated?super.activateTransition(h,t):false;}
    public boolean allowRoute(LevelTransition t){return stage()!=2||defeated;}
    private int free(){ArrayList<Integer> cells=new ArrayList<>();for(int i=0;i<length();i++)if(map[i]==Terrain.EMPTY&&portals[i]<0&&findMob(i)==null&&heaps.get(i)==null&&distance(i,entrance())>3)cells.add(i);return cells.isEmpty()?-1:cells.get(Random.Int(cells.size()));}
    @Override public Mob createMob(){
        if(stage()>1)return null;
        VoidRouteAPI.Origin o=VoidRouteAPI.origin();int d=Math.min(24,o.sourceDepth+1+Random.Int(4));
        // Native region variants keep their own replacements while sharing the same spawn deck.
        if(o.alternate){if(o.sourceDepth==10)return new GnomeRegularLevel().createMob();if(o.sourceDepth==15)return new ForgeLevel().createMob();if(o.sourceDepth==20)return new ShadowZoneLevel().createMob();}
        ArrayList<Class<? extends Mob>> pool=ContentGame.mobRotation(MobSpawner.getMobRotation(d),RouteGame.floor(d,0));
        Mob m=Alpha81.replace(com.watabou.utils.Reflection.newInstance(pool.get(Random.Int(pool.size()))));
        if(o.region==1&&GehennaContent.selected()){
            if(m.getClass()==Skeleton.class&&Random.Int(2)==0)m=new BurntSkeleton();
            else if(m.getClass()==DM100.class&&Random.Int(2)==0)m=new DM50();
            else if(m.getClass()==Thief.class)m=Alpha81.replace(new AngryThief());
        }
        if(o.region==2&&DinosaurContent.selected()){
            if(m instanceof Spinner)m=new DinosaurMob.Stegosaurus();else if(m instanceof DM200)m=new DinosaurMob.Incubator();
        }
        if(o.region==3&&ContentGame.regionVariantSelected(ServerContent.ID))m=ServerMobs.variant(m);
        if(o.region==4&&ContentGame.regionVariantSelected(ShadowContent.ID))m=ShadowMobs.variant(m);
        return m;
    }
    @Override protected void createMobs(){
        if(stage()==2){Vanishing boss=new Vanishing();boss.pos=p(11,7);boss.configure(VoidRouteAPI.origin().region);mobs.add(boss);return;}
        if(stage()!=0&&stage()!=1)return;
        for(int i=0;i<10+VoidRouteAPI.origin().region;i++){int c=free();if(c<0)break;Mob m=Random.Float()<VoidRules.PETRIFY_CHANCE?new VoidStatue():HardBestiary.replace(this,createMob());if(m!=null){m.pos=c;mobs.add(m);}}
    }
    @Override protected void createItems(){
        itemsToSpawn.clear();if(stage()>1)return;
        for(int i=0;i<5;i++){int c=free();if(c<0)break;if(Random.Float()<VoidRules.PETRIFY_CHANCE){VoidStatue.Item m=new VoidStatue.Item();m.pos=c;mobs.add(m);}else drop(Generator.random(),c);}
    }
    @Override public int mobLimit(){return 0;}
    @Override public boolean spawnMob(int n){return false;}
    @Override public Actor addRespawner(){return null;}
    @Override public int fallCell(boolean pit){return entrance();}
    /** Trigger only on stepping onto an endpoint. The arrival endpoint does not retrigger. */
    public void portal(Char ch){
        if(portals==null||ch.pos<0||ch.pos>=portals.length)return;int dest=portals[ch.pos];
        if(dest>=0&&Actor.findChar(dest)==null&&(!Char.hasProp(ch,Char.Property.LARGE)||openSpace[dest])){ch.pos=dest;}
    }
    public int nextStep(Char ch,int goal){
        if(stage()>1||portals==null)return -1;
        boolean[] open=passable.clone();
        for(int i=0;i<open.length;i++){Char other=Actor.findChar(i);if(other!=null&&other!=ch&&i!=goal)open[i]=false;if(Char.hasProp(ch,Char.Property.LARGE)&&!openSpace[i])open[i]=false;}
        return VoidRules.nextStep(ch.pos,goal,width(),open,portals);
    }
    @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("void_portals",portals);b.put("void_defeated",defeated);}
    @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);portals=b.getIntArray("void_portals");defeated=b.getBoolean("void_defeated");}
    public void victory(Item stolen){
        if(defeated)return;defeated=true;com.shatteredpixel.shatteredpixeldungeon.meta.MetaGame.event("boss.vanishing");unseal();GameScene.bossSlain();
        if(stolen!=null){com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff.affect(Dungeon.hero,com.shatteredpixel.shatteredpixeldungeon.actors.buffs.VoidReturn.class).item=stolen;}
        Dungeon.hero.interrupt();
    }
    private boolean transporting;
    /** Called after the final animation, or when a finished arena is reloaded. */
    public void transportAfterVictory(){
        if(!defeated||stage()!=2||transporting)return;transporting=true;
        Game.runOnRenderThread(()->{
            if(Dungeon.level!=this||!Dungeon.hero.isAlive())return;
            for(LevelTransition t:transitions)if(VoidRouteAPI.origin().link(2).equals(t.forkRoute)){
                // The arena is finished; the transition needs no extra player action.
                Dungeon.hero.pos=t.cell();Dungeon.hero.sprite.place(t.cell());RouteGame.activate(Dungeon.hero,t);break;
            }
        });
    }
    public String routeName(LevelTransition t){
        if(stage()!=3||t.forkRoute==null)return null;VoidRouteAPI.Origin o=VoidRouteAPI.origin();
        for(int i=0;i<o.exits.length;i++)if(o.exit(i).equals(t.forkRoute))return Messages.get(VoidLevel.class,o.exits[i].equals("halls.25")?"destination_yog":"destination_"+o.exits[i].split("\\.")[0]);return null;
    }
    @Override public String tileName(int tile){return stage()==3&&tile==Terrain.EXIT?Messages.get(VoidLevel.class,"junction_exit"):super.tileName(tile);}
}
