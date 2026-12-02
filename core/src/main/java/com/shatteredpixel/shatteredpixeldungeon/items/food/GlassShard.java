package com.shatteredpixel.shatteredpixeldungeon.items.food;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
public class GlassShard extends Food {
    {image=ItemSpriteSheet.GLASS_SHARD;energy=0;}
    @Override protected void satisfy(Hero h){h.damage(3,this);if(h.isAlive())Buff.affect(h,Bleeding.class).set(5);}
}
