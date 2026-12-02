package com.shatteredpixel.shatteredpixeldungeon.content;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.watabou.utils.Bundle;
import com.watabou.utils.FileUtils;
import com.watabou.utils.Random;
import com.watabou.noosa.Game;
import java.util.*;
import java.io.IOException;
/** Stable music IDs, independent of run save and display order. */
public final class MusicStudio {
 private MusicStudio(){}
 public static final String[] TRACKS={
  "apd_breeding_machine_boss",
  "apd_dinosaur_caves",
  "apd_dwarf_server",
  "apd_dwarf_server_boss",
  "apd_frozen_sewers",
  "apd_gehenna_prison",
  "apd_gnome_mines",
  "apd_gnome_wizard_boss",
  "apd_harikoto",
  "apd_ice_golem",
  "apd_mirror_room",
  "apd_multirat",
  "apd_rat_city",
  "apd_shadow_zone",
  "apd_you_phase1",
  "apd_you_phase2",
  "caves_1",
  "caves_2",
  "caves_3",
  "caves_boss",
  "caves_boss_finale",
  "caves_tense",
  "city_1",
  "city_2",
  "city_3",
  "city_boss",
  "city_boss_finale",
  "city_tense",
  "halls_1",
  "halls_2",
  "halls_3",
  "halls_boss",
  "halls_boss_finale",
  "halls_tense",
  "prison_1",
  "prison_2",
  "prison_3",
  "prison_boss",
  "prison_tense",
  "sewers_1",
  "sewers_2",
  "sewers_3",
  "sewers_boss",
  "sewers_tense",
  "theme_1",
  "theme_2",
  "theme_finale"
 };
 private static final String FILE="fork-music-studio.dat";
 private static final Set<String> opened=new LinkedHashSet<>();
 private static boolean loaded,studio;
 public static final int COMPLETE=-1,ERROR=-2;
 private static synchronized boolean load(){if(loaded)return true;if(!FileUtils.fileExists(FILE)){loaded=true;return true;}try{Bundle b=FileUtils.bundleFromFile(FILE);studio=b.getBoolean("studio");if(b.contains("tracks"))opened.addAll(Arrays.asList(b.getStringArray("tracks")));loaded=true;return true;}catch(IOException|RuntimeException e){Game.reportException(e);return false;}}
 public static synchronized boolean available(){return load()&&studio;}
 public static synchronized boolean unlocked(int index){return load()&&opened.contains(TRACKS[index]);}
 public static synchronized int count(){int n=0;for(int i=0;i<TRACKS.length;i++)if(unlocked(i))n++;return n;}
 public static int icon(int index){return ItemSpriteSheet.MUSIC_RECORD_FIRST+index;}
 public static String path(int index){return "music/"+TRACKS[index]+".ogg";}
 public static String title(int index){String key="windows.wndmusicstudio.track_"+TRACKS[index];String text=com.shatteredpixel.shatteredpixeldungeon.messages.Messages.get(key);return com.shatteredpixel.shatteredpixeldungeon.messages.Messages.NO_TEXT_FOUND.equals(text)?TRACKS[index].replace("apd_","APD: ").replace('_',' '):text;}
 /** Returns track index, COMPLETE for 800 gold, or ERROR (do not consume the guitar). */
 public static synchronized int reward(){if(!load())return ERROR;List<Integer> remaining=MusicStudioRules.remaining(TRACKS,opened);if(remaining.isEmpty())return COMPLETE;
  int index=Random.element(remaining);Set<String> next=new LinkedHashSet<>(opened);next.add(TRACKS[index]);Bundle b=new Bundle();b.put("studio",true);b.put("tracks",next.toArray(new String[0]));
  try{FileUtils.bundleToFile(FILE,b);}catch(IOException|RuntimeException e){Game.reportException(e);return ERROR;}
  opened.add(TRACKS[index]);studio=true;return index;
 }
}
