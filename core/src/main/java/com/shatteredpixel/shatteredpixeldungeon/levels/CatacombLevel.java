package com.shatteredpixel.shatteredpixeldungeon.levels;

import com.shatteredpixel.shatteredpixeldungeon.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.content.CatacombContent;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfStrength;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfUpgrade;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.*;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.routes.RouteGame;
import com.watabou.noosa.audio.Music;
import com.watabou.utils.Random;
import java.util.ArrayList;

/** Empty, dark, resource-limited labyrinth. Native traps, no spawning traps. */
public class CatacombLevel extends Level {
    {viewDistance=2;color1=0x394246;color2=0x767c78;}
    private CatacombLayout layout;
    @Override public String tilesTex(){return "environment/tiles_barber_catacombs.png";}
    @Override public String waterTex(){return Assets.Environment.WATER_SEWERS;}
    @Override public void playLevelMusic(){Music.INSTANCE.stop();}
    @Override public Mob createMob(){return null;}
    @Override public int mobLimit(){return 0;}
    @Override public boolean spawnMob(int disLimit){return false;}
    @Override public Actor addRespawner(){return null;}
    @Override protected void createMobs(){}
    protected void stairs(int entry,int exit){
        map[entry]=Terrain.ENTRANCE;
        LevelTransition a=new LevelTransition(this,entry,LevelTransition.Type.REGULAR_ENTRANCE);transitions.add(a);
        RouteGame.anchor(RouteGame.bind(this,a,Dungeon.depth==21?CatacombContent.RETURN:CatacombContent.up(Dungeon.depth)),"entry");
        if(exit>=0){map[exit]=Terrain.EXIT;LevelTransition b=new LevelTransition(this,exit,LevelTransition.Type.REGULAR_EXIT);transitions.add(b);RouteGame.anchor(RouteGame.bind(this,b,CatacombContent.down(Dungeon.depth)),"exit");}
    }
    @Override protected boolean build(){
        feeling=Feeling.NONE;layout=new CatacombLayout(Random.Long());setSize(CatacombLayout.SIZE,CatacombLayout.SIZE);
        int[] terrain={Terrain.WALL,Terrain.EMPTY,Terrain.BARRICADE,Terrain.CATACOMB_CRACKED,Terrain.EMPTY_DECO};
        for(int p=0;p<length();p++)map[p]=terrain[layout.tiles[p]];
        for(int p=width();p<length()-width();p++)if(insideMap(p)&&map[p]==Terrain.WALL&&(map[p+width()]==Terrain.EMPTY||map[p+width()]==Terrain.EMPTY_DECO)&&Random.Int(4)==0)map[p]=Terrain.WALL_DECO;
        for(int p:layout.traps){Trap t=trap();boolean visible=Random.Int(3)==0||!t.canBeHidden;map[p]=visible?Terrain.TRAP:Terrain.SECRET_TRAP;setTrap(t,p);if(visible)t.reveal();else t.hide();}
        stairs(layout.entry,layout.exit);return true;
    }
    private Trap trap(){switch(Random.Int(8)){case 0:return new BurningTrap();case 1:return new ChillingTrap();case 2:return new GrippingTrap();case 3:return new ExplosiveTrap();case 4:return new PoisonDartTrap();case 5:return new ShockingTrap();case 6:return new WeakeningTrap();default:return new OozeTrap();}}
    @Override protected void createItems(){int i=0;for(Item item:new ArrayList<>(itemsToSpawn))if(item instanceof PotionOfStrength||item instanceof ScrollOfUpgrade){if(i<layout.loot.size())drop(item,layout.loot.get(i++));}itemsToSpawn.clear();}
    @Override public int fallCell(boolean pitRoom){return entrance();}
    @Override public String tileName(int tile){return tile==Terrain.CATACOMB_CRACKED?Messages.get(CatacombLevel.class,"cracked_name"):super.tileName(tile);}
    @Override public String tileDesc(int tile){return tile==Terrain.CATACOMB_CRACKED?Messages.get(CatacombLevel.class,"cracked_desc"):super.tileDesc(tile);}
}
