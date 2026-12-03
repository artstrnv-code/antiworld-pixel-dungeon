package com.shatteredpixel.shatteredpixeldungeon.routes;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
public class RouteGame {
 public static final RouteRegistry<Level> graph=new RouteRegistry<>();
 public static final RouteRun run=new RouteRun(x->true);
 public static String current;
 public static java.util.List<RouteRegistry.Floor<Level>> floors(){return graph.floors();}
 public static RouteRegistry.Context context(){return run;}
 public static RouteRegistry.Floor<Level> floor(int d,int b){return graph.floor(new RouteRegistry.Address(d,b));}
 public static RouteRegistry.Floor<Level> floor(String id){return graph.floor(id);}
 public static RouteRegistry.Floor<Level> currentFloor(){return floor(current);}
 public static boolean hasRegion(String id){return graph.regions().contains(id);}
 public static boolean hasBoss(String id){return graph.hasBoss(id);}
 public static void registerBoss(String id,String floor){graph.registerBoss(id,floor);}
}
