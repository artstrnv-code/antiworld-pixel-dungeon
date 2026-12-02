package com.watabou.utils;
import java.util.*;
public class Bundle {
 private final Map<String,Object> data=new HashMap<>();
 public void put(String k,int v){data.put(k,v);} public void put(String k,boolean v){data.put(k,v);}
 public void put(String k,String[] v){data.put(k,v.clone());} public boolean contains(String k){return data.containsKey(k);}
 public int getInt(String k){return (Integer)data.get(k);} public boolean getBoolean(String k){return (Boolean)data.get(k);}
 public String[] getStringArray(String k){return ((String[])data.get(k)).clone();}
}
