package com.shatteredpixel.shatteredpixeldungeon.content;
import com.watabou.utils.*;
import com.watabou.noosa.Game;
import java.util.*;
/** Profile data is separate from saved runs. */
public final class ParadiseProfile {
 private static final String FILE="fork-paradise.dat";
 public static synchronized Bundle read(){try{return FileUtils.fileExists(FILE)?FileUtils.bundleFromFile(FILE):new Bundle();}catch(Exception e){Game.reportException(e);return new Bundle();}}
 public static synchronized void save(Bundle b){try{FileUtils.bundleToFile(FILE,b);}catch(Exception e){Game.reportException(e);}}
 public static synchronized void statue(String hero){Bundle b=read();List<String> s=new ArrayList<>();if(b.contains("statues"))s.addAll(Arrays.asList(b.getStringArray("statues")));if(s.size()>=36)return;s.add(hero);b.put("statues",s.toArray(new String[0]));save(b);}
 public static String[] statues(){Bundle b=read();return b.contains("statues")?b.getStringArray("statues"):new String[0];}
 public static int mode(String id){return read().getInt("mode."+id);}
 public static synchronized void mode(String id,int n){Bundle b=read();b.put("mode."+id,n);save(b);}
}
