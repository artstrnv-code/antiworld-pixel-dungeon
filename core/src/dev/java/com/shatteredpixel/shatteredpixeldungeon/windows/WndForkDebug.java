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
                msg("native"), msg("frozen"), msg("gehenna"), "Другие локации / More regions", "Разблокировать всё / Unlock all") {
            @Override protected void onSelect(int i) {
                if (i == 6) {
                    DevToolsAPI.toggleUnlockAll();
                    Game.scene().addToFront(new WndMessage("Unlock all: " + DevToolsAPI.unlockAll()));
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
                "Dinosaur caves / Пещеры динозавров", "Dwarven server / Серверная дворфов",
                "Shadow zone / Теневая зона", "<") {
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
        GameScene.show(new WndOptions(msg("title"),msg("run_desc"),msg("teleport"),msg(DevToolsAPI.god()?"god_off":"god_on")) {
            @Override protected void onSelect(int i) {
                if(i==0) teleportMenu();
                else if(requireReady()){DevToolsAPI.toggleGod();GameScene.show(new WndMessage(msg(DevToolsAPI.god()?"god_enabled":"god_disabled")));}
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
        List<String> names=new ArrayList<>();for(var f:floors)names.add(f.address.depth+" / "+f.address.branch+(f.boss?" [Boss]":""));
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
    private static void search() {
        GameScene.show(new WndTextInput(msg("items"),msg("search_desc"),"",80,false,msg("ok"),msg("cancel")) {
            @Override public void onSelect(boolean yes,String text) {
                if (!yes) return;
                String q=text.trim().toLowerCase(Locale.ROOT);
                List<Class<? extends Item>> results=new ArrayList<>(); List<String> names=new ArrayList<>();
                for(Class<? extends Item> type:DevToolsAPI.items()) {
                    String name=Messages.get(type,"name");
                    if (Messages.NO_TEXT_FOUND.equals(name)) name=type.getSimpleName();
                    String id=ContentGame.registeredItems().getOrDefault(type,"");
                    if ((name+" "+type.getSimpleName()+" "+id).toLowerCase(Locale.ROOT).contains(q)) {results.add(type);names.add(name);}
                }
                page(results,names,0);
            }
        });
    }
    private static void page(List<Class<? extends Item>> types,List<String> names,int page) {
        if (types.isEmpty()) {GameScene.show(new WndMessage(msg("not_found")));return;}
        int start=page*5,end=Math.min(types.size(),start+5);
        List<String> options=new ArrayList<>(names.subList(start,end)); int prev=-1,next=-1;
        if(page>0){prev=options.size();options.add("<");}
        if(end<types.size()){next=options.size();options.add(">");}
        final int prevIndex=prev,nextIndex=next;
        GameScene.show(new WndOptions(msg("items"), (page+1)+" / "+((types.size()+4)/5),options.toArray(new String[0])) {
            @Override protected void onSelect(int i) {
                if(i==prevIndex) page(types,names,page-1); else if(i==nextIndex) page(types,names,page+1);
                else give(types.get(start+i),names.get(start+i));
            }
        });
    }
    private static void give(Class<? extends Item> type,String name) {
        GameScene.show(new WndTextInput(name,msg("give_desc"),"0 1",16,false,msg("ok"),msg("cancel")) {
            @Override public void onSelect(boolean yes,String text) {
                if(!yes || !requireReady())return;
                try {
                    String[] args=text.trim().split("\\s+");
                    if(args.length!=2) throw new IllegalArgumentException();
                    int lvl=Integer.parseInt(args[0]), count=Integer.parseInt(args[1]);
                    if(lvl<0||lvl>10||count<1||count>99)throw new IllegalArgumentException();
                    DevToolsAPI.give(type,lvl,count);
                } catch(RuntimeException e){GameScene.show(new WndMessage(msg("invalid")));}
            }
        });
    }
    private static void mobs() {
        GameScene.show(new WndOptions(msg("mobs"),msg("spawn_desc"),Messages.get(FrozenSlime.class,"name"),Messages.get(StiffGnoll.class,"name"),Messages.get(com.shatteredpixel.shatteredpixeldungeon.actors.mobs.CriminalShadow.class,"name"),
                Messages.get(com.shatteredpixel.shatteredpixeldungeon.actors.mobs.RatArcher.class,"name"),
                Messages.get(com.shatteredpixel.shatteredpixeldungeon.actors.mobs.RatMage.class,"name"),
                Messages.get(com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Multirat.class,"name"),
                Messages.get(com.shatteredpixel.shatteredpixeldungeon.actors.mobs.FrozenRat.class,"name"),
                Messages.get(com.shatteredpixel.shatteredpixeldungeon.actors.mobs.PetrifiedTrickster.class,"name"),
                Messages.get(com.shatteredpixel.shatteredpixeldungeon.actors.mobs.SteelCrab.class,"name"),Messages.get(com.shatteredpixel.shatteredpixeldungeon.actors.mobs.BurntSkeleton.class,"name"),Messages.get(com.shatteredpixel.shatteredpixeldungeon.actors.mobs.AngryThief.class,"name"),Messages.get(com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DM50.class,"name"),Messages.get(com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Zombie.class,"name"),Messages.get(com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Devilberry.class,"name")) {
            @Override protected void onSelect(int i) {
                if (!requireReady()) return;
                boolean ok;
                switch(i){case 0:ok=DevToolsAPI.spawn(FrozenSlime.class);break;case 1:ok=DevToolsAPI.spawn(StiffGnoll.class);break;
                    case 2:ok=DevToolsAPI.spawn(com.shatteredpixel.shatteredpixeldungeon.actors.mobs.CriminalShadow.class);break;
                    case 3:ok=DevToolsAPI.spawn(com.shatteredpixel.shatteredpixeldungeon.actors.mobs.RatArcher.class);break;
                    case 4:ok=DevToolsAPI.spawn(com.shatteredpixel.shatteredpixeldungeon.actors.mobs.RatMage.class);break;
                    case 5:ok=DevToolsAPI.spawn(com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Multirat.class);break;
                    case 6:ok=DevToolsAPI.spawn(com.shatteredpixel.shatteredpixeldungeon.actors.mobs.FrozenRat.class);break;
                    case 7:ok=DevToolsAPI.spawn(com.shatteredpixel.shatteredpixeldungeon.actors.mobs.PetrifiedTrickster.class);break;
                    case 8:ok=DevToolsAPI.spawn(com.shatteredpixel.shatteredpixeldungeon.actors.mobs.SteelCrab.class);break;
                    case 9:ok=DevToolsAPI.spawn(com.shatteredpixel.shatteredpixeldungeon.actors.mobs.BurntSkeleton.class);break;
                    case 10:ok=DevToolsAPI.spawn(com.shatteredpixel.shatteredpixeldungeon.actors.mobs.AngryThief.class);break;
                    case 11:ok=DevToolsAPI.spawn(com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DM50.class);break;
                    case 12:ok=DevToolsAPI.spawn(com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Zombie.class);break;
                    default:ok=DevToolsAPI.spawn(com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Devilberry.class);}

                if(!ok)GameScene.show(new WndMessage(msg("no_cell")));
            }
        });
    }
    private static void hero() {
        GameScene.show(new WndTextInput(msg("hero"),msg("hero_desc"),Dungeon.hero.STR+" "+Dungeon.hero.HP+" "+Dungeon.hero.HT,32,false,msg("ok"),msg("cancel")) {
            @Override public void onSelect(boolean yes,String text) {
                if(!yes || !requireReady())return;
                try {
                    String[] a=text.trim().split("\\s+"); if(a.length!=3) throw new IllegalArgumentException();
                    int str=Integer.parseInt(a[0]),hp=Integer.parseInt(a[1]),ht=Integer.parseInt(a[2]);
                    if(str<1||str>100||hp<1||ht>10000||hp>ht)throw new IllegalArgumentException();
                    Dungeon.hero.STR=str;Dungeon.hero.HP=hp;Dungeon.hero.HT=ht;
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
        GameScene.show(new WndOptions(msg("buffs"),msg("buff_desc"),"Bless","Haste","Invisibility","Levitation",msg("remove_buffs")) {
            @Override protected void onSelect(int i) {
                if(!requireReady())return;
                switch(i){case 0:Buff.affect(Dungeon.hero,Bless.class,20f);break;case 1:Buff.affect(Dungeon.hero,Haste.class,20f);break;case 2:Buff.affect(Dungeon.hero,Invisibility.class,20f);break;case 3:Buff.affect(Dungeon.hero,Levitation.class,20f);break;default:
                    Buff.detach(Dungeon.hero,Bless.class);Buff.detach(Dungeon.hero,Haste.class);Buff.detach(Dungeon.hero,Invisibility.class);Buff.detach(Dungeon.hero,Levitation.class);}
            }
        });
    }
}
