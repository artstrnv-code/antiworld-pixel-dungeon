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
        if(Dungeon.isChallenged(com.shatteredpixel.shatteredpixeldungeon.Challenges.CHEST_MADNESS))return;
        if(l instanceof MirrorLevel||l instanceof VoidLevel||l instanceof MiningLevel||l instanceof VaultLevel||l instanceof LastShopLevel)return;
        boolean structural=l.regionalStructure!=null;
        // Scripted arenas and quest maps are left intact; only freshly generated loot is packed.
        if(!structural&&(Dungeon.bossLevel()||!(l instanceof RegularLevel||l instanceof RatCityLevel||l instanceof AncientSewerLevel)))return;
        ArrayList<Heap> ordinary=new ArrayList<>();
        boolean[] reachable=accessible(l);
        for(Heap h:l.heaps.valueList()){
            Room room=RegionalRooms.at(l,h.pos);
            if(room instanceof com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.CommunityRoom)continue;
            if((h.type==Heap.Type.HEAP||h.type==Heap.Type.CHEST)&&!h.items.isEmpty()&&reachable[h.pos]&&!h.haunted&&!h.hidden&&!h.autoExplored
                    &&!l.isRegionalSpecial(h.pos)&&!l.regionalSupplyTypes.containsKey(h.pos)
                    &&!(room instanceof com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.SpecialRoom)
                    &&!(room instanceof com.shatteredpixel.shatteredpixeldungeon.levels.rooms.secret.SecretRoom)
                    &&l.passable[h.pos]&&!l.solid[h.pos]&&!l.pit[h.pos]&&!l.avoid[h.pos]&&l.getTransition(h.pos)==null&&l.traps.get(h.pos)==null){ordinary.add(h);}
            else pack(h,room);
        }
        // Prefer room cells, then preserve deterministic placement across seeds. No RNG is consumed.
        ordinary.sort((a,b)->{int x=rank(l,a.pos),y=rank(l,b.pos);return x==y?Integer.compare(a.pos,b.pos):Integer.compare(x,y);});
        int[] positions=new int[ordinary.size()],sizes=new int[ordinary.size()],ranks=new int[ordinary.size()];
        for(int i=0;i<ordinary.size();i++){Heap h=ordinary.get(i);positions[i]=h.pos;sizes[i]=h.items.size();ranks[i]=rank(l,h.pos);}
        int[] destination=LootPackingPlan.plan(positions,sizes,ranks,l.width());
        for(int i=0;i<ordinary.size();i++)if(destination[i]==i)ordinary.get(i).type=Heap.Type.CHEST;
        for(int i=0;i<ordinary.size();i++)if(destination[i]!=i){Heap from=ordinary.get(i),to=ordinary.get(destination[i]);to.items.addAll(from.items);from.items.clear();l.heaps.remove(from.pos);}

    }
    private static int rank(Level l,int c){Room r=RegionalRooms.at(l,c);return r instanceof com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.StandardRoom?0:1;}
    /** Open-door reachability only: never move a key or consumable behind a lock. */
    private static boolean[] accessible(Level l){
        boolean[] seen=new boolean[l.length()];java.util.ArrayDeque<Integer> q=new java.util.ArrayDeque<>();int start=l.entrance();if(start<0||start>=seen.length)return seen;seen[start]=true;q.add(start);
        while(!q.isEmpty()){int c=q.remove();int x=c%l.width(),y=c/l.width();for(int dy=-1;dy<=1;dy++)for(int dx=-1;dx<=1;dx++){
            if(dx==0&&dy==0||x+dx<0||x+dx>=l.width()||y+dy<0||y+dy>=l.height())continue;int n=c+dx+dy*l.width();
            if(seen[n]||l.pit[n]||l.solid[n]&&l.map[n]!=Terrain.DOOR||!l.passable[n]&&l.map[n]!=Terrain.DOOR||l.map[n]==Terrain.RED_DOOR||l.map[n]==Terrain.LOCKED_DOOR||l.map[n]==Terrain.CRYSTAL_DOOR)continue;
            seen[n]=true;q.add(n);
        }}return seen;
    }
    public static void packRoom(Level l,Room room){
        for(Heap h:l.heaps.valueList())if(room.inside(l.cellToPoint(h.pos)))pack(h,room);
    }
    private static void pack(Heap h,Room room){
        if(h.type!=Heap.Type.HEAP||h.items.isEmpty()||room instanceof com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.CommunityRoom)return;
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
