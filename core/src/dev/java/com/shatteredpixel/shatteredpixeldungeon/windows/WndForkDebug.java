// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.windows;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.FrozenSlime;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.StiffGnoll;
import com.shatteredpixel.shatteredpixeldungeon.content.ContentGame;
import com.shatteredpixel.shatteredpixeldungeon.content.FrozenContent;
import com.shatteredpixel.shatteredpixeldungeon.debug.DevToolsAPI;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.noosa.Game;
import java.util.*;

/** Native SPD windows, paged to fit the smallest screen. */
public final class WndForkDebug {
    private WndForkDebug() {}
    public static String msg(String key) { return Messages.get(WndForkDebug.class,key); }
    public static void nextRun() {
        if (!DevToolsAPI.available()) return;
        Game.scene().addToFront(new WndOptions(msg("title"), msg("next_desc"), msg("normal"), msg("random"),
                msg("native"), msg("frozen"), msg("gehenna"), msg("more_regions"), msg("unlock_all")) {
            @Override protected void onSelect(int i) {
                if (i == 6) {
                    DevToolsAPI.toggleUnlockAll();
                    Game.scene().addToFront(new WndMessage(msg(DevToolsAPI.unlockAll()?"unlock_all_on":"unlock_all_off")));
                } else if (i == 5) nextRunMoreRegions();
                else selectNextRun(i != 0, i == 2 ? "native" : i == 3 ? FrozenContent.ID
                        : i == 4 ? com.shatteredpixel.shatteredpixeldungeon.content.GehennaContent.ID : null);
            }
        });
    }
    private static void nextRunMoreRegions() {
        final String[] ids = {com.shatteredpixel.shatteredpixeldungeon.content.DinosaurContent.ID,
                com.shatteredpixel.shatteredpixeldungeon.content.ServerContent.ID,
                com.shatteredpixel.shatteredpixeldungeon.content.ShadowContent.ID};
        Game.scene().addToFront(new WndOptions(msg("title"), msg("next_desc"),
                msg("region_dinosaur_caves"), msg("region_server_room"),
                msg("region_shadow_zone"), "<") {
            @Override protected void onSelect(int i) {
                if (i == ids.length) nextRun(); else selectNextRun(true, ids[i]);
            }
        });
    }
    private static void selectNextRun(boolean debug, String variant) {
        DevToolsAPI.nextRun(debug, variant);
        Game.scene().addToFront(new WndMessage(msg(debug ? "debug_selected" : "normal_selected")));
    }
    public static void open() {
        if (!DevToolsAPI.canOpen()) return;
        if (!DevToolsAPI.isDebugRun()) {
            GameScene.show(new WndOptions(msg("title"),msg("convert_desc"),msg("ok"),msg("cancel")) {
                @Override protected void onSelect(int i) {
                    if(i==0) {
                        if(DevToolsAPI.enableCurrentRun()) open();
                        else GameScene.show(new WndMessage(msg("wait_turn")));
                    }
                }
            });
            return;
        }
        if (!requireReady()) return;
        GameScene.show(new WndOptions(msg("title"),msg("run_desc"),msg("teleport"),msg(DevToolsAPI.god()?"god_off":"god_on"),msg("items"),msg("mobs"),msg("hero"),msg("buffs"),msg(DevToolsAPI.labActive()?"reset_lab":"lab"),msg("archaeology"),msg("robots")) {
            @Override protected void onSelect(int i) {
                if(i==0) teleportMenu();
                else if(i==2) DevCatalog.open(false, "");
                else if(i==3) DevCatalog.open(true, "");
                else if(i==4) hero();
                else if(i==5) buffs();
                else if(i==7) archaeology();
                else if(i==8) robotKit();
                else if(i==6){if(DevToolsAPI.labActive())DevToolsAPI.resetLab();else DevToolsAPI.teleport(0, 999, null);}
                else if(requireReady()){DevToolsAPI.toggleGod();GameScene.show(new WndMessage(msg(DevToolsAPI.god()?"god_enabled":"god_disabled")));}
            }
        });
    }
    private static void robotKit(){
        if(!requireReady())return;
        for(com.shatteredpixel.shatteredpixeldungeon.robots.RobotRules.Part k:com.shatteredpixel.shatteredpixeldungeon.robots.RobotRules.Part.values()){
            com.shatteredpixel.shatteredpixeldungeon.robots.RobotPart part=new com.shatteredpixel.shatteredpixeldungeon.robots.RobotPart(k);
            if(!part.collect())Dungeon.level.drop(part,Dungeon.hero.pos).sprite.drop();
        }
        GameScene.show(new WndMessage(msg("robot_kit")));
    }
    private static void archaeology(){
        GameScene.show(new WndOptions(msg("archaeology"),msg("archaeology_desc"),msg("archaeology_new"),msg("archaeology_sand"),msg("archaeology_server"),msg("archaeology_gold"),msg("archaeology_quest"),msg("archaeology_scene"),msg("archaeology_pool")){
            @Override protected void onSelect(int i){
                if(!requireReady())return;
                switch(i){
                    case 0: GameScene.show(new WndOptions(msg("archaeology_new"),msg("archaeology_confirm"),msg("ok"),msg("cancel")){
                        @Override protected void onSelect(int k){if(k==0&&requireReady())com.shatteredpixel.shatteredpixeldungeon.content.ArchaeologyQuest.debugRebirth();}
                    });break;
                    case 1:case 2:case 3: if(!DevToolsAPI.teleport(15+i,998,null))GameScene.show(new WndMessage(msg("teleport_blocked")));break;
                    case 4: if(!com.shatteredpixel.shatteredpixeldungeon.content.ArchaeologyQuest.debugStartQuest())GameScene.show(new WndMessage(msg("archaeology_quest_fail")));break;
                    case 5: if(!com.shatteredpixel.shatteredpixeldungeon.content.ArchaeologyQuest.previewCutscene())GameScene.show(new WndMessage(msg("wait_turn")));break;
                    case 6: GameScene.show(new WndMessage(com.shatteredpixel.shatteredpixeldungeon.actors.hero.ArchaeologistAPI.debugPool(Dungeon.hero)));break;
                }
            }
        });
    }
    private static void teleportMenu() {
        GameScene.show(new WndOptions(msg("teleport"),msg("teleport_choose"),msg("teleport_manual"),msg("teleport_region"),msg("teleport_variant")) {
            @Override protected void onSelect(int i){if(i==0)teleport();else if(i==1)regionList();else variantList();}
        });
    }
    private static void regionList(){
        Map<String,List<com.shatteredpixel.shatteredpixeldungeon.routes.RouteRegistry.Floor<com.shatteredpixel.shatteredpixeldungeon.levels.Level>>> groups=new LinkedHashMap<>();
        for(var f:com.shatteredpixel.shatteredpixeldungeon.routes.RouteGame.floors()) {
            String id=f.region;
            if(id.equals("void"))id += " / "+f.address.branch;
            groups.computeIfAbsent(id,k->new ArrayList<>()).add(f);
        }
        List<String> ids=new ArrayList<>(groups.keySet());List<String> labels=new ArrayList<>();
        for(String id:ids){String key=id.split(" / ")[0];String label=msg("region_"+key);if(Messages.NO_TEXT_FOUND.equals(label))label=key;labels.add(label+id.substring(key.length()));}
        choose(labels,0,i->floorList(groups.get(ids.get(i)),null));
    }
    private static void variantList(){
        String[] ids={FrozenContent.ID,com.shatteredpixel.shatteredpixeldungeon.content.GehennaContent.ID,com.shatteredpixel.shatteredpixeldungeon.content.DinosaurContent.ID,com.shatteredpixel.shatteredpixeldungeon.content.ServerContent.ID,com.shatteredpixel.shatteredpixeldungeon.content.ShadowContent.ID};
        String[] pools={"sewers","prison","caves","city","halls"};
        String[] names={"frozen_sewers","gehenna","dinosaur_caves","server_room","shadow_zone"};
        List<String> labels=new ArrayList<>();for(String name:names)labels.add(msg("region_"+name));
        choose(labels,0,i->{List<com.shatteredpixel.shatteredpixeldungeon.routes.RouteRegistry.Floor<com.shatteredpixel.shatteredpixeldungeon.levels.Level>> floors=new ArrayList<>();
            for(var f:com.shatteredpixel.shatteredpixeldungeon.routes.RouteGame.floors())if(f.address.branch==0&&f.region.equals(pools[i])&&!(i==4&&f.boss))floors.add(f);
            floorList(floors,ids[i]);});
    }
    private static void floorList(List<com.shatteredpixel.shatteredpixeldungeon.routes.RouteRegistry.Floor<com.shatteredpixel.shatteredpixeldungeon.levels.Level>> floors,String variant){
        List<String> names=new ArrayList<>();for(var f:floors)names.add(f.address.depth+" / "+f.address.branch+(f.boss?" ["+msg("boss")+"]":""));
        choose(names,0,i->{var f=floors.get(i);if(requireReady()&&!DevToolsAPI.teleport(f.address.depth,f.address.branch,variant))GameScene.show(new WndMessage(msg("teleport_blocked")));});
    }
    private static void choose(List<String> labels,int page,java.util.function.IntConsumer selected){
        int start=page*5,end=Math.min(labels.size(),start+5);List<String> opts=new ArrayList<>(labels.subList(start,end));
        int prev=page>0?opts.size():-1;if(prev>=0)opts.add("<");int next=end<labels.size()?opts.size():-1;if(next>=0)opts.add(">");
        GameScene.show(new WndOptions(msg("teleport"),(page+1)+" / "+((labels.size()+4)/5),opts.toArray(new String[0])){
            @Override protected void onSelect(int i){if(i==prev)choose(labels,page-1,selected);else if(i==next)choose(labels,page+1,selected);else selected.accept(start+i);}
        });
    }
    private static boolean requireReady() {
        if (DevToolsAPI.canUse()) return true;
        GameScene.show(new WndMessage(msg(DevToolsAPI.isDebugRun() ? "wait_turn" : "unavailable")));
        return false;
    }
    private static void hero() {
        var h=Dungeon.hero;
        GameScene.show(new WndTextInput(msg("hero"),msg("hero_desc"),h.STR+" "+h.HP+" "+h.HT+" "+h.lvl+" "+h.exp+" "+Dungeon.gold+" "+Dungeon.energy,90,false,msg("ok"),msg("cancel")) {
            @Override public void onSelect(boolean yes,String text) {
                if(!yes || !requireReady())return;
                try {
                    String[] a=text.trim().split("\\s+");
                    if(a.length!=7)throw new IllegalArgumentException();
                    int[] n=new int[7]; for(int i=0;i<7;i++) n[i]=Integer.parseInt(a[i]);
                    if(n[0]<1||n[1]<1||n[1]>n[2]||n[3]<1||n[4]<0||n[5]<0||n[6]<0)throw new IllegalArgumentException();
                    h.STR=n[0];h.HP=n[1];h.HT=n[2];h.lvl=n[3];h.exp=n[4];Dungeon.gold=n[5];Dungeon.energy=n[6];
                    GameScene.updateItemDisplays=true;
                }catch(RuntimeException e){GameScene.show(new WndMessage(msg("invalid")));}
            }
        });
    }
    private static void teleport() {
        GameScene.show(new WndTextInput(msg("teleport"),msg("teleport_desc"),"3",12,false,msg("ok"),msg("cancel")) {
            @Override public void onSelect(boolean yes,String text) {
                if(!yes || !requireReady())return;try{String[] args=text.trim().split("\\s+");if(args.length>2)throw new IllegalArgumentException();
                    int d=Integer.parseInt(args[0]),b=args.length==2?Integer.parseInt(args[1]):0;
                    if(com.shatteredpixel.shatteredpixeldungeon.routes.RouteGame.floor(d,b)==null)throw new IllegalArgumentException();if(!DevToolsAPI.teleport(d,b,null))GameScene.show(new WndMessage(msg("teleport_blocked")));}catch(RuntimeException e){GameScene.show(new WndMessage(msg("invalid")));}
            }
        });
    }
    private static void buffs() {
        GameScene.show(new WndOptions(msg("buffs"),msg("buff_desc"),Messages.titleCase(Messages.get(Bless.class,"name")),Messages.titleCase(Messages.get(Haste.class,"name")),Messages.titleCase(Messages.get(Invisibility.class,"name")),Messages.titleCase(Messages.get(Levitation.class,"name")),msg("remove_buffs")) {
            @Override protected void onSelect(int i) {
                if(!requireReady())return;
                switch(i){case 0:Buff.affect(Dungeon.hero,Bless.class,20f);break;case 1:Buff.affect(Dungeon.hero,Haste.class,20f);break;case 2:Buff.affect(Dungeon.hero,Invisibility.class,20f);break;case 3:Buff.affect(Dungeon.hero,Levitation.class,20f);break;default:
                    Buff.detach(Dungeon.hero,Bless.class);Buff.detach(Dungeon.hero,Haste.class);Buff.detach(Dungeon.hero,Invisibility.class);Buff.detach(Dungeon.hero,Levitation.class);}
            }
        });
    }
}
