package com.shatteredpixel.shatteredpixeldungeon.content;
import com.shatteredpixel.shatteredpixeldungeon.levels.*;
import com.shatteredpixel.shatteredpixeldungeon.routes.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
/** The next five floors in the Rat City route. Future branches stay reserved. */
public final class ForgeContent {
 public static final String REGION="wish_forge",ENTER="wish_forge.enter",RETURN="wish_forge.return",BOSS="indor_smith";
 private ForgeContent(){}
 public static String floor(int d){return REGION+"."+d;} public static String down(int d){return REGION+".down."+d;} public static String up(int d){return REGION+".up."+d;}
 public static void register(){RouteGame.registerRegion(REGION);for(int d=16;d<=20;d++){RouteGame.registerFloor(new RouteRegistry.Floor<>(floor(d),REGION,new RouteRegistry.Address(d,RatCityContent.BRANCH),d==20,false,d==20?ForgeBossLevel::new:ForgeLevel::new));RouteGame.registerLocalFall(floor(d));}
 RouteGame.registerRoute(new RouteRegistry.Route(ENTER,GnomeContent.floor(15),floor(16),"entry",RouteRegistry.Direction.DESCEND,RouteRegistry.after("boss.gnome_wizard")));
 RouteGame.registerRoute(new RouteRegistry.Route(RETURN,floor(16),GnomeContent.floor(15),"exit",RouteRegistry.Direction.ASCEND,RouteRegistry.always()));
 for(int d=16;d<20;d++){RouteGame.registerRoute(new RouteRegistry.Route(down(d),floor(d),floor(d+1),"entry",RouteRegistry.Direction.DESCEND,RouteRegistry.always()));RouteGame.registerRoute(new RouteRegistry.Route(up(d+1),floor(d+1),floor(d),"exit",RouteRegistry.Direction.ASCEND,RouteRegistry.always()));}
 RouteGame.registerBoss(BOSS,floor(20));RouteGame.registerEntryMigration(GnomeContent.floor(15),l->{for(LevelTransition t:l.transitions)if("gnome_mines.future".equals(t.forkReserved)){t.forkReserved=null;RouteGame.anchor(RouteGame.bind(l,t,ENTER),"exit");}});
 }
}
