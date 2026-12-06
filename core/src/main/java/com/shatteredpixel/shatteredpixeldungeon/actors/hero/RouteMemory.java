package com.shatteredpixel.shatteredpixeldungeon.actors.hero;
import java.util.*;
/** Remembers only observed threats and directed steps of the current click. No map or actor access. */
public final class RouteMemory {
    private static final int MEMORY_TURNS=4;
    private final Map<Integer,Integer> lastSeen=new HashMap<>();
    private final Set<Long> edges=new HashSet<>();
    private int goal=-1;
    private boolean override;
    public void newGoal(){goal=-1;edges.clear();}
    public void begin(int target){begin(target,false);}
    public void begin(int target,boolean forced){
        if(goal!=target||override!=forced){goal=target;override=forced;edges.clear();}
    }
    public void observe(int cell,int turn){lastSeen.put(cell,turn);}
    public Set<Integer> threats(int turn,boolean[] visible,Set<Integer> observed){
        Iterator<Map.Entry<Integer,Integer>> it=lastSeen.entrySet().iterator();
        while(it.hasNext()){
            Map.Entry<Integer,Integer> e=it.next();int p=e.getKey();
            if(turn-e.getValue()>MEMORY_TURNS||(p>=0&&p<visible.length&&visible[p]&&!observed.contains(p)))it.remove();
        }
        return new HashSet<>(lastSeen.keySet());
    }
    public boolean accept(int from,int to){return edges.add(((long)from<<32)|(to&0xffffffffL));}
}
