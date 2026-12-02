// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.sprites;
import com.watabou.noosa.TextureFilm;
public class DevilberrySprite extends MobSprite {
public DevilberrySprite(){texture("sprites/devilberry.png");TextureFilm f=new TextureFilm(texture,16,16);
run=anim(f,2,true,0,1,0);
attack=anim(f,9,false,2,3,2,0);
idle=anim(f,2,true,0,1,0);
die=anim(f,6,false,5,6);
zap=attack.clone();play(idle);}
private Animation anim(TextureFilm f,int fps,boolean loop,Integer... frames){Animation a=new Animation(fps,loop);a.frames(f,(Object[])frames);return a;}
}
