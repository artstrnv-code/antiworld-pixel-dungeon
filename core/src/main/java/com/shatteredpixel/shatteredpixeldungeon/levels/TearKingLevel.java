// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.levels;
import com.shatteredpixel.shatteredpixeldungeon.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.content.TearsContent;
import com.shatteredpixel.shatteredpixeldungeon.tiles.TearsSurface;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.routes.RouteGame;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.watabou.utils.*;
public class TearKingLevel extends CityOfTearsLevel {
    private boolean defeated,transporting;
    public boolean defeated(){return defeated;}
    public boolean transporting(){return transporting;}
    @Override protected boolean arena(){return true;}
    @Override protected void createMobs(){put(new TearsBosses.King(),p(19,19));}
    @Override protected void createItems(){itemsToSpawn.clear();for(int i=0;i<5;i++){int c=free(1);if(c>=0)surface(c,TearsSurface.SMALL,false);}}
    public void victory(){if(defeated)return;defeated=true;unseal();RouteGame.bossDefeated(TearsContent.KING);GameScene.bossSlain();TearsSurface t=at(exit());if(t!=null)t.remove(this);surface(exit(),TearsSurface.TENTACLE,true);}
    @Override public boolean activateTransition(Hero h,LevelTransition t){if(TearsContent.down(20).equals(t.forkRoute)){if(!defeated||transporting)return false;transporting=true;h.busy();h.sprite.jump(h.pos,h.pos,10,.4f,()->{boolean moved=RouteGame.activate(h,t);transporting=false;if(!moved)h.next();});return false;}return super.activateTransition(h,t);}
    @Override public void occupyCell(Char ch){super.occupyCell(ch);if(ch==Dungeon.hero&&defeated&&ch.pos==exit()&&!transporting){LevelTransition t=getTransition(ch.pos);if(t!=null)activateTransition(Dungeon.hero,t);}}
    @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("king_defeated",defeated);}
    @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);defeated=b.getBoolean("king_defeated");}
}
