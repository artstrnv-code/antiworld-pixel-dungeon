// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.sprites;
import com.watabou.noosa.TextureFilm;
public class DestroyerSprite extends MobSprite {
    public DestroyerSprite(){
        renderShadow=false; texture("sprites/destroyer.png"); TextureFilm f=new TextureFilm(texture,16,16);
        idle=new Animation(1,true);idle.frames(f,0);run=new Animation(8,true);run.frames(f,0);
        attack=new Animation(8,false);attack.frames(f,0,0);die=new Animation(6,false);die.frames(f,0,0);play(idle);
    }
}
