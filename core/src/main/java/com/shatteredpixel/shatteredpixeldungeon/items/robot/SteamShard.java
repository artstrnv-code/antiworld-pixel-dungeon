package com.shatteredpixel.shatteredpixeldungeon.items.robot;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndBag;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
public class SteamShard extends RobotReward {
    {image=ItemSpriteSheet.STEAM_SHARD;}
    private boolean allowed(Hero h,Item i){return i instanceof MeleeWeapon&&!(i instanceof WeldedWeapon)&&!i.isEquipped(h)&&h.belongings.contains(i);}
    protected void use(Hero h){select(h,null);}
    private void select(Hero h,MeleeWeapon first){GameScene.selectItem(new WndBag.ItemSelector(){public String textPrompt(){return Messages.get(SteamShard.class,first==null?"first":"second");}public boolean itemSelectable(Item i){return i!=first&&allowed(h,i);}public void onSelect(Item i){if(i==null||!allowed(h,i))return;if(first==null){select(h,(MeleeWeapon)i);return;}if(!h.ready||!allowed(h,first)||!h.belongings.contains(SteamShard.this))return;MeleeWeapon a=(MeleeWeapon)first.detach(h.belongings.backpack),b=(MeleeWeapon)i.detach(h.belongings.backpack);WeldedWeapon w=new WeldedWeapon();w.set(a,b);if(!w.collect())com.shatteredpixel.shatteredpixeldungeon.Dungeon.level.drop(w,h.pos);consume(h);}});}
}
