package com.shatteredpixel.shatteredpixeldungeon.content;
import com.shatteredpixel.shatteredpixeldungeon.*;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.levels.*;
import com.shatteredpixel.shatteredpixeldungeon.routes.RouteGame;
import com.watabou.utils.*;
import java.util.*;
/** Upward loot is delivered intact, unlike the native chasm-drop queue. */
public final class ReverseGravityAPI {
    private ReverseGravityAPI(){}
    private static final Map<Integer,ArrayList<Item>> pending=new LinkedHashMap<>();
    public static void reset(){pending.clear();}
    public static void lift(Item item){int d=Dungeon.depth-1,b=Dungeon.branch;if(b==AncientContent.BRANCH&&Dungeon.depth==AncientContent.FIRST)b=0;if(RouteGame.floor(d,b)==null)return;pending.computeIfAbsent(Dungeon.droppedKey(d,b),k->new ArrayList<>()).add(item);}
    public static void arrive(){ArrayList<Item> list=pending.remove(Dungeon.droppedKey(Dungeon.depth,Dungeon.branch));if(list==null)return;
        Level l=Dungeon.level;for(Item item:list){int best=-1;for(int c=0;c<l.length();c++)if(l.insideMap(c)&&l.passable[c]&&!l.solid[c]&&!l.pit[c]&&!l.avoid[c]&&l.getTransition(c)==null&&l.heaps.get(c)==null&&(best<0||l.distance(c,Dungeon.hero.pos)<l.distance(best,Dungeon.hero.pos)))best=c;l.drop(item,best<0?l.entrance():best);}}
    public static void store(Bundle b){int[] keys=new int[pending.size()];int i=0;for(int key:pending.keySet()){keys[i++]=key;b.put("ancient_up_"+key,pending.get(key));}b.put("ancient_up_keys",keys);}
    public static void restore(Bundle b){reset();if(b.contains("ancient_up_keys"))for(int key:b.getIntArray("ancient_up_keys")){ArrayList<Item> list=new ArrayList<>();for(Bundlable v:b.getCollection("ancient_up_"+key))if(v instanceof Item)list.add((Item)v);pending.put(key,list);}}
}
