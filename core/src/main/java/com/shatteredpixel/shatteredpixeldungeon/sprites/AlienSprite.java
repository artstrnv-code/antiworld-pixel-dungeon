// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.sprites;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.watabou.noosa.TextureFilm;
import com.watabou.utils.PointF;
/** Native sprite-strip animations with explicit frame geometry. */
public class AlienSprite extends MobSprite {
    protected AlienSprite(String file,int size){texture("sprites/alien_"+file+".png");TextureFilm f=new TextureFilm(texture,size,size);idle=new Animation(3,true);idle.frames(f,0,1);run=new Animation(8,true);run.frames(f,0,1,2,3);attack=new Animation(6,false);attack.frames(f,2,3,0);zap=attack;operate=attack;die=new Animation(7,false);die.frames(f,4,5);play(idle);}
    public static class Rolling extends AlienSprite{public Rolling(){super("rolling",16);}}
    public static class Linear extends AlienSprite{public Linear(){super("linear",16);}}
    public static class Aimed extends AlienSprite{public Aimed(){super("aimed",16);}}
    public static class Scatter extends AlienSprite{public Scatter(){super("scatter",24);}}
    public static class Guardian extends AlienSprite{
        public Guardian(){super("guardian",80);}
        @Override public PointF worldToCamera(int cell){PointF p=super.worldToCamera(cell);p.y+=32;return p;}
    }
    public static class Crawler extends AlienSprite{public Crawler(){super("crawler_skeleton",16);}}
    public static class Jumper extends AlienSprite{public Jumper(){super("jumper_skeleton",16);}}
    public static class Spitter extends AlienSprite{public Spitter(){super("spitter_skeleton",16);}}
    public static class Builder extends AlienSprite{public Builder(){super("builder_robot",16);}}
    public static class Vendor extends AlienSprite{public Vendor(){super("vendor_robot",16);}}
    public static class Commander extends AlienSprite{public Commander(){super("old_commander",80);}@Override public PointF worldToCamera(int cell){PointF p=super.worldToCamera(cell);p.y+=32;return p;}}
    public static class Fist extends MobSprite{public Fist(){texture("sprites/alien_commander_fist.png");TextureFilm f=new TextureFilm(texture,32,32);idle=new Animation(1,true);idle.frames(f,0);run=attack=zap=operate=idle;die=new Animation(1,false);die.frames(f,1);play(idle);}}
    public static class Terminal extends AlienSprite{public Terminal(){super("terminal",16);}}
}
