package com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.*;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.PathFinder;
public class ScrollOfUndergroundWaters extends ExoticScroll {
 {icon=ItemSpriteSheet.Icons.GNOME_WATERS;}
 private boolean valid(int p){Level l=Dungeon.level;return l.insideMap(p)&&(l.map[p]==Terrain.EMPTY||l.map[p]==Terrain.EMPTY_DECO||l.map[p]==Terrain.EMPTY_SP)&&l.getTransition(p)==null&&l.heaps.get(p)==null&&l.traps.get(p)==null&&(Actor.findChar(p)==null||p==curUser.pos);}
 @Override public void doRead(){int p=curUser.pos;if(!valid(p)){p=-1;for(int off:PathFinder.NEIGHBOURS8)if(valid(curUser.pos+off)){p=curUser.pos+off;break;}}
  if(p<0){GLog.w(Messages.get(this,"no_space"));return;}detach(curUser.belongings.backpack);Level.set(p,Terrain.WELL);GameScene.updateMap(p);GameScene.add(Blob.seed(p,1,WaterOfAwareness.class));identify();readAnimation();
 }
}
