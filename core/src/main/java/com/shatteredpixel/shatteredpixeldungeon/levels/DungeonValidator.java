// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.levels;

import com.shatteredpixel.shatteredpixeldungeon.levels.builders.RegionalBuilder;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.keys.IronKey;

/** Validates the actual painted main route, excluding optional annexes.
 * Ordinary closed doors are traversable; locked/secret doors are not assumed open. */
public final class DungeonValidator {
    private DungeonValidator(){}
    public static boolean[] accessible(Level l,RegionalBuilder.Layout layout){
        boolean[] seen=new boolean[l.length()];int[] q=new int[l.length()];int head=0,tail=0;
        if(!walkable(l,layout,layout.entry))return seen;
        seen[layout.entry]=true;q[tail++]=layout.entry;
        while(head<tail){int c=q[head++];for(int n:new int[]{c-1,c+1,c-l.width(),c+l.width()})if(n>=0&&n<seen.length&&!seen[n]&&walkable(l,layout,n)){seen[n]=true;q[tail++]=n;}}
        return seen;
    }
    private static boolean walkable(Level l,RegionalBuilder.Layout a,int c){return a.open[c]&&(Terrain.flags[l.map[c]]&Terrain.PASSABLE)!=0;}
    /** Supply heaps cannot be behind a lock, missing, or on an inaccessible island.
     * Keys are addressed to the current depth AND branch. */
    public static void requireSupplies(Level l,RegionalBuilder.Layout a){
        requireMainRoute(l,a);
        boolean[] seen=accessible(l,a);int keys=0,locks=0;
        for(int c:a.supplyCells){
            Heap h=l.heaps.get(c);
            if(!seen[c]||h==null||h.type!=Heap.Type.CHEST||h.items.isEmpty())throw new IllegalStateException("missing or unreachable puzzle supplies");
            Class<? extends Item> expected=l.regionalSupplyTypes.get(c);
            if(expected==null||h.items.stream().noneMatch(expected::isInstance))throw new IllegalStateException("puzzle supply replaced or removed");
            for(Item item:h.items)if(item instanceof IronKey&&((IronKey)item).belongsTo(Dungeon.depth,Dungeon.branch))keys+=item.quantity();
        }
        for(int t:l.map)if(t==Terrain.LOCKED_DOOR)locks++;
        if(keys<locks)throw new IllegalStateException("insufficient accessible iron keys: "+keys+" / "+locks);
    }
    public static void requireMainRoute(Level l,RegionalBuilder.Layout a){
        boolean[] seen=accessible(l,a);
        if(!seen[a.exit])throw new IllegalStateException("unreachable exit after painting");
        for(RegionalBuilder.Annex r:a.required)if(!seen[r.approach])throw new IllegalStateException("unreachable annex door");
        for(int c=0;c<seen.length;c++)if(a.open[c]&&!seen[c])throw new IllegalStateException("disconnected ordinary floor");
    }
}
