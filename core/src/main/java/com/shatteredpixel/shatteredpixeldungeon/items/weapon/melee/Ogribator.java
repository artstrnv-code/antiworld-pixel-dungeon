package com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
public class Ogribator extends Greatsword {
 {image=ItemSpriteSheet.OGRIBATOR;tier=5;DLY=1.5f;}
 @Override public int max(int lvl){return Math.max(1,55+10*lvl);}
 @Override public int min(int lvl){return Math.max(1,12+2*lvl);}
 @Override public void activate(Char c){super.activate(c);if(c instanceof Hero && c.buff(SporeCost.class)==null){SporeCost b=Buff.affect(c,SporeCost.class);b.delayFirst();}}
 public static class SporeCost extends Buff {
  public void delayFirst(){spend(10);}
  @Override public boolean act(){if(!(target instanceof Hero)||!(((Hero)target).belongings.weapon() instanceof Ogribator)){detach();return true;}target.damage(1,this);spend(10);return true;}
 }
}
