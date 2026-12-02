// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.routes;
import java.util.*;
/** Stable branch IDs and directed transitions. Future continuation is not a registered destination yet. */
public final class RatCityTopology {
    public static final int BRANCH=2;
    public static final String REGION="rat_city", ENTRY="rat_city.enter", RETURN="rat_city.return",
        CAVES="rat_city.to_caves", CAVES_RETURN="rat_city.from_caves", BOSS="multirat";
    private RatCityTopology(){}
    public static String floor(int d){return REGION+"."+d;}
    public static String up(int d){return REGION+".up."+d;}
    public static String down(int d){return REGION+".down."+d;}
    public static List<RouteRegistry.Route> routes(){
        ArrayList<RouteRegistry.Route> r=new ArrayList<>();
        r.add(new RouteRegistry.Route(ENTRY,"sewers.5",floor(6),"entry",RouteRegistry.Direction.DESCEND,c -> c.event("boss.goo") || c.event("boss.ice_golem")));
        r.add(new RouteRegistry.Route(RETURN,floor(6),"sewers.5","rat_city.door",RouteRegistry.Direction.ASCEND,RouteRegistry.always()));
        for(int d=6;d<10;d++){
            r.add(new RouteRegistry.Route(down(d),floor(d),floor(d+1),"entry",RouteRegistry.Direction.DESCEND,RouteRegistry.always()));
            r.add(new RouteRegistry.Route(up(d+1),floor(d+1),floor(d),"exit",RouteRegistry.Direction.ASCEND,RouteRegistry.always()));
        }
        r.add(new RouteRegistry.Route(CAVES,floor(10),"caves.11","REGULAR_ENTRANCE",RouteRegistry.Direction.DESCEND,RouteRegistry.after("boss.multirat")));
        r.add(new RouteRegistry.Route(CAVES_RETURN,"caves.11",floor(10),"exit",RouteRegistry.Direction.ASCEND,RouteRegistry.after("boss.multirat")));
        return r;
    }
}
