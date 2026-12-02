// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.tiles;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.watabou.noosa.Tilemap;
import com.watabou.utils.Bundle;
/** Persisted individual cells of the air columns, consumable bubbles and exit tentacle. */
public class TearsSurface extends CustomTilemap {
    public static final int SMALL=0,COLUMN=1,POCKET=2,TENTACLE=3;
    public int kind;
    private int frame;private float elapsed;
    public TearsSurface(){configure();}
    public TearsSurface(int k){kind=k;configure();}
    private void configure(){texture=kind==SMALL?"effects/apd_small_bubble.png":kind==COLUMN?"environment/apd_air_column.png":kind==POCKET?"effects/apd_air_pocket.png":"environment/apd_tower_tentacle.png";}
    @Override public Tilemap create(){Tilemap t=super.create();t.map(new int[]{0},1);return t;}
    /** Animate each independent surface without changing its saved gameplay state. */
    public void animate(float dt){if(vis==null||!vis.alive)return;elapsed+=dt;if(elapsed<.20f)return;elapsed=0;frame=(frame+1)%(kind==COLUMN||kind==TENTACLE?6:4);vis.map(new int[]{frame},1);}
    public int cell(Level l){return tileX+tileY*l.width();}
    public void remove(Level l){l.customTiles.remove(this);if(vis!=null)vis.killAndErase();}
    @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("kind",kind);}
    @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);kind=b.getInt("kind");configure();}
}
