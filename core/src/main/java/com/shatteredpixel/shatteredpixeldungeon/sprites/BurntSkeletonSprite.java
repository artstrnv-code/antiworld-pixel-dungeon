// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.sprites;
import com.watabou.noosa.TextureFilm;
public class BurntSkeletonSprite extends MobSprite {
private Animation extra;
public BurntSkeletonSprite(){texture("sprites/burnt_skeleton.png");TextureFilm f=new TextureFilm(texture,16,16);
run=anim(f,12,true,4,5,6,7,8,9);
attack=anim(f,12,false,14,15,16);
idle=anim(f,5,true,0,0,1,2,3);
die=anim(f,10,false,10,11,12,13);
zap=attack.clone();extra=anim(f,6,false,17,18,19);play(idle);}
private Animation anim(TextureFilm f,int fps,boolean loop,Integer... frames){Animation a=new Animation(fps,loop);a.frames(f,(Object[])frames);return a;}
public void special(){play(extra);}
@Override public void onComplete(Animation a){if(a==extra){idle();return;}super.onComplete(a);}
}
