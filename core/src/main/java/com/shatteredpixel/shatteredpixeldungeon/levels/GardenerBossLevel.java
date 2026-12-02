// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.levels;
import com.shatteredpixel.shatteredpixeldungeon.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.*;
import com.shatteredpixel.shatteredpixeldungeon.content.TearsContent;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.routes.RouteGame;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndMessage;
import com.shatteredpixel.shatteredpixeldungeon.plants.Plant;
import com.watabou.noosa.Game;
import com.watabou.utils.Bundle;
import java.util.ArrayList;
public class GardenerBossLevel extends GardenersTowerLevel {
    private boolean defeated,showing;
    @Override protected boolean arena(){return true;}
    @Override protected void createMobs(){if(!symbiosis())put(new TearsBosses.Gardener(),p(19,19));}
    @Override protected void createItems(){super.createItems();}
    public void victory(){if(defeated)return;defeated=true;for(Mob m:new ArrayList<>(mobs))if(plantMob(m)||m instanceof com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfRegrowth.Lotus){m.destroy();if(m.sprite!=null)m.sprite.die();}for(Plant p:new ArrayList<>(plants.valueList()))p.wither();for(int c=0;c<length();c++)if(map[c]==Terrain.GRASS||map[c]==Terrain.HIGH_GRASS||map[c]==Terrain.FURROWED_GRASS)Level.set(c,Terrain.EMPTY,this);GameScene.updateMap();unseal();RouteGame.bossDefeated(TearsContent.GARDENER);GameScene.bossSlain();showEnding();}
    public void showEnding(){if(showing||(!defeated&&!symbiosis())||!Dungeon.hero.isAlive())return;showing=true;final String ending=symbiosis()?"garden_symbiosis":"garden_return";Game.runOnRenderThread(()->{if(Dungeon.level!=this)return;GameScene.show(new WndMessage(Messages.get(this,ending)){@Override public void hide(){super.hide();TearsContent.finish(ending);}});});}
    @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("gardener_defeated",defeated);}
    @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);defeated=b.getBoolean("gardener_defeated");}
}
