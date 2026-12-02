package com.shatteredpixel.shatteredpixeldungeon.effects;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.noosa.Image;
import com.watabou.noosa.Game;
import com.watabou.utils.PointF;
/** A short independent effect, never responsible for gameplay timing. */
public class ForgeEffect extends Image {
 private float remaining=0.65f;private final boolean column;
 public ForgeEffect(String asset,int cell,boolean pillar){this(asset,cell,pillar,.65f);}
 public ForgeEffect(String asset,int cell,boolean pillar,float duration){super((asset.equals("indor_boss_winged")?"sprites/":"effects/")+asset+".png");remaining=duration;frame(0,0,16,16);PointF p=DungeonTilemap.tileCenterToWorld(cell);x=p.x-8;y=p.y-8;column=pillar;if(pillar){scale.set(3,14);x=p.x-24;y=p.y-216;remaining=1.8f;}}
 @Override public void update(){super.update();remaining-=Game.elapsed;if(remaining<=0)killAndErase();else alpha(Math.min(1,remaining/(column?1.8f:.65f)));}
}
