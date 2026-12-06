package com.shatteredpixel.shatteredpixeldungeon.items.wands;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.PhantomUses;
import com.shatteredpixel.shatteredpixeldungeon.scenes.*;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.watabou.utils.Bundle;
import java.util.ArrayList;
public class PhantomMagicMissile extends WandOfMagicMissile {
 private final PhantomUses uses=new PhantomUses();
 {defaultAction=AC_ZAP;bones=false;identify(false);}
 @Override public boolean isUpgradable(){return false;}
 @Override public void charge(com.shatteredpixel.shatteredpixeldungeon.actors.Char owner){}
 @Override public void charge(com.shatteredpixel.shatteredpixeldungeon.actors.Char owner,float scale){}
 @Override public ArrayList<String> actions(Hero h){ArrayList<String> a=super.actions(h);if(uses.available()&&!a.contains(AC_ZAP))a.add(AC_ZAP);return a;}
 @Override public void execute(Hero h,String action){if(!AC_ZAP.equals(action)){super.execute(h,action);return;}if(!uses.available())return;GameScene.selectCell(new CellSelector.Listener(){public void onSelect(Integer c){if(c==null||c==h.pos||!h.belongings.contains(PhantomMagicMissile.this))return;if(new com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica(h.pos,c,collisionProperties(c)).collisionPos==h.pos)return;h.busy();castEffectFromSpell(h,c,()->{uses.spend(PhantomMagicMissile.this,h);h.spendAndNext(1);});}public String prompt(){return Messages.get(com.shatteredpixel.shatteredpixeldungeon.items.Item.class,"prompt");}});}
 @Override public String status(){return uses.status();}
 @Override public void storeInBundle(Bundle b){super.storeInBundle(b);uses.store(b);}
 @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);uses.restore(b);}
}
