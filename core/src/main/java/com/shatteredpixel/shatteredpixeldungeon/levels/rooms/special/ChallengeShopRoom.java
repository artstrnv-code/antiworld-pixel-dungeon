package com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Shopkeeper;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
/** The standard room painter and stock, with the additional-shop identity set at birth. */
public class ChallengeShopRoom extends ShopRoom {
    @Override protected void placeShopkeeper(Level level){Shopkeeper m=new Shopkeeper();m.markChallengeMerchant();m.pos=level.pointToCell(center());level.mobs.add(m);}
}
