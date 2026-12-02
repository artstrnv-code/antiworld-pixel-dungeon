package com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
public class Artistry extends Weapon.Enchantment {
 @Override public int proc(Weapon w,Char a,Char d,int damage){return damage;}
 @Override public ItemSprite.Glowing glowing(){return new ItemSprite.Glowing(0x77bbee);}
}
