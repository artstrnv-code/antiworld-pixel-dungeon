// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special;
import com.shatteredpixel.shatteredpixeldungeon.levels.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.routes.RouteGame;
import com.shatteredpixel.shatteredpixeldungeon.content.MirrorContent;
import com.shatteredpixel.shatteredpixeldungeon.tiles.CustomTilemap;
import com.watabou.noosa.Tilemap;
import com.watabou.utils.Point;
/** Dedicated dead-end room, stable route anchor and saved decoration. */
public class MirrorEntranceRoom extends SpecialRoom {
    @Override public void paint(Level level){
        Painter.fill(level,this,Terrain.WALL);Painter.fill(level,this,1,Terrain.EMPTY_SP);
        entrance().set(Door.Type.REGULAR);
        int cell=level.pointToCell(center());Painter.set(level,cell,Terrain.EXIT);
        RouteGame.place(level,cell,MirrorContent.ENTRY);
        MirrorDeco tile=new MirrorDeco();tile.pos(cell,level);level.customTiles.add(tile);
    }
    @Override public boolean canPlaceCharacter(Point p,Level l){return false;}
    public static class MirrorDeco extends CustomTilemap {
        {texture="environment/entrance_mirror.png";}
        @Override public Tilemap create(){Tilemap t=super.create();t.map(new int[]{0},1);return t;}
        @Override public String name(int x,int y){return "Зеркало";}
    }
}
