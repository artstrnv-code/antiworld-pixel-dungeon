package com.shatteredpixel.shatteredpixeldungeon.meta;
import java.util.*;
public class MetaGame {
 public static final Set<String> known=new HashSet<>(), opened=new HashSet<>(), events=new HashSet<>();
 public static Set<String> unlockIds(){return known;}
 public static boolean isUnlocked(String id){return opened.contains(id);}
 public static void event(String id){events.add(id);}
}
