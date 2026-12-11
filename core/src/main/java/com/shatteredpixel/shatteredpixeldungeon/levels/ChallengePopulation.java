package com.shatteredpixel.shatteredpixeldungeon.levels;

import com.shatteredpixel.shatteredpixeldungeon.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Shopkeeper;
import com.shatteredpixel.shatteredpixeldungeon.items.*;
import com.shatteredpixel.shatteredpixeldungeon.items.keys.*;
import com.watabou.utils.Random;
import java.util.ArrayList;

/** Called once for newly generated levels, never for runtime drops or restoration. */
public final class ChallengePopulation {
    private ChallengePopulation() {}
    public static java.util.HashSet<Integer> supplyCells(Level l){return new java.util.HashSet<>(l.regionalSupplyTypes.keySet());}
    public static void finish(Level level, java.util.Set<Integer> supplies) {
        if (!Dungeon.isChallenged(Challenges.CHEST_MADNESS | Challenges.CROOKED_SHOPS)) return;
        Random.pushGenerator(Dungeon.seedCurDepth() ^ 0x531fa62bL);
        try {
            boolean[] reachable = reachable(level);
            if (Dungeon.isChallenged(Challenges.CHEST_MADNESS)) pack(level, reachable, supplies);
            if (Dungeon.isChallenged(Challenges.CROOKED_SHOPS)) shop(level, reachable);
        } finally { Random.popGenerator(); }
    }
    private static boolean[] reachable(Level l) {
        boolean[] seen = new boolean[l.length()];
        java.util.ArrayDeque<Integer> queue = new java.util.ArrayDeque<>();
        int start=l.entrance(); if(start<0||start>=seen.length)return seen;
        seen[start]=true;queue.add(start);
        while(!queue.isEmpty()) {
            int c=queue.remove();
            for(int dy=-1;dy<=1;dy++)for(int dx=-1;dx<=1;dx++) {
                int x=c%l.width()+dx,y=c/l.width()+dy;
                if(x<0||x>=l.width()||y<0||y>=l.height())continue;
                int n=y*l.width()+x,t=l.map[n];
                if(seen[n]||l.pit[n]||t==Terrain.LOCKED_DOOR||t==Terrain.CRYSTAL_DOOR||t==Terrain.RED_DOOR||(!l.passable[n]&&t!=Terrain.DOOR)||l.solid[n]&&t!=Terrain.DOOR)continue;
                seen[n]=true;queue.add(n);
            }
        }
        return seen;
    }
    private static boolean free(Level l,int c) {
        return l.insideMap(c)&&l.passable[c]&&!l.solid[c]&&!l.pit[c]&&!l.avoid[c]&&l.heaps.get(c)==null&&l.findMob(c)==null&&l.getTransition(c)==null&&l.traps.get(c)==null&&l.plants.get(c)==null&&!l.isRegionalSpecial(c);
    }
    private static void pack(Level l, boolean[] reachable, java.util.Set<Integer> supplies) {
        ArrayList<Heap> candidates=new ArrayList<>();
        for(Heap h:new ArrayList<>(l.heaps.valueList())) {
            if(h.items.isEmpty()||h.type!=Heap.Type.HEAP&&h.type!=Heap.Type.CHEST)continue;
            h.type=Heap.Type.CHEST;
            // Keep existing puzzle/quest supplies and keys accessible, and do not move property.
            if(supplies.contains(h.pos)||!reachable[h.pos]||h.haunted||h.hidden||h.autoExplored||l.isRegionalSpecial(h.pos)||l.getTransition(h.pos)!=null)continue;
            com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room room=com.shatteredpixel.shatteredpixeldungeon.levels.rooms.RegionalRooms.at(l,h.pos);
            if(room instanceof com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.SpecialRoom||room instanceof com.shatteredpixel.shatteredpixeldungeon.levels.rooms.secret.SecretRoom)continue;
            boolean key=false;for(Item i:h.items)if(i instanceof Key||i.unique){key=true;break;}
            if(!key) {
                candidates.add(h);
                while(h.items.size()>1) {
                    int target=-1;
                    for(int c=0;c<reachable.length;c++)if(reachable[c]&&free(l,c)&&com.shatteredpixel.shatteredpixeldungeon.levels.rooms.RegionalRooms.at(l,c)==room&&(target<0||l.distance(c,h.pos)<l.distance(target,h.pos)))target=c;
                    if(target<0)break;
                    Heap split=new Heap();split.pos=target;split.type=Heap.Type.CHEST;split.items.add(h.items.removeLast());l.heaps.put(target,split);candidates.add(split);
                }
            }
        }
        Random.shuffle(candidates);
        int[] rolls=new int[candidates.size()];for(int i=0;i<rolls.length;i++)rolls[i]=Random.Int(100);
        int[] links=ChestDependencyGenerator.predecessors(rolls);
        for(int i=0;i<rolls.length;i++) {
            Heap h=candidates.get(i);
            int type=ChestDependencyGenerator.type(rolls[i],links[i]>=0);
            if(type!=0) {
                Heap predecessor=candidates.get(links[i]);
                // Put the matching key in an earlier chest, which is independently openable.
                h.type=type==1?Heap.Type.LOCKED_CHEST:Heap.Type.CRYSTAL_CHEST;
                h.challengeLockId=i+1;
                predecessor.items.addFirst(h.requiredKey());
            }
        }
    }
    private static boolean openArea(Level l,int c){
        int t=l.map[c];
        if(t==Terrain.DOOR||t==Terrain.OPEN_DOOR||t==Terrain.HIGH_GRASS||t==Terrain.FURROWED_GRASS||t==Terrain.ATTRACTION_RUNE||t==Terrain.PEDESTAL||t==Terrain.REACTOR_WASTE||t==Terrain.ELECTROMEN||t==Terrain.GRAVITY_FLUID||com.shatteredpixel.shatteredpixeldungeon.content.FloodAPI.at(l,c)!=null)return false;
        int cardinal=0;
        for(int n:new int[]{c-1,c+1,c-l.width(),c+l.width()})if(l.insideMap(n)&&l.passable[n]&&!l.solid[n]&&!l.pit[n])cardinal++;
        return cardinal>=3;
    }
    private static void shop(Level l, boolean[] reachable) {
        for(Mob m:l.mobs)if(m instanceof Shopkeeper)return;
        // Scripted levels retain their geometry. Carve only a wholly unused wall pocket.
        boolean[] walls=new boolean[l.length()],access=new boolean[l.length()];
        for(int c=0;c<l.length();c++){
            walls[c]=l.insideMap(c)&&l.map[c]==Terrain.WALL&&!l.isRegionalSpecial(c)&&l.getTransition(c)==null;
            access[c]=reachable[c]&&free(l,c)&&openArea(l,c)&&l.map[c]!=Terrain.WATER&&!(l.map[c]>=Terrain.STASIS_WATER&&l.map[c]<=Terrain.ANCIENT_SLUDGE);
        }
        ChallengeShopAnnex.Plan plan=ChallengeShopAnnex.find(l.width(),l.height(),walls,access,l.entrance());
        if(plan==null)return; // Never break a boss arena or a required route to force a shop.
        com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.ChallengeShopRoom room=new com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.ChallengeShopRoom();
        room.left=plan.x;room.top=plan.y;room.right=plan.x+plan.size-1;room.bottom=plan.y+plan.size-1;
        room.connected.put(null,new com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room.Door(plan.door%l.width(),plan.door/l.width()));
        ArrayList<Integer> cells=new ArrayList<>();
        for(int y=room.top+1;y<room.bottom;y++)for(int x=room.left+1;x<room.right;x++){int c=x+y*l.width();Level.set(c,Terrain.EMPTY_SP,l);cells.add(c);}
        Level.set(plan.door,Terrain.DOOR,l);l.cleanWalls();
        int stand=(room.left+room.right)/2+(room.top+room.bottom)/2*l.width();cells.remove(Integer.valueOf(stand));
        Shopkeeper keeper=new Shopkeeper();keeper.markChallengeMerchant();keeper.pos=stand;l.mobs.add(keeper);
        cells.sort((a,b)->Integer.compare(l.distance(a,keeper.pos),l.distance(b,keeper.pos)));
        ArrayList<Item> stock=room.challengeStock();
        for(Item item:stock){if(cells.isEmpty())break;int c=cells.remove(0);Heap h=l.drop(item,c);if(l.heaps.get(c)==h)h.type=Heap.Type.FOR_SALE;}
        l.regionalSpecials.add(room);
    }
}
