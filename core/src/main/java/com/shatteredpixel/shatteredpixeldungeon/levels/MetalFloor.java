package com.shatteredpixel.shatteredpixeldungeon.levels;
import com.shatteredpixel.shatteredpixeldungeon.tiles.CustomTilemap;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.noosa.Tilemap;
/** Persistent one-cell metal plate. The native walkable terrain is not overwritten. */
public class MetalFloor extends CustomTilemap {
    {texture="environment/metal_floor_atlas.png";}
    @Override public Tilemap create(){Tilemap t=super.create();t.map(new int[]{(tileX+tileY*3)&3},1);return t;}
    public static boolean covered(Level l,int cell){for(CustomTilemap t:l.customTiles)if(t instanceof MetalFloor&&t.tileX==cell%l.width()&&t.tileY==cell/l.width())return true;return false;}
    public static void plate(Level l,int cell){if(!l.insideMap(cell)||!l.passable[cell]||l.pit[cell]||covered(l,cell))return;MetalFloor t=new MetalFloor();t.pos(cell,l);l.customTiles.add(t);GameScene.add(t,false);}
}
