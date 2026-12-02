package com.shatteredpixel.shatteredpixeldungeon.content;

import com.shatteredpixel.shatteredpixeldungeon.levels.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.routes.*;

/** Explicit Rat branch continuation, with a terminal ending independent of the Amulet. */
public final class CatacombContent {
    public static final String REGION="barber_catacombs", BOSS="barber", ENDING="barber", ENTER=REGION+".enter", RETURN=REGION+".return";
    private CatacombContent(){}
    public static String floor(int depth){return REGION+"."+depth;}
    public static String down(int depth){return REGION+".down."+depth;}
    public static String up(int depth){return REGION+".up."+depth;}
    public static void register(){
        RouteGame.registerRegion(REGION);
        for(int d=21;d<=25;d++) {RouteGame.registerFloor(new RouteRegistry.Floor<>(floor(d),REGION,new RouteRegistry.Address(d,RatCityContent.BRANCH),d==25,false,d==25?BarberBossLevel::new:CatacombLevel::new));RouteGame.registerLocalFall(floor(d));}
        RouteGame.registerRoute(new RouteRegistry.Route(ENTER,ForgeContent.floor(20),floor(21),"entry",RouteRegistry.Direction.DESCEND,RouteRegistry.after("boss."+ForgeContent.BOSS)));
        RouteGame.registerRoute(new RouteRegistry.Route(RETURN,floor(21),ForgeContent.floor(20),"exit",RouteRegistry.Direction.ASCEND,RouteRegistry.always()));
        for(int d=21;d<25;d++) {RouteGame.registerRoute(new RouteRegistry.Route(down(d),floor(d),floor(d+1),"entry",RouteRegistry.Direction.DESCEND,RouteRegistry.always()));RouteGame.registerRoute(new RouteRegistry.Route(up(d+1),floor(d+1),floor(d),"exit",RouteRegistry.Direction.ASCEND,RouteRegistry.always()));}
        RouteGame.registerBoss(BOSS,floor(25));RouteGame.registerEnding(new RouteRegistry.Ending(ENDING,RouteRegistry.after("boss."+BOSS)));
        RouteGame.registerEntryMigration(ForgeContent.floor(20),l->{for(LevelTransition t:l.transitions)if("wish_forge.catacombs_future".equals(t.forkReserved)){t.forkReserved=null; t.type=LevelTransition.Type.REGULAR_EXIT;RouteGame.anchor(RouteGame.bind(l,t,ENTER),"exit");}});
    }
}
