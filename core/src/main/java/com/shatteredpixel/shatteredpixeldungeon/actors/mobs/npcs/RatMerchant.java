// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.RatMerchantSprite;
public class RatMerchant extends Shopkeeper {
    {spriteClass=RatMerchantSprite.class;}
    @Override protected void fleeSprite(){
        if(sprite instanceof RatMerchantSprite)((RatMerchantSprite)sprite).vanish();else super.fleeSprite();
    }
    @Override public String chatText(){return Messages.get(this,"dialogue");}
    @Override public String description(){return Messages.get(this,"desc")+"\n\n"+chatText();}
}
