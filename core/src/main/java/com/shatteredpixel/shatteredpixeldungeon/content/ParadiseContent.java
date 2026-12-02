package com.shatteredpixel.shatteredpixeldungeon.content;
import com.shatteredpixel.shatteredpixeldungeon.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.*;
import com.shatteredpixel.shatteredpixeldungeon.routes.*;
import com.shatteredpixel.shatteredpixeldungeon.meta.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.watabou.noosa.Game;
/** Secret one-floor route and permanent content-editor unlock. */
public final class ParadiseContent {
 public static final int BRANCH=4, DEPTH=21;
 public static final String FLOOR="paradise.1", ENTER="paradise.enter", EDITOR="feature.paradise_editor";
 public static void register(){
  RouteGame.registerRegion("paradise");
  RouteGame.registerFloor(new RouteRegistry.Floor<Level>(FLOOR,"paradise",new RouteRegistry.Address(DEPTH,BRANCH),false,false,ParadiseLevel::new));
  RouteGame.registerRoute(new RouteRegistry.Route(ENTER,ForgeContent.floor(20),FLOOR,"entry",RouteRegistry.Direction.DESCEND,RouteRegistry.after("boss."+ForgeContent.BOSS)));
  RouteGame.registerLocalFall(FLOOR);
  for(String e:new String[]{"paradise_strength","paradise_agility","paradise_peace"})RouteGame.registerEnding(new RouteRegistry.Ending(e,RouteRegistry.after("paradise.wish."+e)));
  MetaGame.registerUnlock(new MetaProgress.Unlock(EDITOR,e->e.id.equals("ending.paradise_agility")));

 }
 public static void enter(Hero h,ForgeBossLevel l){
  Game.runOnRenderThread(()->{if(Dungeon.level!=l||!h.isAlive()||l.map[h.pos]!=Terrain.INDOR_DREAM)return;
   l.transitions.removeIf(t->ENTER.equals(t.forkRoute));
   LevelTransition t=RouteGame.place(l,h.pos,ENTER);RouteGame.activate(h,t);
  });
 }
 public static void finish(String id){if("paradise_peace".equals(id))Badges.unlock(Badges.Badge.PARADISE_PEACE);RouteGame.recordEvent("paradise.wish."+id);RouteGame.finish(id,ParadiseLevel.class);}
}
