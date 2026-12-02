// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.levels.rooms.secret;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.*;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfFrost;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.PotionOfMetamorphosis;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.IceShards;
import com.shatteredpixel.shatteredpixeldungeon.levels.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.watabou.utils.*;
public class FrozenLaboratoryRoom extends SecretRoom {
    @Override public int minWidth(){return 7;}
    @Override public int minHeight(){return 7;}
    @Override public boolean canPlaceWater(Point p){return false;}
    @Override public boolean canPlaceGrass(Point p){return false;}
    @Override public boolean canPlaceTrap(Point p){return false;}
    @Override public void paint(Level l){
        Painter.fill(l,this,Terrain.WALL);Painter.fill(l,this,1,Terrain.ICE);Door d=entrance();d.set(Door.Type.HIDDEN);
        int x=(left+right)/2,y=(top+bottom)/2;
        if(d.x==left)x=right-1;else if(d.x==right)x=left+1;else if(d.y==top)y=bottom-1;else y=top+1;
        int pot=x+y*l.width(),side=d.x==left||d.x==right?l.width():1;
        Painter.set(l,pot,Terrain.ALCHEMY);Blob.seed(pot,1,Alchemy.class,l);
        l.drop(new PotionOfMetamorphosis(),pot-side);
        l.drop(Random.Int(2)==0?new PotionOfFrost():new IceShards(),pot+side).type=Heap.Type.FROZEN_SKULL;
    }
}
