// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.content;
import com.watabou.noosa.audio.Music;
import java.util.Map;
/** Single registry for custom regional and boss loops. */
public final class RegionMusic {
    private static final Map<String,String[]> TRACKS = Map.of(
        "frozen_sewers", new String[]{"frozen_sewers", "ice_golem"},
        "rat_city", new String[]{"rat_city", "multirat"},
        "gehenna", new String[]{"gehenna_prison", "harikoto"},
        "dinosaur_caves", new String[]{"dinosaur_caves", "breeding_machine_boss"},
        "dwarf_server", new String[]{"dwarf_server", "dwarf_server_boss"},
        "shadow_zone", new String[]{"shadow_zone", null},
        "gnome_mines", new String[]{"gnome_mines", "gnome_wizard_boss"});
    private RegionMusic(){}
    public static void play(String region,boolean boss){String[] t=TRACKS.get(region);if(t!=null && t[boss?1:0]!=null)Music.INSTANCE.play("music/apd_"+t[boss?1:0]+".ogg",true);}
}
