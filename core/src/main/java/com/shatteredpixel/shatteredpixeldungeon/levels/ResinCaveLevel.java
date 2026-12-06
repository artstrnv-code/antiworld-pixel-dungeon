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
import com.shatteredpixel.shatteredpixeldungeon.levels.builders.RegionalBuilder;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfLiquidFlame;
/** Six connected chambers. All six fossil cells are reachable without melting any other fossil. */
public class ResinCaveLevel extends Level {
 public boolean defeated;
 @Override public String tilesTex(){return "environment/tiles_resin_caves.png";}
 @Override public String waterTex(){return Assets.Environment.WATER_CAVES;}
 private int[] sites=new int[0];
 @Override protected boolean build(){
    feeling=Feeling.NONE;RegionalBuilder.Layout layout=RegionalGeneration.build(this,RegionalBuilder.Profile.RESIN,Terrain.EMPTY);
    sites=new int[layout.rooms.size()];for(int i=0;i<sites.length;i++){
        RegionalBuilder.Chamber room=layout.rooms.get(i);sites[i]=(room.x+1)+(room.y+1)*width();
        for(int dy=0;dy<=2;dy++)for(int dx=0;dx<=3;dx++)layout.reserveCell(sites[i]+dx+dy*width());
    }
    DungeonStructure.populate(this,layout);
    int p=layout.entry;map[p]=Terrain.ENTRANCE;transitions.add(new LevelTransition(this,p,LevelTransition.Type.BRANCH_ENTRANCE,Dungeon.depth,0,LevelTransition.Type.BRANCH_EXIT));return true;
 }
 private int mobCell(){ArrayList<Integer> cells=new ArrayList<>();for(int c=0;c<length();c++){
    if(isRegionalSpecial(c)||!passable[c]||solid[c]||getTransition(c)!=null||heaps.get(c)!=null||findMob(c)!=null||distance(c,entrance())<4||DinosaurTerrain.at(this,c)!=null)continue;
    boolean reserved=false;for(int p:sites)if(c%width()>=p%width()&&c%width()<=p%width()+3&&c/width()>=p/width()&&c/width()<=p/width()+2){reserved=true;break;}
    if(!reserved)cells.add(c);
 }return cells.isEmpty()?-1:Random.element(cells);}
 @Override protected void createMobs(){for(int i=0;i<6;i++){int p=mobCell();if(p<0)break;Mob m=i%2==0?new DinosaurMob.Tyrannosaurus():new DinosaurMob.Triceratops();m.pos=p;mobs.add(m);}if(!defeated){int c=mobCell();if(c>=0){Mob boss=new DinosaurMob.Pterodactyl();boss.pos=c;mobs.add(boss);}}}
 @Override protected void createItems(){for(int p:sites){
    // Occupied sites are moved to another free tile in the same chamber.
    int fossil=-1;for(int dy=0;dy<=2&&fossil<0;dy++)for(int dx=0;dx<=2;dx++){int c=p+dx+dy*width();if(placeSolid(c,DinosaurTerrain.Kind.FOSSIL)){fossil=c;break;}}
    if(fossil<0){for(int c=0;c<length();c++)if(placeSolid(c,DinosaurTerrain.Kind.FOSSIL)){fossil=c;break;}}
    if(fossil<0)throw new IllegalStateException("no safe fossil site");
    for(int c:new int[]{p+1,p+width(),p+width()+1})if(placeSolid(c,DinosaurTerrain.Kind.AMBER))break;
    for(int c:new int[]{p+2,p+2*width(),p+width()+2})if(DinosaurTerrain.place(this,c,DinosaurTerrain.Kind.RESIN,false))break;
    int potion=p+3+2*width();if(!passable[potion]||findMob(potion)!=null||heaps.get(potion)!=null||getTransition(potion)!=null)potion=RegionalGeneration.free(this,1);
    if(potion>=0)drop(new PotionOfLiquidFlame().quantity(2),potion).type=Heap.Type.CHEST;
 }
 for(Item item:itemsToSpawn){int c=RegionalGeneration.free(this,1);if(c>=0)drop(item,c);}itemsToSpawn.clear();
 }
 /** Fossils are meltable barriers, but no fossil is required to access another fossil. */
 private boolean placeSolid(int c,DinosaurTerrain.Kind kind){
    RegionalBuilder.Layout l=regionalStructure;
    if(l==null||!insideMap(c)||!l.open[c]||l.doors.contains(c)||l.approaches.contains(c)||l.supplyCells.contains(c)||c==l.entry||c==l.exit||solid[c])return false;
    l.open[c]=false;
    if(l.connected()&&DinosaurTerrain.place(this,c,kind,false))return true;
    l.open[c]=true;return false;
 }
 @Override public void playLevelMusic(){com.shatteredpixel.shatteredpixeldungeon.content.RegionMusic.play("dinosaur_caves",false);}
 @Override public Mob createMob(){return new DinosaurMob.Tyrannosaurus();}
 @Override public Actor addRespawner(){return null;}
 @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("pterodactyl_defeated",defeated);b.put("resin_sites",sites);}
 @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);defeated=b.getBoolean("pterodactyl_defeated");sites=b.contains("resin_sites")?b.getIntArray("resin_sites"):new int[0];}
}
