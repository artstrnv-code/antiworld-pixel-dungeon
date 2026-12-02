// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.sprites;

import com.watabou.noosa.TextureFilm;

public class CriminalShadowSprite extends MobSprite {
    public CriminalShadowSprite() {
        texture("sprites/criminal_shadow.png");
        TextureFilm frames=new TextureFilm(texture,16,16);
        idle=new Animation(2,true); idle.frames(frames,0);
        run=new Animation(6,true); run.frames(frames,0,1,0,2);
        attack=new Animation(12,false); attack.frames(frames,0,3,0);
        die=new Animation(8,false); die.frames(frames,0);
        play(idle);
    }
}
