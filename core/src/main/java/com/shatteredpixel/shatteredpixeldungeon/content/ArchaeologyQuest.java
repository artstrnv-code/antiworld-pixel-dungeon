// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.content;

import com.shatteredpixel.shatteredpixeldungeon.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.LoreFixture;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleeding;
import com.shatteredpixel.shatteredpixeldungeon.levels.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.*;
import com.shatteredpixel.shatteredpixeldungeon.meta.*;
import com.shatteredpixel.shatteredpixeldungeon.routes.*;
import com.shatteredpixel.shatteredpixeldungeon.scenes.*;
import com.shatteredpixel.shatteredpixeldungeon.ui.ActionIndicator;
import com.watabou.noosa.Game;
import com.watabou.utils.Bundle;
import com.watabou.utils.Bundlable;
import com.watabou.utils.Random;
import java.util.ArrayList;

/** Hidden quest state is per run; the real unlock belongs to the global profile. */
public final class ArchaeologyQuest {
    public static final String UNLOCK="secret.archaeologist", EVENT="quest.archaeologist";
    public static final int BRANCH=67, DEPTH=21;
    private static Hero restarting;
    private ArchaeologyQuest(){}
    public static class State implements Bundlable {
        public int stage, touched, originDepth, originBranch, originPos, left,top,right,bottom;
        @Override public void storeInBundle(Bundle b){b.put("stage",stage);b.put("touched",touched);b.put("depth",originDepth);b.put("branch",originBranch);b.put("pos",originPos);b.put("bounds",new int[]{left,top,right,bottom});}
        @Override public void restoreFromBundle(Bundle b){stage=b.getInt("stage");touched=b.getInt("touched");originDepth=b.getInt("depth");originBranch=b.getInt("branch");originPos=b.getInt("pos");int[] a=b.getIntArray("bounds");if(a.length==4){left=a[0];top=a[1];right=a[2];bottom=a[3];}}
    }
    public static void register(){
        RouteGame.registerRegion("archaeology_secret");
        RouteGame.registerFloor(new RouteRegistry.Floor<Level>("archaeology.memory","archaeology_secret",new RouteRegistry.Address(DEPTH,BRANCH),false,false,ArchaeologyMemoryLevel::new));
        MetaGame.registerUnlock(new MetaProgress.Unlock(UNLOCK,e->EVENT.equals(e.id)));
    }
    public static boolean mirrorAccess(){return MetaGame.isEarnedUnlock(UNLOCK)||com.shatteredpixel.shatteredpixeldungeon.debug.DevToolsAPI.unlockAll();}
    public static boolean loreEligible(){return Dungeon.hero!=null&&!Dungeon.daily&&!Dungeon.dailyReplay&&Dungeon.branch!=BRANCH&&Dungeon.scalingDepth()>=16&&!Dungeon.bossLevel();}
    public static void addRoom(ArrayList<Room> rooms){if(loreEligible()&&Random.Int(10)==0)rooms.add(new LoreRoom(Random.Int(3)));}
    public static void onDamage(Hero h,int damage,Object source){
        if(h==null||!h.isAlive()||damage<=0||!(source instanceof Bleeding)||h.archaeologyQuest.stage!=0||h.heroClass==HeroClass.ARCHAEOLOGIST||Dungeon.daily||Dungeon.dailyReplay||(MetaGame.isEarnedUnlock(UNLOCK)&&!Dungeon.debugRun))return;
        for(Mob m:Dungeon.level.mobs)if(m instanceof LoreFixture){LoreFixture fixture=(LoreFixture)m;if(!fixture.insideRoom(Dungeon.level,h.pos))continue;
            State s=h.archaeologyQuest;s.stage=1;s.originDepth=Dungeon.depth;s.originBranch=Dungeon.branch;s.originPos=h.pos;s.left=fixture.left;s.top=fixture.top;s.right=fixture.right;s.bottom=fixture.bottom;
            h.interrupt();h.busy();
            Game.runOnRenderThread(()->{if(h==Dungeon.hero&&h.isAlive()&&s.stage==1&&!Game.switchingScene())travel(DEPTH,BRANCH,-1);});return;
        }
    }
    private static void travel(int depth,int branch,int pos){
        Level.beforeTransition();InterlevelScene.mode=InterlevelScene.Mode.RETURN;InterlevelScene.returnDepth=depth;InterlevelScene.returnBranch=branch;InterlevelScene.returnPos=pos;InterlevelScene.futharkRandomArrival=false;Game.switchScene(InterlevelScene.class);
    }
    public static void touch(Hero h,LoreFixture f){
        if(h!=Dungeon.hero||!h.isAlive()||!f.canInteract(h))return;State s=h.archaeologyQuest;
        if(f.kind==LoreFixture.MEMORY_STATUE&&s.stage==1&&Dungeon.branch==BRANCH){
            if(f.number<0||f.number>2)return;int mask=1<<f.number;s.touched|=mask;f.activated=true;f.refreshSprite();
            if((s.touched&7)==7){startCutscene(h);}
        }else if(f.kind==LoreFixture.RED_SPIKE&&s.stage==3&&Dungeon.depth==s.originDepth&&Dungeon.branch==s.originBranch){
            // A scripted near-death, not a lethal combat hit. No death/resurrection chain.
            h.HP=1;GameScene.flash(0x99FF1111);MetaGame.event(EVENT);s.stage=4;restart(h);
        }
    }
    private static void startCutscene(Hero h){
        h.archaeologyQuest.stage=2;
        try{Dungeon.saveAllChecked();}catch(java.io.IOException ex){ShatteredPixelDungeon.reportException(ex);h.archaeologyQuest.stage=1;return;}
        Game.switchScene(ArchaeologyCutscene.class);
    }
    /** A DEV-only preview cannot mark the quest or change the current run. */
    public static boolean previewCutscene(){
        if(!com.shatteredpixel.shatteredpixeldungeon.debug.DevToolsAPI.canUse())return false;
        return ArchaeologyCutscene.preview();
    }
    public static boolean debugStartQuest(){
        Hero h=Dungeon.hero;
        if(!com.shatteredpixel.shatteredpixeldungeon.debug.DevToolsAPI.canUse()||h.heroClass==HeroClass.ARCHAEOLOGIST)return false;
        for(Mob m:Dungeon.level.mobs)if(m instanceof LoreFixture){
            LoreFixture f=(LoreFixture)m;if(!f.insideRoom(Dungeon.level,h.pos))continue;
            // Test the exact production trigger; do not grant global rewards.
            h.archaeologyQuest=new State();onDamage(h,1,new Bleeding());return h.archaeologyQuest.stage==1;
        }
        return false;
    }
    public static boolean debugRebirth(){
        if(!com.shatteredpixel.shatteredpixeldungeon.debug.DevToolsAPI.canUse())return false;
        restart(Dungeon.hero);return true;
    }
    public static void finishCutscene(){Hero h=Dungeon.hero;if(h==null||h.archaeologyQuest.stage!=2)return;State s=h.archaeologyQuest;s.stage=3;Badges.validateRareInteraction();travel(s.originDepth,s.originBranch,s.originPos);}
    public static boolean resumeCutscene(){return Dungeon.hero!=null&&Dungeon.branch==BRANCH&&Dungeon.hero.archaeologyQuest.stage==2;}
    public static void afterArrival(Level l,Hero h){
        State s=h.archaeologyQuest;if(s.stage!=3||Dungeon.depth!=s.originDepth||Dungeon.branch!=s.originBranch)return;
        for(Mob m:l.mobs)if(m instanceof LoreFixture&&((LoreFixture)m).kind==LoreFixture.RED_SPIKE)return;
        ArrayList<Integer> cells=new ArrayList<>();for(int y=s.top+1;y<s.bottom;y++)for(int x=s.left+1;x<s.right;x++){int c=x+y*l.width();if(c>=0&&c<l.length()&&c!=h.pos&&l.passable[c]&&!l.solid[c]&&!l.pit[c]&&l.findMob(c)==null&&l.heaps.get(c)==null)cells.add(c);}
        Random.shuffle(cells);for(int i=0;i<3&&i<cells.size();i++){LoreFixture f=new LoreFixture(LoreFixture.RED_SPIKE,i);f.pos=cells.get(i);l.mobs.add(f);}
    }
    public static boolean tryRebirth(Hero h){
        if(h==null||h.heroClass==HeroClass.ARCHAEOLOGIST||Dungeon.daily||Dungeon.dailyReplay||!mirrorAccess()||Dungeon.branch!=0||Dungeon.depth!=1||!(Dungeon.level instanceof RegularLevel))return false;
        boolean inside=false;
        for(Room room:((RegularLevel)Dungeon.level).rooms())if(room instanceof MirrorEntranceRoom){
            // Include the doorway, which Room.inside deliberately excludes.
            if(room.inside(Dungeon.level.cellToPoint(h.pos))||((MirrorEntranceRoom)room).entrance()!=null&&Dungeon.level.pointToCell(((MirrorEntranceRoom)room).entrance())==h.pos){inside=true;break;}
        }
        // Older saves may have a saved mirror overlay but lost room metadata.
        if(!inside)for(com.shatteredpixel.shatteredpixeldungeon.tiles.CustomTilemap tile:Dungeon.level.customTiles)
            if(tile instanceof MirrorEntranceRoom.MirrorDeco && tile.tileX==h.pos%Dungeon.level.width() && tile.tileY==h.pos/Dungeon.level.width()){inside=true;break;}
        if(!inside)return false;
        h.HP=1;restart(h);return true;
    }
    private static void restart(Hero h){
        if(restarting==h)return;restarting=h;
        h.interrupt();h.busy();
        // Preserve difficulty/challenge selection; retire only the active slot. Schedule scene change
        // after the current actor/callback finishes, without leaving a dead hero in save data.
        Game.runOnRenderThread(()->{
            if(Dungeon.hero!=h){restarting=null;return;}
            GameScene.endActorThread();
            if(Game.scene() instanceof GameScene&&!((GameScene)Game.scene()).waitForActorThread(4500,true)){
                restarting=null;ShatteredPixelDungeon.reportException(new IllegalStateException("Archaeology restart: actor thread not stopped"));return;
            }
            // Capture before replacing the run. DEV stays DEV even if unlock-all was switched off.
            boolean debug=Dungeon.debugRun;
            try{MetaGame.flushChecked();Dungeon.deleteCompletedRun();}catch(java.io.IOException ex){restarting=null;ShatteredPixelDungeon.reportException(ex);return;}
            com.shatteredpixel.shatteredpixeldungeon.debug.DevToolsAPI.nextRun(debug,null);
            GamesInProgress.selectedClass=HeroClass.ARCHAEOLOGIST;GamesInProgress.randomizedClass=false;
            MetaGame.selectDifficulty(MetaGame.runDifficulty());
            SPDSettings.challenges(Dungeon.challenges);Dungeon.daily=Dungeon.dailyReplay=false;Dungeon.initSeed();
            Dungeon.hero=null;restarting=null;ActionIndicator.clearAction();InterlevelScene.curTransition=null;InterlevelScene.mode=InterlevelScene.Mode.DESCEND;Game.switchScene(InterlevelScene.class);
        });
    }
}
