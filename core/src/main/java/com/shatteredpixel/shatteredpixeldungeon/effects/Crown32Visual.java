package com.shatteredpixel.shatteredpixeldungeon.effects;

import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.utils.PointF;

/** Visual-only, fixed-size atlas animation, with no actor or gameplay state. */
public final class Crown32Visual extends Image {
    private final PointF from,to;
    private final int frames;
    private float elapsed;
    public Crown32Visual(int start,int end,String asset,int frames){
        super(asset);this.frames=frames;from=DungeonTilemap.tileCenterToWorld(start);to=DungeonTilemap.tileCenterToWorld(end);
        frame(0,0,16,16);x=from.x-8;y=from.y-8;
    }
    @Override public void update(){super.update();elapsed+=Game.elapsed;float t=Math.min(1,elapsed/.36f);
        frame(Math.min(frames-1,(int)(t*frames))*16,0,16,16);x=from.x+(to.x-from.x)*t-8;y=from.y+(to.y-from.y)*t-8;
        if(t>=1)killAndErase();
    }
}
