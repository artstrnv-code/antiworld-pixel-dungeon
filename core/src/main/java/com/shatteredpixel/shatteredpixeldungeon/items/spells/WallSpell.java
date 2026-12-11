package com.shatteredpixel.shatteredpixeldungeon.items.spells;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

public class WallSpell extends Spell {
 {image=ItemSpriteSheet.PAIN_HASH;}
 @Override protected void onCast(Hero h){GameScene.selectCell(new CellSelector.Listener(){public String prompt(){return "#";}public void onSelect(Integer c){if(c==null||!Dungeon.level.insideMap(c)||!h.belongings.contains(WallSpell.this))return;if(Dungeon.level instanceof com.shatteredpixel.shatteredpixeldungeon.levels.WalkingCastleLevel&&(Dungeon.level.getTransition(c)!=null||com.shatteredpixel.shatteredpixeldungeon.actors.Actor.findChar(c)!=null))return;detach(h.belongings.backpack);Level.set(c,Terrain.WALL);GameScene.updateMap(c);Dungeon.observe();h.spendAndNext(1);}});}
}
