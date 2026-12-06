package com.shatteredpixel.shatteredpixeldungeon.effects;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.utils.PointF;
/** Short-lived visual only. The ability, not the animation, owns combat rules. */
public final class CrownVisual extends Image {
    private final PointF from,to;private final boolean spin;private float elapsed;
    public CrownVisual(int start,int end,String asset,boolean spin){super(asset);this.spin=spin;from=DungeonTilemap.tileCenterToWorld(start);to=DungeonTilemap.tileCenterToWorld(end);origin.set(8,8);x=from.x-8;y=from.y-8;}
    @Override public void update(){super.update();elapsed+=Game.elapsed;float t=Math.min(1,elapsed/.28f);x=from.x+(to.x-from.x)*t-8;y=from.y+(to.y-from.y)*t-8;if(spin)angle=t*360;if(t>=1)killAndErase();}
}
