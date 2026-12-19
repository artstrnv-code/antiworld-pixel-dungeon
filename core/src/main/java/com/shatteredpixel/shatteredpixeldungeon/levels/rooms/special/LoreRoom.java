// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special;

import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.LoreFixture;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.tiles.CustomTilemap;
import com.watabou.noosa.Tilemap;
import com.watabou.utils.*;

/** All three room types use one native room/fixture implementation and saved bounds. */
public class LoreRoom extends SpecialRoom {
    private int kind;
    public LoreRoom(){}
    public LoreRoom(int kind){this.kind=kind;}
    @Override public int minWidth(){return 9;}
    @Override public int minHeight(){return 8;}
    @Override public boolean canPlaceCharacter(Point p,Level l){return false;}
    @Override public boolean canPlaceItem(Point p,Level l){return false;}
    @Override public boolean canPlaceWater(Point p){return false;}
    @Override public boolean canPlaceGrass(Point p){return false;}
    @Override public boolean canPlaceTrap(Point p){return false;}
    @Override public void paint(Level l){
        Painter.fill(l,this,Terrain.WALL);Painter.fill(l,this,1,Terrain.EMPTY_SP);if(entrance()!=null)entrance().set(Door.Type.REGULAR);
        FloorDecor decor=new FloorDecor();decor.kind=kind;decor.setRect(left+1,top+1,right-left-1,bottom-top-1);l.customTiles.add(decor);
        int middle=(left+right)/2+(top+bottom)/2*l.width();
        if(kind==0){
            place(l,new LoreFixture(LoreFixture.TABLET,Random.IntRange(18,35)),left+2+(top+1)*l.width());
            place(l,new LoreFixture(LoreFixture.TABLET,Random.IntRange(18,35)),right-2+(bottom-1)*l.width());
            if(Random.Int(5)==0)place(l,new LoreFixture(LoreFixture.PILGRIM,0),middle);
            if(Random.Int(3)==0)l.drop(Generator.random(Generator.Category.SCROLL),left+2+(top+3)*l.width());
            if(Random.Int(3)==0)l.drop(Generator.random(Generator.Category.STONE),right-2+(bottom-3)*l.width());
        }else if(kind==1){
            place(l,new LoreFixture(LoreFixture.TERMINAL,Random.Int(4)),middle);
            for(int x=left+2;x<right-1;x+=2){int c=x+(top+1)*l.width();if(entrance()==null||!l.adjacent(c,l.pointToCell(entrance())))place(l,new LoreFixture(LoreFixture.RACK,0),c);}
        }else{
            place(l,new LoreFixture(LoreFixture.GOLD_STATUE,0),middle);
            place(l,new LoreFixture(LoreFixture.INDOR_NOTE,0),right-2+(bottom-1)*l.width());
        }
    }
    private void place(Level l,LoreFixture f,int pos){f.left=left;f.right=right;f.top=top;f.bottom=bottom;f.pos=pos;l.mobs.add(f);}
    @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("lore_kind",kind);}
    @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);kind=b.getInt("lore_kind");}
    public static class FloorDecor extends CustomTilemap {
        public int kind;
        {texture="environment/apd_lore_floor.png";}
        @Override public Tilemap create(){Tilemap t=super.create();int[] data=new int[tileW*tileH];for(int i=0;i<data.length;i++)data[i]=kind*4+Math.floorMod(i*31+i/tileW,4);t.map(data,tileW);return t;}
        @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("kind",kind);}
        @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);kind=b.getInt("kind");}
    }
}
