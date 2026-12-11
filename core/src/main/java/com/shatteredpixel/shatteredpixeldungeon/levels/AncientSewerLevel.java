package com.shatteredpixel.shatteredpixeldungeon.levels;
import com.shatteredpixel.shatteredpixeldungeon.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.*;
import com.shatteredpixel.shatteredpixeldungeon.content.AncientContent;
import com.shatteredpixel.shatteredpixeldungeon.difficulty.DifficultyAPI;
import com.shatteredpixel.shatteredpixeldungeon.items.*;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Food;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfStrength;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfUpgrade;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.routes.RouteGame;
import com.watabou.utils.*;
import java.util.ArrayList;
/** The original sewer tile sheet supplies native walls, stairs and water stitching. */
public class AncientSewerLevel extends Level {
    protected AncientSewerLayout layout;
    public final CeilingAPI ceiling=new CeilingAPI();
    {color1=0x30403d;color2=0x9ba28b;}
    protected boolean arena(){return false;}
    @Override public String tilesTex(){return "environment/tiles_ancient_sewers.png";}
    @Override public String waterTex(){return Assets.Environment.WATER_SEWERS;}
    @Override public void playLevelMusic(){com.watabou.noosa.audio.Music.INSTANCE.play(locked?Assets.Music.SEWERS_BOSS:Assets.Music.SEWERS_TENSE,true);}
    @Override protected boolean build(){
        layout=AncientSewerLayout.make(Random.Long(),arena());setSize(layout.width,layout.height);
        int[] convert={Terrain.WALL,Terrain.EMPTY,Terrain.ANCIENT_BANK_H,Terrain.ANCIENT_BANK_V,Terrain.ANCIENT_WALKWAY,Terrain.STASIS_WATER,Terrain.STASIS_WATER_WILD,Terrain.STASIS_SLUDGE,Terrain.STASIS_SLUDGE_WILD};
        for(int c=0;c<length();c++)map[c]=convert[layout.cells[c]];
        map[layout.entry]=Terrain.ENTRANCE;map[layout.exit]=Terrain.EXIT;
        LevelTransition in=new LevelTransition(this,layout.entry,LevelTransition.Type.REGULAR_ENTRANCE);transitions.add(in);
        RouteGame.anchor(RouteGame.bind(this,in,Dungeon.depth==AncientContent.FIRST?AncientContent.RETURN:AncientContent.up(Dungeon.depth)),"entry");
        {LevelTransition out=new LevelTransition(this,layout.exit,LevelTransition.Type.REGULAR_EXIT);transitions.add(out);RouteGame.anchor(RouteGame.bind(this,out,AncientContent.down(Dungeon.depth)),"exit");}
        return true;
    }
    protected ArrayList<Integer> free(boolean far){
        ArrayList<Integer> list=new ArrayList<>();for(int c=0;c<length();c++)if(map[c]==Terrain.EMPTY&&findMob(c)==null&&heaps.get(c)==null&&!ceiling.contains(c)&&(!far||distance(c,entrance())>6))list.add(c);return list;
    }
    @Override public Mob createMob(){switch(Random.Int(4)){case 0:return new AncientMobs.FloorRat();case 1:return new Swarm();case 2:return new AncientMobs.InvertedFly();default:return new AncientMobs.FloorSlime();}}
    @Override public int mobLimit(){return arena()?0:DifficultyAPI.count(12);}
    @Override protected void createMobs(){
        ArrayList<Integer> list=free(true);Random.shuffle(list);
        for(int i=0;i<mobLimit()&&!list.isEmpty();i++){Mob m=createMob();m.maxLvl=Math.max(m.maxLvl,17);m.pos=list.remove(list.size()-1);mobs.add(m);}
        for(int i=0;i<6&&!list.isEmpty();i++)ceiling.add(list.remove(list.size()-1),i%2==0?CeilingAPI.RAT:CeilingAPI.SLIME);
    }
    @Override protected void createItems(){
        ArrayList<Item> stock=new ArrayList<>(itemsToSpawn);itemsToSpawn.clear();
        stock.add(new Food());if(Dungeon.depth==11||Dungeon.depth==13)stock.add(new PotionOfStrength());
        if(Dungeon.depth!=14&&!Dungeon.isChallenged(Challenges.NO_SCROLLS))stock.add(new ScrollOfUpgrade());
        for(int i=0;i<5;i++)stock.add(Generator.random());
        ArrayList<Integer> list=free(false);Random.shuffle(list);
        for(Item item:stock)if(item!=null&&!list.isEmpty())drop(item,list.remove(list.size()-1));
    }
    @Override public void occupyCell(Char ch){
        if(ch==Dungeon.hero)ceiling.trigger(this,ch.pos);
        super.occupyCell(ch);
        if(ch==Dungeon.hero&&ch.isAlive()&&!ch.flying&&map[ch.pos]==Terrain.ANCIENT_SLUDGE)Buff.affect(ch,BonusBuffs.CausticSlime.class).refresh();
    }
    @Override public int fallCell(boolean pit){return entrance();}
    @Override public String tileName(int tile){if(TemporalStasisAPI.dormant(tile)||tile==Terrain.ANCIENT_SLUDGE)return Messages.get(AncientSewerLevel.class,"liquid_"+tile);return super.tileName(tile);}
    @Override public String tileDesc(int tile){if(TemporalStasisAPI.dormant(tile)||tile==Terrain.ANCIENT_SLUDGE)return Messages.get(AncientSewerLevel.class,"liquid_desc_"+tile);return super.tileDesc(tile);}
    @Override public void storeInBundle(Bundle b){super.storeInBundle(b);ceiling.store(b);}
    @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);ceiling.restore(b);}
}
