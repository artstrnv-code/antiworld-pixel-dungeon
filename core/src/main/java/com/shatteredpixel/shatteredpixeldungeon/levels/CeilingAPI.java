package com.shatteredpixel.shatteredpixeldungeon.levels;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.*;
import com.shatteredpixel.shatteredpixeldungeon.journal.Bestiary;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;
import java.util.*;
/** Ceiling inhabitants are not ground actors until the ambush triggers. */
public final class CeilingAPI {
    public static final int RAT=1,SLIME=2;
    private final java.util.LinkedHashMap<Integer,Integer> hidden=new java.util.LinkedHashMap<>();
    public boolean contains(int p){return hidden.containsKey(p);}
    public void add(int p,int type){hidden.put(p,type);}
    public static boolean free(Level l,int p){return l.insideMap(p)&&l.passable[p]&&!l.solid[p]&&!l.pit[p]&&l.getTransition(p)==null&&Actor.findChar(p)==null&&l.findMob(p)==null&&!l.isRegionalSpecial(p);}
    public static ArrayList<Integer> cells(Level l,int center,int radius){ArrayList<Integer> result=new ArrayList<>();for(int p=0;p<l.length();p++)if(l.distance(center,p)<=radius&&free(l,p))result.add(p);return result;}
    public static boolean summon(Level l,Mob m,int p){if(!free(l,p))return false;m.pos=p;m.state=m.HUNTING;GameScene.add(m,1f);return true;}
    public void trigger(Level l,int hero){
        for(Map.Entry<Integer,Integer> e:new ArrayList<>(hidden.entrySet())){
            int p=e.getKey(),kind=e.getValue();if(l.distance(p,hero)>1)continue;
            if(kind==RAT){int dest=p;if(!free(l,dest)){ArrayList<Integer> nearby=cells(l,p,1);if(nearby.isEmpty())continue;dest=Random.element(nearby);}if(summon(l,new AncientMobs.FloorRat(),dest)){hidden.remove(p);Bestiary.setSeen(AncientMobs.CeilingRat.class);Bestiary.countEncounter(AncientMobs.CeilingRat.class);}}
            else {ArrayList<Integer> options=cells(l,p,Math.max(l.width(),l.height()));Random.shuffle(options);if(options.size()<3)continue;hidden.remove(p);Bestiary.setSeen(AncientMobs.CeilingSlime.class);Bestiary.countEncounter(AncientMobs.CeilingSlime.class);for(int i=0;i<3;i++)summon(l,new Slime(),options.get(i));}
        }
    }
    public void store(Bundle b){int[] pairs=new int[hidden.size()*2];int i=0;for(Map.Entry<Integer,Integer> e:hidden.entrySet()){pairs[i++]=e.getKey();pairs[i++]=e.getValue();}b.put("ancient_ceiling",pairs);}
    public void restore(Bundle b){hidden.clear();if(b.contains("ancient_ceiling")){int[] pairs=b.getIntArray("ancient_ceiling");for(int i=0;i+1<pairs.length;i+=2)add(pairs[i],pairs[i+1]);}}
}
