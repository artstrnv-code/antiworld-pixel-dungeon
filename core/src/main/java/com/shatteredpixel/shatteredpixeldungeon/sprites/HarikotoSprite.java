// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.sprites;
import com.watabou.noosa.TextureFilm;
public class HarikotoSprite extends TenguSprite {
private Animation preparation,dashing;
public HarikotoSprite(){texture("sprites/harikoto.png");TextureFilm f=new TextureFilm(texture,16,16);
run=anim(f,15,false,2,3,4,5,0);
attack=anim(f,15,false,6,7,7,0);
idle=anim(f,2,true,0,0,1);
die=anim(f,8,false,8,9,10);
zap=attack.clone();preparation=anim(f,3,false,11);dashing=anim(f,18,false,12,13,0);play(idle);}
public void prepare(){play(preparation);}
public void dash(int from,int to){place(to);turnTo(from,to);play(dashing);}
@Override public void onComplete(Animation a){if(a==preparation||a==dashing){idle();return;}super.onComplete(a);}
private Animation anim(TextureFilm f,int fps,boolean loop,Integer... frames){Animation a=new Animation(fps,loop);a.frames(f,(Object[])frames);return a;}
}
