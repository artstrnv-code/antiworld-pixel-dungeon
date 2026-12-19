// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.content;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.*;
import com.shatteredpixel.shatteredpixeldungeon.items.Amulet;
import com.shatteredpixel.shatteredpixeldungeon.levels.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.meta.*;
import com.shatteredpixel.shatteredpixeldungeon.routes.*;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import java.util.Locale;
/** Stable alternate route and global class-specific rewards. */
public final class MirrorContent {
    public static final int BRANCH=3, FIRST=21, LAST=25;
    public static final String ENTRY="mirror.enter", BOSS="you", ENDING="mirror", UNLOCK="feature.mirror_room";
    private MirrorContent(){}
    public static String floor(int d){return "mirror."+(d-FIRST+1);}
    public static String down(int d){return "mirror.down."+d;}
    public static String up(int d){return "mirror.up."+d;}
    public static boolean opened(){return ContentGame.enabled() && ContentGame.unlockedForRun(UNLOCK);}
    public static boolean inMirror(){return Dungeon.branch==BRANCH;}
    public static void register(){
        RouteGame.registerRegion("mirror");
        for(int d=FIRST;d<=LAST;d++){
            RouteGame.registerFloor(new RouteRegistry.Floor<Level>(floor(d),"mirror",new RouteRegistry.Address(d,BRANCH),d==LAST,false,d==LAST?MirrorBossLevel::new:MirrorLevel::new));
        }
        RouteGame.registerRoute(new RouteRegistry.Route(ENTRY,"sewers.1",floor(FIRST),"entry",RouteRegistry.Direction.DESCEND,RouteRegistry.always()));
        for(int d=FIRST;d<LAST;d++){
            RouteGame.registerRoute(new RouteRegistry.Route(down(d),floor(d),floor(d+1),"entry",RouteRegistry.Direction.DESCEND,RouteRegistry.always()));
            RouteGame.registerRoute(new RouteRegistry.Route(up(d+1),floor(d+1),floor(d),"exit",RouteRegistry.Direction.ASCEND,RouteRegistry.always()));
        }
        RouteGame.registerLocalFall(floor(LAST));
        RouteGame.registerBoss(BOSS,floor(LAST));
        RouteGame.registerEnding(new RouteRegistry.Ending(ENDING,RouteRegistry.after("boss.you")));
        MetaGame.registerMark(BOSS,"boss.you");
        for(HeroClass hero:HeroClass.publicHeroes()){
            if(hero==HeroClass.TAINTED_WARRIOR||hero==HeroClass.TAINTED_MAGE||hero==HeroClass.TAINTED_ROGUE||hero==HeroClass.TAINTED_HUNTRESS||hero==HeroClass.TAINTED_DUELIST||hero==HeroClass.TAINTED_CLERIC)continue;
            String id="tainted."+hero.name().toLowerCase(Locale.ROOT);
            MetaGame.registerUnlock(MetaProgress.Unlock.forHeroEvent(id,"boss.you",hero.name()));
            Alpha71.ICONS.put(id,ItemSpriteSheet.MIRROR_ROOM);
        }
    }
    /** The question mark is the only button. No item means no effect. */
    public static boolean prompt(Hero hero,LevelTransition t,Runnable enter){
        com.watabou.noosa.Game.runOnRenderThread(()->GameScene.show(new WndOptions((String)null, "", "?"){
            @Override protected void onSelect(int index){
                if(!hero.isAlive() || Dungeon.level.locked || !GiantHeroAPI.touches(hero,t))return;
                Amulet amulet=hero.belongings.getItem(Amulet.class);
                if(amulet==null || amulet.detach(hero.belongings.backpack)==null)return;
                com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AscensionChallenge ascent=hero.buff(com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AscensionChallenge.class);
                if(ascent!=null)ascent.detach();
                com.shatteredpixel.shatteredpixeldungeon.Statistics.amuletObtained=false;
                enter.run();
            }
        }));
        return false;
    }
}
