package com.shatteredpixel.shatteredpixeldungeon.items.scrolls;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.EquipableItem;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.watabou.utils.Random;
import java.util.ArrayList;
public class ScrollOfKnowledge extends Scroll {
 {icon=ItemSpriteSheet.Icons.GNOME_KNOWLEDGE;}
 @Override public void doRead(){
  detach(curUser.belongings.backpack);
  for(LevelTransition t:Dungeon.level.transitions)if(t.type==LevelTransition.Type.REGULAR_EXIT||t.type==LevelTransition.Type.BRANCH_EXIT){int p=t.cell();Dungeon.level.mapped[p]=true;GameScene.updateMap(p);GameScene.updateFog(p,1);}
  ArrayList<Item> pool=new ArrayList<>();for(Item i:curUser.belongings)if((i instanceof EquipableItem||i instanceof Wand)&&!i.cursedKnown)pool.add(i);Random.shuffle(pool);
  for(int n=0;n<Math.min(3,pool.size());n++){Item i=pool.get(n);i.cursedKnown=true;GLog.i(Messages.get(this,i.cursed?"cursed_item":"safe_item",i.name()));}
  identify();updateQuickslot();readAnimation();
 }
}
