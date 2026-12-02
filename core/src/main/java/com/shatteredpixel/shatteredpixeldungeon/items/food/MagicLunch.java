package com.shatteredpixel.shatteredpixeldungeon.items.food;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
public class MagicLunch extends AstronomersSnack {
    {image=ItemSpriteSheet.MAGIC_LUNCH;energy=Hunger.STARVING;}
    @Override protected int buffCount(){return 7;}
}
