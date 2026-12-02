package com.shatteredpixel.shatteredpixeldungeon.items.weapon.curses;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
public class Genius extends Weapon.Enchantment {
 @Override public int proc(Weapon w,Char a,Char d,int damage){return damage;}
 @Override public boolean curse(){return true;}
 @Override public ItemSprite.Glowing glowing(){return new ItemSprite.Glowing(0x333333);}
}
