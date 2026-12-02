package com.shatteredpixel.shatteredpixeldungeon.effects;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.utils.PointF;
/** Visual only; the saved trajectory in BarberBoss determines actual damage. */
public final class BarberKnifeEffect extends Image {
    private final PointF from,to; private float elapsed;
    public BarberKnifeEffect(int start,int end){super("effects/barber_knife.png");from=DungeonTilemap.tileCenterToWorld(start);to=DungeonTilemap.tileCenterToWorld(end);origin.set(8,8);x=from.x-8;y=from.y-8;}
    @Override public void update(){super.update();elapsed+=Game.elapsed;float t=Math.min(1,elapsed/.30f);x=from.x+(to.x-from.x)*t-8;y=from.y+(to.y-from.y)*t-8;angle=t*360;if(t>=1)killAndErase();}
}
