// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.sprites;
import com.watabou.noosa.TextureFilm;
public class BlackestBanditSprite extends MobSprite {
private Animation extra;
public BlackestBanditSprite(){texture("sprites/blackest_bandit.png");TextureFilm f=new TextureFilm(texture,16,16);
run=anim(f,15,true,0,2,3,4);
attack=anim(f,12,false,10,11,12,0);
idle=anim(f,2,true,0,0,1,0);
die=anim(f,10,false,5,6,7,8,9);
zap=attack.clone();extra=anim(f,22,true,0,2,3,4);play(idle);}
private Animation anim(TextureFilm f,int fps,boolean loop,Integer... frames){Animation a=new Animation(fps,loop);a.frames(f,(Object[])frames);return a;}
public void rage(){run=extra;}
}
