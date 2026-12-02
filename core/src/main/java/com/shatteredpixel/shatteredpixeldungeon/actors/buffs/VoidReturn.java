package com.shatteredpixel.shatteredpixeldungeon.actors.buffs;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.content.VoidRouteAPI;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.watabou.utils.Bundle;
/** Carry a recovered item through the forced transition; never duplicate or discard it. */
public class VoidReturn extends Buff {
    public Item item;
    @Override public boolean act(){
        if(!VoidRouteAPI.active() || Dungeon.depth==VoidRouteAPI.origin().start+3){
            if(item!=null&&!item.collect())Dungeon.level.drop(item,target.pos).sprite.drop();
            item=null;detach();return true;
        }
        spend(TICK);return true;
    }
    @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("void_return_item",item);}
    @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);item=(Item)b.get("void_return_item");}
}
