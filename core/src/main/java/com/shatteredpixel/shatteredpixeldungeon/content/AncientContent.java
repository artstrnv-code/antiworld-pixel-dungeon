package com.shatteredpixel.shatteredpixeldungeon.content;
import com.shatteredpixel.shatteredpixeldungeon.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.elixirs.ElixirOfFeatherFall;
import com.shatteredpixel.shatteredpixeldungeon.levels.*;
import com.shatteredpixel.shatteredpixeldungeon.routes.*;
/** First chapter of a six-region route. Depth addresses continue from the prison. */
public final class AncientContent {
    public static final int BRANCH=66,FIRST=11,LAST=40;
    public static final String REGION="ancient_sewers",ENTRY="ancient.enter",RETURN="ancient.return",BOSS="sleeping_vampire",FUTURE="ancient.future";
    private AncientContent(){}
    public static String region(int d){return d<=15?REGION:d<=20?"ancient_prison":d<=25?"great_mines":d<=30?"walking_city":d<=35?"paradise_city":"enchanted_desert";}
    public static String floor(int d){return region(d)+"."+d;}
    public static String up(int d){return "ancient.up."+d;}
    public static String down(int d){return "ancient.down."+d;}
    private static void route(String id,String from,String to,String anchor,boolean ascend){RouteGame.registerRoute(new RouteRegistry.Route(id,from,to,anchor,ascend?RouteRegistry.Direction.ASCEND:RouteRegistry.Direction.DESCEND,!ascend&&from.equals(floor(15))?RouteRegistry.after("boss."+BOSS):!ascend&&from.equals(floor(20))?RouteRegistry.after("boss.ancient_chimera"):!ascend&&from.equals(floor(25))?RouteRegistry.after("boss.great_autominer"):!ascend&&from.equals(floor(30))?RouteRegistry.after("boss.walking_castle"):!ascend&&from.equals(floor(35))?RouteRegistry.after("boss.betrayer"):RouteRegistry.always()));}
    public static void register(){
        RouteGame.registerRegion(REGION);RouteGame.registerRegion("ancient_prison");RouteGame.registerRegion("great_mines");RouteGame.registerRegion("walking_city");RouteGame.registerRegion("paradise_city");RouteGame.registerRegion("enchanted_desert");
        for(int d=FIRST;d<=LAST;d++){
            final int depth=d;
            RouteGame.registerFloor(new RouteRegistry.Floor<Level>(floor(d),region(d),new RouteRegistry.Address(d,BRANCH),d%5==0,false,()->depth==15?new AncientSewerBossLevel():depth==20?new AncientPrisonLevel.Arena():depth==25?new GreatMinesLevel.Arena():depth<15?new AncientSewerLevel():depth<20?new AncientPrisonLevel():depth<25?new GreatMinesLevel():depth<30?new WalkingCityLevel():depth==30?new WalkingCastleLevel():depth<35?new ParadiseCityLevel():depth==35?new BetrayerLevel():new FinalDesertLevel()));
            RouteGame.registerLocalFall(floor(d));
        }
        route(ENTRY,"prison.10",floor(FIRST),"entry",false);
        route(RETURN,floor(FIRST),"prison.10","REGULAR_EXIT",true);
        for(int d=FIRST;d<LAST;d++){route(down(d),floor(d),floor(d+1),"entry",false);route(up(d+1),floor(d+1),floor(d),"exit",true);}
        RouteGame.registerBoss(BOSS,floor(15));RouteGame.registerBoss("ancient_chimera",floor(20));RouteGame.registerBoss("great_autominer",floor(25));RouteGame.registerBoss("walking_castle",floor(30));RouteGame.registerBoss("betrayer",floor(35));RouteGame.registerBoss("ancient_djinn",floor(40));
    }
    public static boolean tryMask(Hero hero,com.shatteredpixel.shatteredpixeldungeon.items.TengusMask mask){
        if(Dungeon.level instanceof GehennaBossLevel?!(mask instanceof com.shatteredpixel.shatteredpixeldungeon.items.DemonMask):mask.getClass()!=com.shatteredpixel.shatteredpixeldungeon.items.TengusMask.class)return false;
        if(Dungeon.branch!=0||Dungeon.depth!=10||Dungeon.level.locked||!((Dungeon.level instanceof PrisonBossLevel&&RouteGame.context().event("boss.tengu"))||(Dungeon.level instanceof GehennaBossLevel&&RouteGame.context().event("boss.harikoto"))))return false;
        if(hero.buff(Levitation.class)==null&&hero.buff(ElixirOfFeatherFall.FeatherBuff.class)==null&&hero.buff(Cosmolite.class)==null)return false;
        return RouteGame.activateItemRoute(hero,ENTRY);
    }
}
