package com.shatteredpixel.shatteredpixeldungeon.items.heretic;

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.PhantomUses;
import com.watabou.utils.Bundle;

public class PhantomCookbook extends AnarchistCookbook {
 private final PhantomUses uses=new PhantomUses();
 {charges=100;unique=false;}
 @Override protected boolean usableBy(Hero h){return uses.available();}
 @Override protected int castCost(int id){return 1;}
 @Override public void recharge(Hero h,float t){}
 @Override public String status(){return uses.status();}
 @Override protected void pay(Hero h,int id){uses.spend(this,h);}
 @Override public void storeInBundle(Bundle b){super.storeInBundle(b);uses.store(b);}
 @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);uses.restore(b);}
}
