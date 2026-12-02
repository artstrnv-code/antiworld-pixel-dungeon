package com.shatteredpixel.shatteredpixeldungeon.items.food;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
public class ImmortalityShard extends Food {{image=ItemSpriteSheet.IMMORTALITY_SHARD;energy=0;}@Override protected void satisfy(Hero h){h.HTBoost+=5;h.updateHT(true);}}
