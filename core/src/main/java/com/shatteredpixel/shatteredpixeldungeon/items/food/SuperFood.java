// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.items.food;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.watabou.utils.Random;
/** A complete meal plus five distinct temporary benefits. */
public class SuperFood extends Food {
    {image=ItemSpriteSheet.SUPER_FOOD;energy=Hunger.STARVING;}
    @Override protected void satisfy(Hero h){super.satisfy(h);Buff.affect(h,WellFed.class).setDuration(600);
        int[] choices={0,1,2,3,4,5,6,7};Random.shuffle(choices);float t=20+eatingTime();
        for(int i=0;i<5;i++)switch(choices[i]){
            case 0:Buff.prolong(h,Bless.class,t);break;case 1:Buff.prolong(h,Haste.class,t);break;
            case 2:Buff.prolong(h,Invisibility.class,t);break;case 3:Buff.prolong(h,Levitation.class,t);break;
            case 4:Buff.prolong(h,MindVision.class,t);break;case 5:Buff.prolong(h,Recharging.class,t);break;
            case 6:Buff.prolong(h,Stamina.class,t);break;case 7:Buff.prolong(h,BlobImmunity.class,t);break;
        }
    }
}
