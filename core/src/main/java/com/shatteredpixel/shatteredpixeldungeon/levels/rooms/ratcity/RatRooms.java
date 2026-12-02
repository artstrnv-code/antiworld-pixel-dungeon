// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.levels.rooms.ratcity;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.*;
import com.shatteredpixel.shatteredpixeldungeon.items.*;
import com.shatteredpixel.shatteredpixeldungeon.items.food.SmallRation;
import com.shatteredpixel.shatteredpixeldungeon.items.keys.IronKey;
import com.shatteredpixel.shatteredpixeldungeon.levels.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.secret.*;
import com.watabou.utils.Point;
import com.watabou.utils.Random;
import java.util.ArrayList;

/** City variants retain SPD's locked/hidden doors and use real levelgen heaps and mobs. */
public final class RatRooms {
    private RatRooms(){}
    private static void house(Level l, Room r){Painter.fill(l,r,Terrain.WALL);Painter.fill(l,r,1,Terrain.EMPTY_SP);}
    private static int free(Level l, Room r){
        ArrayList<Integer> cells=new ArrayList<>();
        for(int y=r.top+1;y<r.bottom;y++)for(int x=r.left+1;x<r.right;x++){
            int c=x+y*l.width();
            if((l.map[c]==Terrain.EMPTY_SP||l.map[c]==Terrain.EMPTY)&&l.heaps.get(c)==null&&l.findMob(c)==null)cells.add(c);
        }
        return cells.isEmpty()?-1:Random.element(cells);
    }
    private static void loot(Level l,Room r,Item item,boolean chest){int c=free(l,r);if(c>=0&&item!=null){Heap h=l.drop(item,c);if(chest)h.type=Heap.Type.CHEST;}}
    private static void guard(Level l,Room r,Mob m){int c=free(l,r);if(c>=0){m.pos=c;m.maxLvl=12;l.mobs.add(m);}}
    private static void lock(Level l,SpecialRoom r){r.entrance().set(Room.Door.Type.LOCKED);l.addItemToSpawn(new IronKey(Dungeon.depth));}
    private static void hidden(SecretRoom r){r.entrance().set(Room.Door.Type.HIDDEN);}
    public static class Warehouse extends SpecialRoom {
        @Override public void paint(Level l){house(l,this);loot(l,this,new SmallRation(),true);loot(l,this,new Gold(60),true);lock(l,this);}
    }
    public static class Armory extends ArmoryRoom {
        @Override public void paint(Level l){super.paint(l);guard(l,this,new RatArcher());guard(l,this,new RatArcher());}
    }
    public static class Lab extends LaboratoryRoom {
        @Override public void paint(Level l){super.paint(l);guard(l,this,new RatMage());guard(l,this,new RatMage());}
    }
    public static class BridgeCache extends SpecialRoom {
        @Override public int minWidth(){return 7;} @Override public int minHeight(){return 7;}
        @Override public void paint(Level l){
            house(l,this); Point e=entrance();int cx=(left+right)/2,cy=(top+bottom)/2;
            if(e.x==left||e.x==right){Painter.fill(l,cx,top+1,1,height()-2,Terrain.CHASM);Painter.set(l,cx,cy,Terrain.EMPTY_SP);}
            else {Painter.fill(l,left+1,cy,width()-2,1,Terrain.CHASM);Painter.set(l,cx,cy,Terrain.EMPTY_SP);}
            Point far=new Point(e.x==left?right-1:e.x==right?left+1:cx,e.y==top?bottom-1:e.y==bottom?top+1:cy);
            Item prize=Generator.randomUsingDefaults();if(prize!=null)l.drop(prize,l.pointToCell(far)).type=Heap.Type.CHEST;
            entrance().set(Room.Door.Type.REGULAR);
        }
    }
    public static class Treasury extends SpecialRoom {
        @Override public void paint(Level l){house(l,this);loot(l,this,new Gold(90),true);loot(l,this,Generator.random(),true);guard(l,this,new RatArcher());guard(l,this,new Albino());lock(l,this);}
    }
    public static class Nest extends SpecialRoom {
        @Override public int minWidth(){return 6;} @Override public int minHeight(){return 6;}
        @Override public void paint(Level l){house(l,this);for(int i=0;i<4;i++)guard(l,this,new Albino());loot(l,this,Generator.random(),true);entrance().set(Room.Door.Type.REGULAR);}
    }
    public static class Hideout extends SecretRoom {
        @Override public void paint(Level l){house(l,this);loot(l,this,new Gold(50),false);loot(l,this,new SmallRation(),false);loot(l,this,Generator.random(Generator.Category.SCROLL),false);hidden(this);}
    }
    public static class Home extends SecretRoom {
        @Override public void paint(Level l){house(l,this);Painter.set(l,left+1,top+1,Terrain.BOOKSHELF);loot(l,this,Generator.random(),true);hidden(this);}
    }
    public static class HiddenLab extends SecretLaboratoryRoom {
        @Override public void paint(Level l){super.paint(l);loot(l,this,new EnergyCrystal().quantity(3),false);}
    }
    public static class HiddenBridge extends SecretRoom {
        @Override public int minWidth(){return 7;} @Override public int minHeight(){return 7;}
        @Override public void paint(Level l){
            house(l,this);Point e=entrance();int cx=(left+right)/2,cy=(top+bottom)/2;
            // A narrow wooden crossing links two sheltered halves of the hidden platform.
            if(e.x==left||e.x==right){Painter.fill(l,cx,top+1,1,height()-2,Terrain.CHASM);Painter.set(l,cx,cy,Terrain.EMPTY_SP);}
            else {Painter.fill(l,left+1,cy,width()-2,1,Terrain.CHASM);Painter.set(l,cx,cy,Terrain.EMPTY_SP);}
            Point far=new Point(e.x==left?right-1:e.x==right?left+1:cx,e.y==top?bottom-1:e.y==bottom?top+1:cy);
            Item prize=Generator.randomUsingDefaults();if(prize!=null)l.drop(prize,l.pointToCell(far)).type=Heap.Type.CHEST;
            hidden(this);
        }
    }
    public static class RoyalCache extends SecretRoom {
        @Override public void paint(Level l){house(l,this);loot(l,this,new Gold(120),true);loot(l,this,Generator.randomWeapon(),true);hidden(this);}
    }
}
