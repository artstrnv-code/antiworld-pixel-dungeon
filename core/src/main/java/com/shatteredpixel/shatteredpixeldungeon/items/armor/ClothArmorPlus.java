package com.shatteredpixel.shatteredpixeldungeon.items.armor;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
public class ClothArmorPlus extends ClothArmor {
    {image=ItemSpriteSheet.CLOTH_PLUS;}
    @Override public int DRMax(int lvl){int base=2+lvl+augment.defenseFactor(lvl);return (lvl>base?(lvl-base+1)/2:base)+2;}
    @Override public int DRMin(int lvl){return 2+Math.max(0,lvl-(DRMax(lvl)-2));}
}
