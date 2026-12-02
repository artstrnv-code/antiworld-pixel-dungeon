package com.shatteredpixel.shatteredpixeldungeon.tiles;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.watabou.glwrap.Blending;
import com.watabou.noosa.Game;

/** A visual-only emissive layer. Fog remains authoritative; no extra field of view. */
public class ForgeGlowTilemap extends DungeonTilemap {
    private float phase;
    public ForgeGlowTilemap(){super("environment/forge_glow.png");map(Dungeon.level.map,Dungeon.level.width());updateMap();}
    @Override protected int getTileVisual(int pos,int tile,boolean flat){return tile==Terrain.INDOR_METAL?0:tile==Terrain.INDOR_DREAM?1:-1;}
    @Override public void update(){super.update();phase+=Game.elapsed;alpha(.19f+.05f*(float)Math.sin(phase*2.4f));}
    @Override public void draw(){Blending.setLightMode();try{super.draw();}finally{Blending.setNormalMode();}}
}
