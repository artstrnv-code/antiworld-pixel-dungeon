// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.sprites;
import com.watabou.noosa.TextureFilm;
public class ZombieSprite extends MobSprite {
public ZombieSprite(){texture("sprites/zombie.png");TextureFilm f=new TextureFilm(texture,16,16);
run=anim(f,7,true,0,2,0,3);
attack=anim(f,9,false,4,5,4,0);
idle=anim(f,2,true,0,1);
die=anim(f,6,false,7,8);
zap=attack.clone();play(idle);}
private Animation anim(TextureFilm f,int fps,boolean loop,Integer... frames){Animation a=new Animation(fps,loop);a.frames(f,(Object[])frames);return a;}
}
