package com.shatteredpixel.shatteredpixeldungeon.items.food;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.*;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
public class CorruptedLiqueur extends Food {
    {image=ItemSpriteSheet.CORRUPTED_LIQUEUR;energy=0;}
    @Override public void execute(Hero h,String action){if(AC_EAT.equals(action)&&TaintedRogueAPI.negative(h))return;super.execute(h,action);}
    @Override protected void satisfy(Hero h){TaintedRogueAPI.enter(h,30+eatingTime(),false);}
}
