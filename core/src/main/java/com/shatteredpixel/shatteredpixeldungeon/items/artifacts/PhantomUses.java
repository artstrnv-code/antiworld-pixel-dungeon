package com.shatteredpixel.shatteredpixeldungeon.items.artifacts;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.watabou.utils.Bundle;
/** Shared finite-use counter for temporary books. No passive recharge. */
public final class PhantomUses {
 private int remaining=5;
 public boolean available(){return remaining>0;}
 public String status(){return remaining+"/5";}
 public void spend(Item item,Hero hero){if(remaining>0&&--remaining==0)item.detachAll(hero.belongings.backpack);Item.updateQuickslot();}
 public void store(Bundle b){b.put("phantom_uses",remaining);}
 public void restore(Bundle b){remaining=b.contains("phantom_uses")?Math.max(0,Math.min(5,b.getInt("phantom_uses"))):5;}
}
