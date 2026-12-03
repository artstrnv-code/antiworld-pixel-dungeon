// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.content;
import com.shatteredpixel.shatteredpixeldungeon.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.*;
import com.shatteredpixel.shatteredpixeldungeon.tiles.*;
import com.shatteredpixel.shatteredpixeldungeon.items.SealedBubble;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.utils.Random;
import java.util.*;
/** Flooding is an environmental layer; it does not replace puzzle terrain or route addresses. */
public final class FloodAPI {
    private FloodAPI(){}
    public static boolean enabled(){return Dungeon.isChallenged(Challenges.FLOODED);}
    public static boolean underwater(Level l){return l!=null&&(enabled()||l instanceof CityOfTearsLevel);}
    public static TearsSurface at(Level l,int c){for(CustomTilemap t:l.customTiles)if(t instanceof TearsSurface&&((TearsSurface)t).cell(l)==c)return (TearsSurface)t;return null;}
    public static boolean breathable(Level l,int c){TearsSurface t=at(l,c);return t!=null&&(t.kind==TearsSurface.COLUMN||t.kind==TearsSurface.POCKET);}
    public static void occupy(Level l,Char ch){if(ch!=Dungeon.hero||!ch.isAlive()||!enabled()||l instanceof CityOfTearsLevel)return;TearsSurface t=at(l,ch.pos);if(t==null)return;TearsOxygen air=Buff.affect(ch,TearsOxygen.class);if(breathable(l,ch.pos))air.change(TearsRules.OXYGEN);else if(t.kind==TearsSurface.SMALL){air.change(TearsRules.SMALL);t.remove(l);}}
    private static boolean walk(Level l,int c){return l.insideMap(c)&&!l.pit[c]&&(l.passable[c]||l.map[c]==Terrain.DOOR||l.map[c]==Terrain.LOCKED_DOOR||l.map[c]==Terrain.SECRET_DOOR);}
    private static boolean safe(Level l,int c){return walk(l,c)&&l.passable[c]&&!l.solid[c]&&l.traps.get(c)==null&&l.getTransition(c)==null&&l.findMob(c)==null&&l.plants.get(c)==null&&l.heaps.get(c)==null&&at(l,c)==null;}
    private static void place(Level l,int c,int kind){TearsSurface t=new TearsSurface(kind);t.pos(c,l);l.customTiles.add(t);}
    /** Multi-source BFS ensures nearby permanent air throughout connected ordinary terrain. */
    public static void generate(Level l){if(!enabled()||l instanceof CityOfTearsLevel)return;
        Random.pushGenerator(Dungeon.seedCurDepth()^0x44af25L);
        try {
            ArrayList<Integer> free=new ArrayList<>();for(int c=0;c<l.length();c++)if(safe(l,c))free.add(c);
            if(free.isEmpty())return;
            boolean[] walkable=new boolean[l.length()], eligible=new boolean[l.length()];
            for(int c=0;c<l.length();c++)walkable[c]=walk(l,c);
            for(int c:free)eligible[c]=true;
            for(int c:FloodLayout.columns(l.width(),l.height(),walkable,eligible,l.entrance(),12)){place(l,c,TearsSurface.COLUMN);free.remove(Integer.valueOf(c));}
            for(CustomTilemap t:new ArrayList<>(l.customTiles))if(t instanceof TearsSurface&&((TearsSurface)t).kind==TearsSurface.COLUMN){int c=((TearsSurface)t).cell(l);for(int d:new int[]{1,-1,l.width(),-l.width()}){int n=c+d;if(free.contains(n)&&safe(l,n)){place(l,n,TearsSurface.COLUMN);free.remove(Integer.valueOf(n));break;}}}
            Random.shuffle(free);int small=Math.min(free.size(),Math.max(4,free.size()/28));for(int i=0;i<small;i++)place(l,free.get(i),TearsSurface.SMALL);
            if(free.size()>small)l.drop(new SealedBubble(),free.get(small));
        } finally {Random.popGenerator();}
    }
}
