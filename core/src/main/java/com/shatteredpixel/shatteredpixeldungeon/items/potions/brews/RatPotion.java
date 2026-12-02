// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.items.potions.brews;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.*;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
public class RatPotion extends Brew {
    public static final int RADIUS=2,TURNS=15,PRICE=com.shatteredpixel.shatteredpixeldungeon.levels.RatCityRules.POTION_PRICE;
    {image=ItemSpriteSheet.RAT_POTION;}
    @Override public void reset(){super.reset();image=ItemSpriteSheet.RAT_POTION;}
    @Override public void shatter(int cell){
        splash(cell);
        for(int p=0;p<Dungeon.level.length();p++)if(Dungeon.level.insideMap(p)&&!Dungeon.level.solid[p]&&Dungeon.level.distance(cell,p)<=RADIUS
                &&(p==cell||new Ballistica(cell,p,Ballistica.STOP_TARGET|Ballistica.STOP_SOLID).collisionPos==p))
            GameScene.add(Blob.seed(p,TURNS,RatGas.class));
    }
    @Override public int value(){return 60*quantity;}
}
