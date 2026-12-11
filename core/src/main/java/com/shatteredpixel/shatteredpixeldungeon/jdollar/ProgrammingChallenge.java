// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.jdollar;

import com.shatteredpixel.shatteredpixeldungeon.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.PortableJDollarTerminal;
import com.shatteredpixel.shatteredpixeldungeon.jpm.JpmInterpreter;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.scenes.*;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndBag;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndJDollar;
import com.watabou.noosa.Game;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicReference;

/** Owns the portable terminal's worker. The worker never mutates game state: each
 * capability is a request executed by the render thread when the hero can act. */
public final class ProgrammingChallenge {
    private ProgrammingChallenge(){}
    private static volatile Session active;
    private static final ThreadLocal<Boolean> PERMITTED=new ThreadLocal<>();
    private static WndBag.ItemSelector itemSelector;
    private static Level selectorLevel;
    private static CellSelector.Listener cellListener;
    private static Level cellLevel;
    // Scoped native confirmation, only while an explicit script selection is being executed.
    private static boolean autoUpgradeSelection;
    public static boolean autoUpgradeSelection(){return authorized()&&autoUpgradeSelection;}
    static void selectItemForScript(Item item){
        if(!authorized())throw new IllegalArgumentException("script selection not authorized");
        autoUpgradeSelection=true;try{selectItem(item);}finally{autoUpgradeSelection=false;}
    }
    public static boolean enabled(){return Dungeon.isChallenged(Challenges.PROGRAMMING);}
    public static boolean authorized(){return Boolean.TRUE.equals(PERMITTED.get());}
    public static boolean manualAllowed(){return !enabled()||authorized();}
    public static boolean itemAllowed(Item item){return item instanceof PortableJDollarTerminal||manualAllowed();}
    public static boolean running(){return active!=null;}
    /** Optional session-local protection, including the final step of native actions. */
    public static boolean avoidsKnownTrap(Hero hero,int cell){
        Session s=active;
        return s!=null&&s.hero==hero&&s.avoidTraps&&JDollarGameAPI.knownActiveTrap(Dungeon.level,cell);
    }
    public static boolean paused(){Session s=active;return s!=null&&s.paused;}
    public static void resume(){Session s=active;if(s!=null)s.resume();}
    public static void giveTerminal(Hero h){if(enabled()&&h.belongings.getItem(PortableJDollarTerminal.class)==null)new PortableJDollarTerminal().collect(h.belongings.backpack);}
    public static String savedSource(){return SPDSettings.getString("apd_portable_jdollar", "", JDollarCompiler.MAX_SOURCE);}
    public static void saveSource(String source){SPDSettings.put("apd_portable_jdollar",source);}
    public static boolean stop(){
        Session s=active;if(s==null)return false;active=null;s.cancel();itemSelector=null;selectorLevel=null;cellListener=null;cellLevel=null;return true;
    }
    /** Keep scripts across ordinary transitions, but never across leaving a run. */
    public static void sceneChanged(){if(!(Game.scene() instanceof GameScene)&&!(Game.scene() instanceof InterlevelScene)&&!(Game.scene() instanceof AlchemyScene))stop();}
    public static void start(String source){
        stop();if(!enabled()||Dungeon.hero==null||!Dungeon.hero.isAlive())return;
        Session s=new Session(Dungeon.hero,source);active=s;s.start();
    }
    public static void update(boolean windowOpen){
        Session s=active;if(s==null)return;
        if(!enabled()||Dungeon.hero!=s.hero||!s.hero.isAlive()){stop();return;}
        if(Game.switchingScene()||!(Game.scene() instanceof GameScene))return;
        // A pending selector belongs to its original floor, not a newly loaded scene.
        if(selectorLevel!=null&&selectorLevel!=Dungeon.level){itemSelector=null;selectorLevel=null;}
        if(cellLevel!=null&&cellLevel!=Dungeon.level){cellListener=null;cellLevel=null;}
        if(s.paused||windowOpen||!s.hero.ready||!Actor.isCurrentOrIdle(s.hero)||s.hero.curAction!=null)return;
        if(s.result!=null){
            active=null;itemSelector=null;selectorLevel=null;cellListener=null;cellLevel=null;
            WndJDollar.portableResult(s.source,s.compiled,s.lines,s.markdown,s.result);return;
        }
        FutureTask<?> request=s.pending.getAndSet(null);
        if(request!=null){PERMITTED.set(true);try{request.run();}finally{PERMITTED.remove();}}
    }
    /** Intercept only an item selector requested by a J$ action. Other windows retain native behavior. */
    public static boolean captureItemSelector(WndBag.ItemSelector selector){
        if(!enabled()||!authorized()||active==null)return false;itemSelector=selector;selectorLevel=Dungeon.level;return true;
    }
    static boolean selectingItem(){return itemSelector!=null&&selectorLevel==Dungeon.level;}
    static void selectItem(Item item){
        if(!selectingItem())throw new IllegalArgumentException("no pending item selection");
        WndBag.ItemSelector selector=itemSelector;
        if(item!=null&&!selector.itemSelectable(item))throw new IllegalArgumentException("item is not selectable");
        itemSelector=null;selectorLevel=null;selector.onSelect(item);
    }
    /** The program owns its selector; ordinary ready()/cancel() cannot steal it. */
    public static boolean captureCellSelector(CellSelector.Listener listener){
        if(!enabled()||!authorized()||active==null)return false;
        if(cellListener!=null&&cellListener!=listener)cellListener.onSelect(null);
        cellListener=listener;cellLevel=Dungeon.level;return true;
    }
    public static boolean selectCell(Integer cell){
        if(!authorized()||cellListener==null||cellLevel!=Dungeon.level)return false;
        CellSelector.Listener listener=cellListener;cellListener=null;cellLevel=null;listener.onSelect(cell);return true;
    }
    static final class Session {
        final Hero hero;final String source;final JDollarEnvironment environment;
        final AtomicReference<FutureTask<?>> pending=new AtomicReference<>();
        final List<String> lines=new ArrayList<>();final List<Boolean> markdown=new ArrayList<>();
        volatile boolean cancelled,paused,avoidTraps;private final Object pauseLock=new Object();volatile JpmInterpreter.Result result;String compiled="";Thread worker;
        Session(Hero hero,String source){this.hero=hero;this.source=source;environment=new JDollarGameAPI(this).environment();}
        void checkpoint(){if(cancelled||Thread.currentThread().isInterrupted()||active!=this)throw new JDollarRuntime.Abort("execution stopped");}
        void start(){worker=new Thread(()->{
            try{compiled=JDollarCompiler.compile(source,environment);result=JDollarRuntime.runCompiled(compiled,environment,text->log(text,true),text->log(text,false));}
            catch(RuntimeException ex){result=new JpmInterpreter.Result("",ex.getMessage(),0,null);}
        },"APD J$ script");worker.setDaemon(true);worker.start();}
        void log(String text,boolean md){lines.add(text);markdown.add(md);}
        /** Pause on a ready hero turn. The worker keeps its VM stack, frames and budget. */
        void pause(){
            request(()->{paused=true;WndJDollar.showPause();return null;});
            synchronized(pauseLock){while(paused&&!cancelled){try{pauseLock.wait();}catch(InterruptedException e){Thread.currentThread().interrupt();throw new JDollarRuntime.Abort("execution stopped");}}}
            checkpoint();
        }
        void resume(){synchronized(pauseLock){paused=false;pauseLock.notifyAll();}}
        void cancel(){cancelled=true;resume();FutureTask<?> task=pending.getAndSet(null);if(task!=null)task.cancel(false);if(worker!=null)worker.interrupt();}
        <T> T request(Callable<T> work){
            checkpoint();FutureTask<T> task=new FutureTask<>(work);
            if(!pending.compareAndSet(null,task))throw new IllegalStateException("request already queued");
            try{return task.get();}
            catch(InterruptedException|CancellationException ex){throw new JDollarRuntime.Abort("execution stopped");}
            catch(ExecutionException ex){Throwable cause=ex.getCause();if(cause instanceof RuntimeException)throw (RuntimeException)cause;throw new IllegalArgumentException(cause.getMessage(),cause);}
        }
    }
}
