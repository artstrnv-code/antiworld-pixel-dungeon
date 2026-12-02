package com.shatteredpixel.shatteredpixeldungeon.content;
public class ParadiseProfile {
 public static final java.util.Map<String,Integer> modes=new java.util.HashMap<>();
 public static int mode(String id){return modes.getOrDefault(id,0);}
}
