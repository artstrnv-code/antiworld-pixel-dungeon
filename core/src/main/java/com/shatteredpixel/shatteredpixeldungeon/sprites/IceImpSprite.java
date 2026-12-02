// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.sprites;
import com.watabou.noosa.TextureFilm;
public class IceImpSprite extends MobSprite {
    public IceImpSprite(){texture("sprites/ice_imp.png");TextureFilm f=new TextureFilm(texture,16,16);
        idle=new Animation(4,true);idle.frames(f,0,1);
        run=new Animation(10,true);run.frames(f,0,1,2,1);
        attack=new Animation(10,false);attack.frames(f,2,3,0);
        zap=attack.clone();die=new Animation(8,false);die.frames(f,4,5);play(idle);
    }
}
