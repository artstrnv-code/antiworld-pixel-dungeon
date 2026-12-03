package com.shatteredpixel.shatteredpixeldungeon.tiles;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.watabou.glwrap.Blending;
import com.watabou.noosa.Game;

/** Emissive overlay under fog: does not change visibility, terrain or actors. */
public class ForgeGlowTilemap extends DungeonTilemap {
    private float phase;

    public ForgeGlowTilemap() {
        super("environment/apd_forge_heat_glow.png");
        map(Dungeon.level.map, Dungeon.level.width());
        updateMap();
        alpha(.32f);
    }

    @Override protected int getTileVisual(int pos, int tile, boolean flat) {
        if (tile == Terrain.INDOR_METAL) return 0;
        if (tile == Terrain.INDOR_DREAM) return 1;
        // Spill light only on dry floor, never into solid walls or chasms.
        if (tile != Terrain.EMPTY && tile != Terrain.EMPTY_DECO && tile != Terrain.EMPTY_SP) return -1;
        int width = Dungeon.level.width();
        int mask = 0;
        if (pos >= width && map[pos-width] == Terrain.INDOR_METAL) mask |= 1;
        if (pos % width < width-1 && map[pos+1] == Terrain.INDOR_METAL) mask |= 2;
        if (pos+width < map.length && map[pos+width] == Terrain.INDOR_METAL) mask |= 4;
        if (pos % width > 0 && map[pos-1] == Terrain.INDOR_METAL) mask |= 8;
        return mask == 0 ? -1 : 1+mask;
    }

    @Override public void update() {
        super.update();
        phase = (phase + Game.elapsed) % (float)(Math.PI*2/2.4);
        alpha(.32f + .065f*(float)Math.sin(phase*2.4f));
    }

    @Override public void draw() {
        Blending.setLightMode();
        try { super.draw(); } finally { Blending.setNormalMode(); }
    }
}
