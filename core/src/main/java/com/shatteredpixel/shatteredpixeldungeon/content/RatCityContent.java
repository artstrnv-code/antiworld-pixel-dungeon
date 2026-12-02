// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.content;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.levels.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.secret.RatKingRoom;
import com.shatteredpixel.shatteredpixeldungeon.routes.*;
import com.shatteredpixel.shatteredpixeldungeon.tiles.CustomTilemap;
import com.shatteredpixel.shatteredpixeldungeon.items.RatDream;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.IceShards;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.brews.Superfrost;

/** Rat City replaces the prison, not the dungeon depth. All links have stable arrival anchors. */
public final class RatCityContent {
    public static final int BRANCH=RatCityTopology.BRANCH;
    public static final String REGION=RatCityTopology.REGION, ENTRY=RatCityTopology.ENTRY, RETURN=RatCityTopology.RETURN,
            CAVES=RatCityTopology.CAVES, CAVES_RETURN=RatCityTopology.CAVES_RETURN, BOSS=RatCityTopology.BOSS;
    private RatCityContent() {}
    public static String floor(int depth){return RatCityTopology.floor(depth);}
    public static String up(int depth){return RatCityTopology.up(depth);}
    public static String down(int depth){return RatCityTopology.down(depth);}
    public static void register() {
        RouteGame.registerRegion(REGION);
        RegionGeneration.registerConnection(BRANCH,com.shatteredpixel.shatteredpixeldungeon.levels.rooms.connection.BridgeRoom::new);
        for (int d=6; d<=10; d++) {
            RouteGame.registerFloor(new RouteRegistry.Floor<>(floor(d),REGION,new RouteRegistry.Address(d,BRANCH),
                    d==10,d==6,d==10?RatCityBossLevel::new:RatCityTownLevel::new));
        }
        for(RouteRegistry.Route r:RatCityTopology.routes())RouteGame.registerRoute(r);
        RouteGame.registerBoss(BOSS,floor(10));
        RouteGame.registerLocalFall(floor(10));
        RouteGame.registerMainProgressionBranch(BRANCH);
        RouteGame.registerEntryMigration("sewers.5",RatCityContent::ensureEntrance);
        RouteGame.registerArrivalHook("caves.11",RatCityContent::prepareCavesArrival);
        RouteGame.registerPlacement("sewers.5",RatCityContent::ensureEntrance);
        ContentGame.registerCraftedItem("item.rat_dream",RatDream.class);
        ContentGame.registerCraftedItem("item.ice_shards",IceShards.class);
        ContentGame.registerCraftedItem("item.superfrost",Superfrost.class);
        ContentGame.registerCraftedItem("item.rat_cheese",com.shatteredpixel.shatteredpixeldungeon.items.food.RatCheese.class);
        ContentGame.registerCraftedItem("item.rat_flute",com.shatteredpixel.shatteredpixeldungeon.items.spells.RatFlute.class);
        ContentGame.registerCraftedItem("item.rat_potion",com.shatteredpixel.shatteredpixeldungeon.items.potions.brews.RatPotion.class);
    }
    /** Works on old saves too: the room's persisted decoration records its location even if the king moved. */
    public static void ensureEntrance(Level level) {
        if (ContentGame.editorOff("branch.rat") || !ContentGame.enabled() || !(level instanceof SewerBossLevel) || Dungeon.depth!=5 || Dungeon.branch!=0) return;
        for (LevelTransition t:level.transitions) if (ENTRY.equals(t.forkRoute)) return;
        for (CustomTilemap tile:level.customTiles) if (tile instanceof RatKingRoom.RatKingRoomDeco) {
            for(int y=0;y<tile.tileH;y++) for(int x=0;x<tile.tileW;x++) {
                // Outer ring, not the carpet or pillow. Keep the native treasure and NPC intact.
                if(x!=0 && x!=tile.tileW-1 && y!=0 && y!=tile.tileH-1) continue;
                int p=tile.tileX+x+(tile.tileY+y)*level.width();
                if((level.map[p]!=Terrain.EMPTY && level.map[p]!=Terrain.ICE) || level.findMob(p)!=null || level.transitions.stream().anyMatch(t->t.inside(level.cellToPoint(p)))) continue;
                Level.set(p,Terrain.EXIT,level);
                RouteGame.anchor(RouteGame.place(level,p,ENTRY),"rat_city.door");
                return;
            }
        }
    }
    /** The ordinary Caves staircase remembers which chapter the player actually arrived from. */
    public static void prepareCavesArrival(Level level,LevelTransition source) {
        if(Dungeon.branch!=0 || Dungeon.depth!=11 || source==null) return;
        LevelTransition t=level.getTransition(LevelTransition.Type.REGULAR_ENTRANCE);
        if(t==null || t.type!=LevelTransition.Type.REGULAR_ENTRANCE) return;
        if(CAVES.equals(source.forkRoute)) {
            RouteGame.anchor(t,"REGULAR_ENTRANCE");
            if(t.forkRoute==null) RouteGame.bind(level,t,CAVES_RETURN);
        } else if(source.forkRoute==null && source.type==LevelTransition.Type.REGULAR_EXIT
                && CAVES_RETURN.equals(t.forkRoute)) {
            t.forkRoute=null; t.destDepth=10; t.destBranch=0;
            t.destType=LevelTransition.Type.REGULAR_EXIT;
        }
    }
}
