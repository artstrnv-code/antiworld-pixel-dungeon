// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.content;
import com.shatteredpixel.shatteredpixeldungeon.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.*;
import com.shatteredpixel.shatteredpixeldungeon.scenes.*;
import com.watabou.noosa.Game;
import com.watabou.utils.DeviceCompat;
import java.io.IOException;
/** Real-time countdown advances only while the hero awaits input; action hook resets it. */
public final class ReactorTime {
    private static volatile long generation;
    private static long observed;
    private static Level level;
    private static float remaining,glitch;
    private static volatile boolean glitchRequested;
    private static boolean victorySaved;
    private static boolean closing;
    private ReactorTime(){}
    public static void heroAction(Hero h){
        if(!active()||h!=Dungeon.hero||!h.isAlive())return;
        Level l=Dungeon.level;
        // The challenge reuses the clock, not the reactor's environmental turn effects.
        if(l instanceof ReactorLevel && (!(l instanceof ReactorLevel.Arena)||!((ReactorLevel.Arena)l).defeated()))((ReactorLevel)l).nextTurn();
        if(l instanceof ReactorLevel.Arena && !((ReactorLevel.Arena)l).endingDone()){ReactorLevel.Arena a=(ReactorLevel.Arena)l;
            if(a.defeated()&&!a.endingDone()&&a.seconds()==1)glitchRequested=true;
            a.rollTime();
        }generation++;
    }
    public static float interval(Level l){
        if(!(l instanceof ReactorLevel))return 7f;
        if(l instanceof ReactorLevel.Arena && ((ReactorLevel.Arena)l).endingDone())return 7f;
        int base=l instanceof ReactorLevel.Arena?((ReactorLevel.Arena)l).seconds():7;if(l instanceof ReactorLevel.Arena&&((ReactorLevel.Arena)l).defeated())return base;int nearby=0;
        for(Mob m:l.mobs)if(m instanceof ReactorMobs.Temporal&&m.isAlive()&&l.distance(m.pos,Dungeon.hero.pos)<=3)nearby++;
        return Math.max(l instanceof ReactorLevel.Arena&&((ReactorLevel.Arena)l).defeated()?1:2,base-2*nearby);
    }
    public static void beginFinal(ReactorLevel.Arena a){glitchRequested=false;generation++;}
    public static float glitch(){return glitch;}
    /** A completed arena is no longer subject to the finale clock. Other reactor floors remain timed. */
    public static boolean active(){return Dungeon.level != null && (Dungeon.isChallenged(Challenges.TEMPORAL_ANOMALY)
            || (Dungeon.level instanceof ReactorLevel
            && !(Dungeon.level instanceof ReactorLevel.Arena && ((ReactorLevel.Arena)Dungeon.level).endingDone())));}
    public static float remaining(){return Math.max(0,remaining);}
    public static void reset(){level=null;remaining=0;glitch=0;closing=false;glitchRequested=false;victorySaved=false;}
    public static void update(float dt,boolean windowOpen){
        if(!active()||Dungeon.hero==null||!Dungeon.hero.isAlive()){reset();return;}
        Level l=Dungeon.level;
        if(level!=l){level=l;observed=generation;remaining=interval(l);glitch=0;closing=false;glitchRequested=false;victorySaved=false;}
        if(closing)return;
        boolean ending=l instanceof ReactorLevel.Arena&&((ReactorLevel.Arena)l).defeated()&&!((ReactorLevel.Arena)l).endingDone();
        if(ending&&glitch>0){glitch+=Math.min(dt,.25f);if(glitch>=6f)finish((ReactorLevel.Arena)l);return;}
        if(ending&&Dungeon.hero.ready&&Actor.isCurrentOrIdle(Dungeon.hero)){
            if(!victorySaved){try{Dungeon.saveAllChecked();com.shatteredpixel.shatteredpixeldungeon.meta.MetaGame.migrateAlienVictories();com.shatteredpixel.shatteredpixeldungeon.meta.MetaGame.flushChecked();victorySaved=true;}catch(IOException e){ShatteredPixelDungeon.reportException(e);return;}}
            if(glitchRequested){glitch=.01f;return;}
        }
        if(observed!=generation){observed=generation;remaining=interval(l);}
        remaining=Math.min(remaining,interval(l));
        if(windowOpen||!Dungeon.hero.ready||!Actor.isCurrentOrIdle(Dungeon.hero))return;
        remaining-=Math.max(0,dt);
        if(remaining<=0){remaining=interval(l);Dungeon.hero.rest(false);}
    }
    private static void finish(ReactorLevel.Arena arena){
        closing=true;
        try {
            // RouteGame already recorded the boss victory. Commit global rewards before deletion.
            if(!com.shatteredpixel.shatteredpixeldungeon.routes.RouteGame.context().event("boss.last_survivor")
                    && !com.shatteredpixel.shatteredpixeldungeon.routes.RouteGame.bossDefeated("last_survivor"))
                throw new IOException("Reactor victory was not recorded");
            com.shatteredpixel.shatteredpixeldungeon.meta.MetaGame.migrateAlienVictories();
            com.shatteredpixel.shatteredpixeldungeon.meta.MetaGame.flushChecked();
            Badges.saveGlobalChecked(false);com.shatteredpixel.shatteredpixeldungeon.journal.Journal.saveGlobalChecked(false);
            Dungeon.deleteCompletedRun();arena.markEndingDone();
        }catch(IOException e){arena.retryEnding();closing=false;glitch=0;glitchRequested=true;ShatteredPixelDungeon.reportException(e);return;}
        if(DeviceCompat.isDesktop()&&System.getProperty("os.name","").toLowerCase(java.util.Locale.ROOT).contains("win")){
            // The completed slot is already deleted; the original console finale survives the game.
            try{
                java.nio.file.Path script=java.nio.file.Files.createTempFile("APD-ending-",".cmd");
                String text="@echo off\r\nchcp 65001 >nul\r\ncls\r\necho(Привет\r\necho(похоже, что-то пошло не так\r\necho(мир ускорился настолько, что все сбросилось\r\necho(ваши сохранения потеряны, сорян((\r\n";
                java.nio.file.Files.write(script,text.getBytes(java.nio.charset.StandardCharsets.UTF_8));
                new ProcessBuilder("cmd.exe","/d","/c","start","\"APD\"","cmd.exe","/d","/k","call",script.toString()).start();
                Game.instance.finish();return;
            }
            catch(IOException e){ShatteredPixelDungeon.reportException(e);}
        }
        ShatteredPixelDungeon.switchNoFade(ReactorTerminalScene.class);
    }
}
