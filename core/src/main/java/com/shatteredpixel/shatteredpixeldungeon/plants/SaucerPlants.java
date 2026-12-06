// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.plants;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.effects.Flare;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
public final class SaucerPlants {
    private SaucerPlants(){}
    public static class Cosmo extends Plant {
        {image=176;seedClass=Seed.class;}
        @Override public void activate(Char ch){if(ch!=null)Cosmolite.expose(ch,12);}
        public static class Seed extends Plant.Seed {{image=ItemSpriteSheet.SAUCER_COSMO_SEED;plantClass=Cosmo.class;}}
    }
    public static class Light extends Plant {
        {image=177;seedClass=Seed.class;}
        @Override public void activate(Char ch){if(ch instanceof Hero)((Hero)ch).earnExp(3,getClass());if(ch!=null&&ch.sprite!=null)new Flare(5,16).color(0xDDFEFF,true).show(ch.sprite,1f);}
        public static class Seed extends Plant.Seed {{image=ItemSpriteSheet.SAUCER_LIGHT_SEED;plantClass=Light.class;}}
    }
}
