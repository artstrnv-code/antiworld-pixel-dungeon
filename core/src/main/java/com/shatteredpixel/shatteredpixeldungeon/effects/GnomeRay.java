package com.shatteredpixel.shatteredpixeldungeon.effects;
import com.watabou.noosa.Image;
import com.watabou.noosa.Game;
import com.watabou.utils.PointF;
/** Fades the approved optical beam sprite without changing its logical trajectory. */
public final class GnomeRay extends Image {
 private float remaining=.65f;
 public GnomeRay(PointF s,PointF e,boolean dis){super(dis?"effects/disintegration_ray.png":"effects/light_ray.png");origin.set(0,height/2);x=s.x;y=s.y-origin.y;float dx=e.x-s.x,dy=e.y-s.y;angle=(float)Math.toDegrees(Math.atan2(dy,dx));scale.x=(float)Math.hypot(dx,dy)/width;}
 @Override public void update(){super.update();remaining-=Game.elapsed;if(remaining<=0)killAndErase();else alpha(remaining/.65f);}
}
