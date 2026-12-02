package com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
public class BarberBolt extends MissileWeapon {
 {image=ItemSpriteSheet.BARBER_BOLT;tier=1;spawnedForEffect=true;sticky=false;}
 @Override public int min(int lvl){return Math.max(1,1+lvl);}
 @Override public int max(int lvl){return Math.max(1,4+2*lvl);}
 @Override public boolean isIdentified(){return true;}
 @Override public int defaultQuantity(){return 1;}
}
