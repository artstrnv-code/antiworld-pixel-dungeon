package com.shatteredpixel.shatteredpixeldungeon.items.armor;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
public class LightFungalGrowths extends ClothArmor {{image=ItemSpriteSheet.FUNGAL_GROWTHS;}@Override public int STRReq(int lvl){return Math.max(1,super.STRReq(lvl)-2);}@Override public int DRMin(int lvl){return Math.max(0,lvl);}@Override public int DRMax(int lvl){return Math.max(DRMin(lvl),1+2*lvl);}}
