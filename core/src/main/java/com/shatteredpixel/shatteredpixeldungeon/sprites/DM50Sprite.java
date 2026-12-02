// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.sprites;
import com.watabou.noosa.TextureFilm;
public class DM50Sprite extends MobSprite {
public DM50Sprite(){texture("sprites/dm50.png");TextureFilm f=new TextureFilm(texture,16,16);
run=anim(f,8,true,6,7,8,9);
attack=anim(f,10,false,2,3,4,0);
idle=anim(f,1,true,0,1);
die=anim(f,12,false,10,11,12,13,14,15);
zap=anim(f,7,false,5,5,1);play(idle);}
private Animation anim(TextureFilm f,int fps,boolean loop,Integer... frames){Animation a=new Animation(fps,loop);a.frames(f,(Object[])frames);return a;}
}
