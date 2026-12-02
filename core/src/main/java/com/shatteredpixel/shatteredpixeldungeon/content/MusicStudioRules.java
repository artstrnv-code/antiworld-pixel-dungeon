package com.shatteredpixel.shatteredpixeldungeon.content;
import java.util.*;
/** Pure rules shared by the persistent studio and regression tests. */
public final class MusicStudioRules {
 private MusicStudioRules(){}
 public static List<Integer> remaining(String[] tracks,Set<String> opened){List<Integer> result=new ArrayList<>();for(int i=0;i<tracks.length;i++)if(!opened.contains(tracks[i]))result.add(i);return result;}
 public static final int COMPLETE_GOLD=800;
}
