// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.levels.rooms;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HereticAPI;
import com.shatteredpixel.shatteredpixeldungeon.content.GuardianRewards;
import com.shatteredpixel.shatteredpixeldungeon.items.*;
import com.shatteredpixel.shatteredpixeldungeon.items.food.*;
import com.shatteredpixel.shatteredpixeldungeon.items.keys.IronKey;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.*;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.Bomb;
import com.shatteredpixel.shatteredpixeldungeon.levels.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.SpecialRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.*;
import com.shatteredpixel.shatteredpixeldungeon.plants.*;
import com.watabou.utils.Bundle;
import com.watabou.utils.Point;
import com.watabou.utils.Random;
import java.util.ArrayList;

/** Region-specific optional rooms, implemented using the native SpecialRoom contract.
 * A single serialized kind identifies the template. Helpers never use absolute map coordinates. */
public class RegionalRoom extends SpecialRoom {
    public enum Kind {
        CRYSTAL_DEPOSIT, MINER_STORAGE, COLLAPSE, GOLD_VEIN, CANTEEN,
        TORTURE, CELLS, CONFISCATED, EXECUTION, GUARD_POST,
        SLAUGHTER, INCUBATION, GRAVEYARD, NEST, OVERGROWN, WATERHOLE,
        GOLD_SMITHS, ARMORY, SMELTER, REJECTS, TREASURY, TEST_RANGE,
        CONTAINMENT, CHEMISTRY, BOTANY, ENERGY_LAB, EARTH_SPECIMENS, FAILED_EXPERIMENT, WAND_LAB,
        RESERVED_VAULT;
        public boolean rare(){return this==SLAUGHTER||this==TREASURY;}
    }
    private Kind kind=Kind.MINER_STORAGE;
    public RegionalRoom(){} public RegionalRoom(Kind k){kind=k;}
    public Kind kind(){return kind;}
    @Override public int minWidth(){return 9;} @Override public int minHeight(){return 9;}
    @Override public int maxWidth(){return 11;} @Override public int maxHeight(){return 11;}
    @Override public boolean canPlaceWater(Point p){return false;}
    @Override public boolean canPlaceGrass(Point p){return false;}
    @Override public boolean canPlaceTrap(Point p){return false;}
    @Override public boolean canPlaceCharacter(Point p,Level l){return false;}
    @Override public boolean canPlaceItem(Point p,Level l){return false;}
    @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("regional_kind",kind);}
    @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);if(b.contains("regional_kind"))kind=b.getEnum("regional_kind",Kind.class);}
    private boolean horizontal(){return entrance().x==left||entrance().x==right;}
    private int depthSize(){return horizontal()?right-left:bottom-top;}
    private int acrossSize(){return horizontal()?bottom-top:right-left;}
    private int cell(Level l,int d,int a){
        Door e=entrance();int x,y;
        if(e.x==left){x=left+d;y=top+a;}else if(e.x==right){x=right-d;y=top+a;}
        else if(e.y==top){x=left+a;y=top+d;}else{x=left+a;y=bottom-d;}
        return x+y*l.width();
    }
    private int doorAcross(){return horizontal()?entrance().y-top:entrance().x-left;}
    private boolean reserved(int d,int a){return d==1||a==doorAcross()||a==acrossSize()/2;}
    private boolean vacant(Level l,int c){return (l.map[c]==Terrain.EMPTY_SP||l.map[c]==Terrain.EMPTY||l.map[c]==Terrain.EMPTY_DECO||l.map[c]==Terrain.GRASS||l.map[c]==Terrain.WATER)&&l.heaps.get(c)==null&&l.findMob(c)==null&&l.traps.get(c)==null&&l.plants.get(c)==null;}
    private int free(Level l,boolean furniture){ArrayList<Integer> cells=new ArrayList<>();for(int d=1;d<depthSize();d++)for(int a=1;a<acrossSize();a++)if((!furniture||!reserved(d,a))&&vacant(l,cell(l,d,a)))cells.add(cell(l,d,a));return cells.isEmpty()?-1:Random.element(cells);}
    private void tile(Level l,int t,int count){for(int i=0;i<count;i++){int c=free(l,true);if(c<0)return;l.map[c]=t;}}
    private void loot(Level l,Item item,Heap.Type type){int c=free(l,false);if(c<0||item==null)return;l.drop(item,c).type=type;}
    private void item(Level l,Item item){loot(l,item,Heap.Type.HEAP);}
    private void randomLoot(Level l,Generator.Category type,int n){for(int i=0;i<n;i++)item(l,Generator.randomUsingDefaults(type));}
    private void mobAt(Level l,Mob m,int c){if(c>=0&&vacant(l,c)){m.pos=c;l.mobs.add(m);}}
    private void mob(Level l,Mob m){mobAt(l,m,free(l,true));}
    private void trap(Level l,Trap t){int c=free(l,true);if(c>=0){l.map[c]=Terrain.TRAP;l.setTrap(t.reveal(),c);}}
    private void plant(Level l,Plant.Seed seed){int c=free(l,true);if(c>=0&&!Dungeon.isChallenged(Challenges.NO_HERBALISM)){l.map[c]=Terrain.GRASS;l.plants.put(c,seed.couch(c,l));}}
    private void rows(Level l,boolean smith){for(int d=2;d<depthSize();d+=2)for(int a=1;a<acrossSize();a+=2)if(!reserved(d,a))mobAt(l,smith?new ForgeMobs.Smith():new DinosaurMob.Egg(),cell(l,d,a));}
    @Override public void paint(Level l){
        if(kind==Kind.RESERVED_VAULT)return;
        Painter.fill(l,this,Terrain.WALL);Painter.fill(l,this,1,Terrain.EMPTY_SP);entrance().set(Door.Type.REGULAR);
        switch(kind){
            case CRYSTAL_DEPOSIT:
                tile(l,Terrain.MINE_CRYSTAL,18);item(l,new Bomb());item(l,new Pickaxe());break;
            case MINER_STORAGE:
                item(l,new Pickaxe());item(l,new DarkGold().quantity(5));item(l,new Gold(70));randomLoot(l,Generator.Category.ARMOR,1);break;
            case COLLAPSE:
                tile(l,Terrain.MINE_BOULDER,12);loot(l,Generator.randomUsingDefaults(),Heap.Type.REMAINS);item(l,new Bomb());break;
            case GOLD_VEIN:
                for(int d=3;d<depthSize();d++)for(int a=1;a<acrossSize();a++)if(!reserved(d,a)&&Random.Int(3)!=0)l.map[cell(l,d,a)]=Terrain.MINE_CRYSTAL;
                int goldCell=cell(l,depthSize()-1,acrossSize()/2);
                l.drop(new Gold(Random.IntRange(160,260)),goldCell);item(l,new DarkGold().quantity(4));item(l,new Bomb());break;
            case CANTEEN:
                tile(l,Terrain.STATUE_SP,4);for(int i=0;i<3;i++)item(l,new SmallRation());break;
            case TORTURE:
                for(int i=0;i<4;i++)trap(l,new GrippingTrap());tile(l,Terrain.EMBERS,5);loot(l,new Gold(30),Heap.Type.IRON_MAIDEN);loot(l,Generator.randomUsingDefaults(),Heap.Type.SKELETON);break;
            case CELLS:
                // Separate cells share an open central aisle. Each has its own door.
                int middle=acrossSize()/2;
                for(int d=2;d<depthSize();d++)for(int a=1;a<acrossSize();a++){
                    if(a==middle-1||a==middle+1)l.map[cell(l,d,a)]=d%3==2?Terrain.DOOR:Terrain.WALL;
                    else if(d%3==1&&a!=middle)l.map[cell(l,d,a)]=Terrain.WALL;
                }
                mob(l,new Skeleton());mob(l,new AngryThief());loot(l,new Gold(50),Heap.Type.REMAINS);break;
            case CONFISCATED:
                randomLoot(l,Generator.Category.WEAPON,2);randomLoot(l,Generator.Category.MISSILE,2);randomLoot(l,Generator.Category.ARMOR,1);tile(l,Terrain.STATUE,3);break;
            case EXECUTION:
                for(int i=0;i<5;i++)trap(l,new BurningTrap());tile(l,Terrain.EMBERS,6);for(int i=0;i<3;i++)loot(l,new Gold(25),Heap.Type.SKELETON);break;
            case GUARD_POST:
                for(int i=0;i<3;i++)mob(l,new Guard());for(int i=0;i<2;i++)loot(l,Generator.randomUsingDefaults(),Heap.Type.CHEST);break;
            case SLAUGHTER:
                for(int i=0,n=Random.IntRange(8,15);i<n;i++)item(l,new MysteryMeat());tile(l,Terrain.EMPTY_DECO,4);break;
            case INCUBATION:rows(l,false);break;
            case GRAVEYARD:
                for(int i=0;i<6;i++)loot(l,i%2==0?new Gold(30):Generator.randomUsingDefaults(),Heap.Type.SKELETON);break;
            case NEST:
                for(int i=0;i<5;i++)mob(l,new DinosaurMob.FreshEgg());mob(l,new DinosaurMob.Triceratops());mob(l,new DinosaurMob.Tyrannosaurus());break;
            case OVERGROWN:
                tile(l,Terrain.HIGH_GRASS,12);for(int i=0;i<4;i++)randomLoot(l,Generator.Category.SEED,1);plant(l,new Sungrass.Seed());plant(l,new Earthroot.Seed());break;
            case WATERHOLE:
                for(int d=3;d<depthSize()-1;d++)for(int a=2;a<acrossSize()-1;a++)l.map[cell(l,d,a)]=Terrain.WATER;
                mob(l,new DinosaurMob.Stegosaurus());mob(l,new DinosaurMob.Triceratops());break;
            case GOLD_SMITHS:rows(l,true);break;
            case ARMORY:
                randomLoot(l,Generator.Category.WEAPON,2);randomLoot(l,Generator.Category.ARMOR,2);tile(l,Terrain.STATUE,3);break;
            case SMELTER:
                for(int d=2;d<depthSize();d++)for(int a=1;a<acrossSize();a++)if(!reserved(d,a)&&d%2==0)l.map[cell(l,d,a)]=Terrain.MAGMA;
                item(l,new Gold(80));mob(l,new ForgeMobs.Melting());break;
            case REJECTS:
                for(int i=0;i<3;i++){Item it=Generator.randomUsingDefaults(i==2?Generator.Category.ARMOR:Generator.Category.WEAPON);if(it!=null){it.level(-1);it.setCursed(true);item(l,it);}}break;
            case TREASURY:
                for(int i=0;i<4;i++)loot(l,new Gold(Random.IntRange(100,160)),Heap.Type.CHEST);break;
            case TEST_RANGE:
                for(int i=0;i<4;i++)trap(l,new PoisonDartTrap());mob(l,new ForgeMobs.Machine());randomLoot(l,Generator.Category.MISSILE,2);break;
            case CONTAINMENT:
                // Isolated specimen cell behind a locked door. The ordinary rat is not replaced by a droid.
                int far=depthSize()-2;
                for(int d=far-1;d<=far+1;d++)for(int a=1;a<=3;a++)l.map[cell(l,d,a)]=(d==far&&a==2)?Terrain.EMPTY_SP:Terrain.WALL;
                l.map[cell(l,far-1,2)]=Terrain.LOCKED_DOOR;mobAt(l,new Rat(),cell(l,far,2));l.addItemToSpawn(new IronKey(Dungeon.depth));break;
            case CHEMISTRY:
                tile(l,Terrain.ALCHEMY,1);randomLoot(l,Generator.Category.POTION,4);tile(l,Terrain.BOOKSHELF,2);break;
            case BOTANY:
                plant(l,new SaucerPlants.Cosmo.Seed());plant(l,new SaucerPlants.Light.Seed());
                if(GuardianRewards.opened(GuardianRewards.THISTLE))plant(l,new Thistle.Seed());
                if(GuardianRewards.opened(GuardianRewards.SPORES))plant(l,new LargeSpores.Seed());
                randomLoot(l,Generator.Category.SEED,3);tile(l,Terrain.GRASS,8);break;
            case ENERGY_LAB:
                tile(l,l instanceof ReactorLevel?Terrain.ENERGY_REMAINS:Terrain.REGION_DECO,6);item(l,new EnergyCrystal());item(l,new EnergyCrystal());break;
            case EARTH_SPECIMENS:
                mob(l,new Rat());mob(l,new Skeleton());loot(l,new Gold(45),Heap.Type.SKELETON);randomLoot(l,Generator.Category.FOOD,1);break;
            case FAILED_EXPERIMENT:
                int gas=free(l,true);if(gas>=0)Blob.seed(gas,70,ToxicGas.class,l);gas=free(l,true);if(gas>=0)Blob.seed(gas,50,ConfusionGas.class,l);trap(l,new ToxicTrap());randomLoot(l,Generator.Category.POTION,2);break;
            case WAND_LAB:
                randomLoot(l,Generator.Category.WAND,2);tile(l,Terrain.BOOKSHELF,4);item(l,new EnergyCrystal());break;
            default:break;
        }
    }
}
