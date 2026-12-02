// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.sprites;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.IceGolem;
import com.watabou.noosa.TextureFilm;

/** Both forms use 16x16 cells. Phase two is a smaller core in the same cell. */
public class IceGolemSprite extends MobSprite {
    private boolean mobile;
    private boolean initialized;
    public IceGolemSprite() { texture("sprites/ice_golem.png"); setMobile(false); }
    @Override public void linkVisuals(Char ch) {
        super.linkVisuals(ch);
        if (ch instanceof IceGolem) setMobile(((IceGolem)ch).mobilePhase());
    }
    public void setMobile(boolean value) {
        if (initialized && mobile == value) return;
        initialized=true; mobile=value;
        int f=mobile?6:0;
        TextureFilm frames=new TextureFilm(texture,16,16);
        idle=new Animation(3,true); idle.frames(frames,f);
        run=new Animation(10,true); run.frames(frames,f,f+1,f,f+2);
        attack=new Animation(12,false); attack.frames(frames,f,f+3,f);
        die=new Animation(10,false); die.frames(frames,f,f+4,f+5);
        play(idle);
    }
}
