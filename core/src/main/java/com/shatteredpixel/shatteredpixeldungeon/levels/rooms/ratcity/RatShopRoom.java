// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.levels.rooms.ratcity;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.RatMerchant;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.food.*;
import com.shatteredpixel.shatteredpixeldungeon.items.spells.RatFlute;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.brews.RatPotion;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.RatCityRules;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.ShopRoom;
import com.watabou.utils.Random;
import java.util.ArrayList;
public class RatShopRoom extends ShopRoom {
    @Override protected void placeShopkeeper(Level l){RatMerchant m=new RatMerchant();m.pos=l.pointToCell(center());l.mobs.add(m);}
    @Override protected ArrayList<Item> generateItems(){
        ArrayList<Item> items=super.generateItems();
        for(int i=0;i<items.size();i++)if(items.get(i) instanceof Food)items.set(i,new RatCheese().quantity(items.get(i).quantity()));
        items.add(new RatFlute());
        if(RatCityRules.stocksPotion(Random.Int(RatCityRules.POTION_ROLL_BOUND)))items.add(new RatPotion());
        return items;
    }
}
