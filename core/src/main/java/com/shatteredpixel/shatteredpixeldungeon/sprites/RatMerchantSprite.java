// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.sprites;
import com.watabou.noosa.TextureFilm;
/** Only merchant poses are played. Attack frames from the source sheet are not used for trading. */
public class RatMerchantSprite extends MobSprite {
    /** Fade on flight, without playing the archer's death animation. */
    public void vanish(){
        if(parent==null){killAndErase();return;}
        parent.add(new com.watabou.noosa.tweeners.AlphaTweener(this,0,0.35f){
            @Override protected void onComplete(){RatMerchantSprite.this.killAndErase();killAndErase();}
        });
    }
    public RatMerchantSprite(){
        texture("sprites/rat_merchant.png");TextureFilm f=new TextureFilm(texture,16,16);
        idle=new Animation(4,true);idle.frames(f,0,0,1,2,1);run=idle.clone();attack=idle.clone();
        die=new Animation(10,false);die.frames(f,12,13,14);play(idle);
    }
}
