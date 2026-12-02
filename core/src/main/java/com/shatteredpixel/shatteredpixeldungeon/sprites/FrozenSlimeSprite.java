// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.sprites;

import com.watabou.noosa.TextureFilm;
/** 16x16 approved frame. Repeated frames preserve native animation callbacks. */
public class FrozenSlimeSprite extends MobSprite {
    public FrozenSlimeSprite() {
        texture("sprites/frozen_slime.png");
        TextureFilm frames = new TextureFilm(texture,16,16);
        idle=new Animation(3,true); idle.frames(frames,0);
        run=new Animation(8,true); run.frames(frames,0,1,0,2);
        attack=new Animation(12,false); attack.frames(frames,0,3,0);
        die=new Animation(10,false); die.frames(frames,0,4,5);
        play(idle);
    }
}
