package com.shatteredpixel.shatteredpixeldungeon.content;
import java.util.*;
/** Fixed corpus coverage, shuffled independently of map positions. Floor 38/39 share a deterministic seed. */
public final class ProphecyCoverageAPI {
 private ProphecyCoverageAPI(){}
 public static int[] selection(long seed,int floor){ArrayList<Integer> ids=new ArrayList<>();for(int i=0;i<54;i++)ids.add(i);ArrayList<Integer> extra=new ArrayList<>();for(int i=54;i<68;i++)extra.add(i);Random r=new Random(seed);Collections.shuffle(extra,r);ids.addAll(extra.subList(0,6));Collections.shuffle(ids,r);int start=floor==38?0:24,end=floor==38?24:60;return ids.subList(start,end).stream().mapToInt(Integer::intValue).toArray();}
}
