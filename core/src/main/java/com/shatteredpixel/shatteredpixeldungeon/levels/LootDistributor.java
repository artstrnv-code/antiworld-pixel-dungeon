// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.levels;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.items.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.builders.RegionalBuilder;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.RegionalRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.RegionalRooms;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.watabou.utils.Random;
import java.util.ArrayList;

/** Generation-only placement. Runtime drops, player drops and existing saves are untouched. */
public final class LootDistributor {
    private LootDistributor(){}
    public static void supply(Level l,RegionalBuilder.Layout layout,Item item){
        boolean[] reachable=DungeonValidator.accessible(l,layout);ArrayList<Integer> cells=new ArrayList<>();
        for(int c=0;c<reachable.length;c++)if(reachable[c]&&!layout.protectedCell(c)&&!l.isRegionalSpecial(c)&&safe(l.map[c])&&l.heaps.get(c)==null&&l.findMob(c)==null&&l.traps.get(c)==null&&l.plants.get(c)==null)cells.add(c);
        if(cells.isEmpty())throw new IllegalStateException("no accessible supply chest");
        int c=Random.element(cells);l.drop(item,c).type=Heap.Type.CHEST;
        if(l.heaps.get(c)==null)throw new IllegalStateException("required supply blocked: "+item.getClass().getSimpleName());
        layout.supplyCells.add(c);layout.reserveCell(c);l.regionalSupplyTypes.put(c,item.getClass());
    }
    /** Move 76% of ordinary loot containers indoors, without touching puzzle supplies. */
    public static void cityLoot(Level l,RegionalBuilder.Layout layout){
        ArrayList<Heap> ordinary=new ArrayList<>();ArrayList<Integer> indoors=new ArrayList<>();
        for(RegionalBuilder.Chamber r:layout.rooms)for(int y=r.y;y<r.y+r.h;y++)for(int x=r.x;x<r.x+r.w;x++){
            int c=layout.cell(x,y);if(safe(l.map[c])&&!layout.protectedCell(c)&&l.findMob(c)==null&&l.traps.get(c)==null&&l.plants.get(c)==null)indoors.add(c);
        }
        int existing=0;for(Heap h:l.heaps.valueList())if(!layout.supplyCells.contains(h.pos)&&!l.isRegionalSpecial(h.pos)&&(h.type==Heap.Type.HEAP||h.type==Heap.Type.CHEST)){
            ordinary.add(h);if(inHouse(layout,h.pos))existing++;
        }
        int needed=Math.max(0,Math.round(ordinary.size()*.76f)-existing);indoors.removeIf(c->l.heaps.get(c)!=null);
        Random.shuffle(ordinary);Random.shuffle(indoors);
        for(Heap h:ordinary){if(needed==0||indoors.isEmpty())break;if(inHouse(layout,h.pos))continue;
            int to=indoors.remove(indoors.size()-1);l.heaps.remove(h.pos);h.pos=to;l.heaps.put(to,h);needed--;
        }
    }
    private static boolean inHouse(RegionalBuilder.Layout l,int c){for(RegionalBuilder.Chamber r:l.rooms)if(c%l.width>=r.x&&c%l.width<r.x+r.w&&c/l.width>=r.y&&c/l.width<r.y+r.h)return true;return false;}
    private static boolean safe(int t){return t==Terrain.EMPTY||t==Terrain.EMPTY_DECO||t==Terrain.GRASS||t==Terrain.EMPTY_SP||t==Terrain.WATER;}
    public static void packGenerated(Level l){
        if(l instanceof MirrorLevel||l instanceof VoidLevel||l instanceof MiningLevel||l instanceof VaultLevel||l instanceof LastShopLevel)return;
        boolean structural=l.regionalStructure!=null;
        // Scripted arenas and quest maps are left intact; only freshly generated loot is packed.
        if(!structural&&(Dungeon.bossLevel()||!(l instanceof RegularLevel||l instanceof RatCityLevel)))return;
        for(Heap h:l.heaps.valueList())pack(h,RegionalRooms.at(l,h.pos));
    }
    public static void packRoom(Level l,Room room){
        for(Heap h:l.heaps.valueList())if(room.inside(l.cellToPoint(h.pos)))pack(h,room);
    }
    private static void pack(Heap h,Room room){
        if(h.type!=Heap.Type.HEAP||h.items.isEmpty())return;
        if(room instanceof RegionalRoom){
            RegionalRoom.Kind k=((RegionalRoom)room).kind();boolean scenic=true;
            for(Item item:h.items){
                if(k==RegionalRoom.Kind.SLAUGHTER&&item instanceof com.shatteredpixel.shatteredpixeldungeon.items.food.MysteryMeat)continue;
                if(k==RegionalRoom.Kind.GOLD_VEIN&&(item instanceof Gold||item instanceof com.shatteredpixel.shatteredpixeldungeon.items.quest.DarkGold))continue;
                scenic=false;break;
            }
            if(scenic)return;
        }
        h.type=Heap.Type.CHEST;
    }
}
