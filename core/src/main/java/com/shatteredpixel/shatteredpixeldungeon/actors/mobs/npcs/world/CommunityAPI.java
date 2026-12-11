// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.world;
import com.shatteredpixel.shatteredpixeldungeon.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.NPC;
import com.shatteredpixel.shatteredpixeldungeon.items.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.CommunityRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.journal.Bestiary;
import com.watabou.utils.*;
import java.util.ArrayList;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.Scroll;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.items.AlchemistEffects;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.StandardRoom;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndQuest;
import java.util.HashMap;

/** Generation, ownership, hospitality and territory event bridge. */
public final class CommunityAPI {
    private CommunityAPI(){}
    private static final HashMap<String,Visit> visits=new HashMap<>();
    public static class Visit implements Bundlable {
        public String key="";public boolean gifted,left,returned,ate;public int meal,extra;
        public Visit(){}
        @Override public void storeInBundle(Bundle b){b.put("key",key);b.put("gifted",gifted);b.put("left",left);b.put("returned",returned);b.put("ate",ate);b.put("meal",meal);b.put("extra",extra);}
        @Override public void restoreFromBundle(Bundle b){key=b.getString("key");gifted=b.getBoolean("gifted");left=b.getBoolean("left");returned=b.getBoolean("returned");ate=b.getBoolean("ate");meal=b.getInt("meal");extra=b.getInt("extra");}
    }
    private static Visit visit(String key){Visit v=visits.get(key);if(v==null){v=new Visit();v.key=key;visits.put(key,v);}return v;}
    public static void reset(){visits.clear();WorldMigrationManager.reset();}
    public static void store(Bundle b){b.put("community_visits",visits.values());WorldMigrationManager.store(b);}
    public static void restore(Bundle b){visits.clear();if(b.contains("community_visits"))for(Bundlable o:b.getCollection("community_visits"))if(o instanceof Visit){Visit v=(Visit)o;visits.put(v.key,v);}WorldMigrationManager.restore(b);}
    public static ArrayList<CommunityRoom> rooms(Level l){ArrayList<CommunityRoom> out=new ArrayList<>();if(l instanceof RegularLevel)for(Room r:((RegularLevel)l).rooms())if(r instanceof CommunityRoom)out.add((CommunityRoom)r);return out;}
    public static CommunityRoom roomById(Level l,int id){for(CommunityRoom r:rooms(l))if(r.id(l)==id)return r;return null;}
    public static CommunityRoom at(Level l,int c){for(CommunityRoom r:rooms(l))if(r.interior(l,c))return r;return null;}
    private static boolean nativeGoblins(Level l){return l.getClass()==SewerLevel.class||l.getClass()==CavesLevel.class;}
    private static int roll(long salt,int n){return Math.floorMod(Dungeon.seedCurDepth()^salt,n);}
    public static void addRooms(RegularLevel l,ArrayList<Room> rooms){
        if(Dungeon.bossLevel())return;
        if(nativeGoblins(l)&&roll(0x78b52cL,8)==0)rooms.add(new CommunityRoom(CommunityRoom.Kind.GOBLINS));
        if(l instanceof FrozenSewerLevel&&roll(0x3c82e1L,4)==0)rooms.add(new CommunityRoom(CommunityRoom.Kind.TOURISTS));
        if(l.getClass()==CityLevel.class&&roll(0x519f34L,5)==0)rooms.add(new CommunityRoom(CommunityRoom.Kind.OPPOSITION));
    }
    public static void lockRooms(RegularLevel l){for(CommunityRoom r:rooms(l))if(r.kind==CommunityRoom.Kind.OPPOSITION)Level.set(r.door(l),Terrain.RED_DOOR,l);}
    public static void generated(Level l){
        if(Dungeon.bossLevel())return;
        if(nativeGoblins(l)&&roll(0x3229L,6)==0){for(int i=0,n=Random.IntRange(2,4);i<n;i++){int c=WorldPopulation.free(l);if(c<0)break;Goblin g=new Goblin();g.community=-10;g.pos=c;l.mobs.add(g);}}
        if(l instanceof DinosaurCavesLevel){
            boolean fish=false;for(Mob m:l.mobs)if(m instanceof Piranha){fish=true;break;}
            if(!fish)return;
            // Add fish only in existing water, without changing layout or mandatory routes.
            ArrayList<Integer> water=new ArrayList<>();for(int c=0;c<l.length();c++)if(l.water[c]&&l.findMob(c)==null&&l.getTransition(c)==null)water.add(c);
            Random.shuffle(water);for(int i=0;i<3&&!water.isEmpty();i++){Piranha p=Piranha.random();p.pos=water.remove(water.size()-1);l.mobs.add(p);}
            for(int i=0,n=Random.IntRange(4,6);i<n;i++){int c=WorldPopulation.free(l);if(c<0)break;Harpy h=new Harpy();h.pos=c;h.community=-1000-Dungeon.depth*100-Dungeon.branch;l.mobs.add(h);}
        }
    }
    public static int roamCell(Level l,int from){ArrayList<Integer> cells=new ArrayList<>();for(int c=0;c<l.length();c++)if(l.distance(from,c)<=8&&l.passable[c]&&!l.solid[c]&&!l.pit[c]&&l.findMob(c)==null&&l.traps.get(c)==null&&at(l,c)==null&&l.getTransition(c)==null)cells.add(c);return cells.isEmpty()?-1:Random.element(cells);}
    public static int arrivalCell(Level l,int near){int best=-1,d=Integer.MAX_VALUE;for(int c=0;c<l.length();c++)if(l.insideMap(c)&&l.passable[c]&&!l.solid[c]&&!l.pit[c]&&l.findMob(c)==null&&c!=Dungeon.hero.pos&&l.traps.get(c)==null&&l.getTransition(c)==null&&at(l,c)==null&&l.distance(c,near)<d){best=c;d=l.distance(c,near);}return best;}
    public static void attacked(CommunityMember m,Object src){
        Char attacker=src instanceof Char?(Char)src:null;
        boolean hero=attacker==Dungeon.hero||Actor.currentActor()==Dungeon.hero||src instanceof Item||src instanceof com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.ArmorAbility||src instanceof com.shatteredpixel.shatteredpixeldungeon.actors.hero.spells.ClericSpell;
        if(hero){CommunityRoom r=roomById(Dungeon.level,m.community);if(r!=null)r.hostile=true;if(m instanceof Harpy)WorldMigrationManager.provoke(m.community);}
        if(!hero&&(attacker==null||attacker==m||attacker instanceof CommunityMember&&((CommunityMember)attacker).faction().equals(m.faction())&&((CommunityMember)attacker).community==m.community))return;
        for(Mob other:new ArrayList<>(Dungeon.level.mobs))if(other instanceof CommunityMember){CommunityMember n=(CommunityMember)other;if(n.community==m.community&&n.faction().equals(m.faction()))n.defend(attacker,hero);}
    }
    private static void anger(Level l,CommunityRoom r){r.hostile=true;for(Mob m:l.mobs)if(m instanceof CommunityMember&&((CommunityMember)m).community==r.id(l))((CommunityMember)m).defend(Dungeon.hero,true);}
    public static void chiefTalk(GoblinChief chief,CommunityRoom r){
        if(r.closed||r.hostile||chief.angry)return;Visit v=visit(r.key(Dungeon.level));String reply="welcome";
        if(!v.gifted){v.gifted=true;CampMeat meat=new CampMeat(v.key,true,Random.Int(2)==0);if(!com.shatteredpixel.shatteredpixeldungeon.actors.hero.HereticAPI.noFood(meat)&&!meat.collect())Dungeon.level.drop(meat,Dungeon.hero.pos);}
        else if(v.ate)reply=v.meal==2?"outside_meal":v.meal==3?"return_meal":"inside_meal";
        GameScene.show(new WndQuest(chief,Messages.get(GoblinChief.class,reply)));
    }
    public static void ate(CampMeat meat){Visit v=visit(meat.camp);if(v.ate)return;CommunityRoom r=at(Dungeon.level,Dungeon.hero.pos);boolean inside=r!=null&&r.key(Dungeon.level).equals(meat.camp);v.ate=true;v.meal=HospitalityRules.meal(inside,v.left);}
    public static boolean allowMeat(CampMeat meat,int cell){CommunityRoom r=at(Dungeon.level,cell);if(r==null||r.kind!=CommunityRoom.Kind.GOBLINS||!r.key(Dungeon.level).equals(meat.camp)||r.hostile)return true;Visit v=visit(meat.camp);
        HospitalityRules.Pickup result=HospitalityRules.pickup(v.gifted,v.ate,v.extra);
        if(result==HospitalityRules.Pickup.TAKE_AND_ANGER){anger(Dungeon.level,r);return true;}
        v.extra++;GLog.w(Messages.get(GoblinChief.class,"no_seconds"));
        if(result==HospitalityRules.Pickup.EXPEL)expel(r); // rejected meat remains in the original heap, never duplicated
        return false;
    }
    private static void expel(CommunityRoom r){Level l=Dungeon.level;int d=r.door(l),outside=-1;for(int n:PathFinder.NEIGHBOURS8){int c=d+n;if(l.insideMap(c)&&!r.interior(l,c)&&c!=d&&l.passable[c]&&!l.pit[c]&&Actor.findChar(c)==null&&l.traps.get(c)==null){outside=c;break;}}
        if(outside<0)outside=arrivalCell(l,l.entrance());if(outside<0)return;
        ScrollOfTeleportation.appear(Dungeon.hero,outside);
        // A special movement restriction must never lock the player inside the camp.
        if(r.interior(l,Dungeon.hero.pos)||Dungeon.hero.pos==d){Dungeon.hero.pos=outside;Dungeon.hero.sprite.place(outside);l.occupyCell(Dungeon.hero);}
        close(l,r);Dungeon.observe();
    }
    private static void close(Level l,CommunityRoom r){r.closed=true;Level.set(r.door(l),Terrain.RED_DOOR,l);if(l==Dungeon.level)GameScene.updateMap(r.door(l));}
    public static boolean sealed(Level l,int c){for(CommunityRoom r:rooms(l))if(r.closed&&(c==r.door(l)||r.interior(l,c)))return true;return false;}
    public static boolean lockedDoor(Level l,int c){for(CommunityRoom r:rooms(l))if(r.closed&&r.door(l)==c)return true;return false;}
    public static void moved(Level l,Hero h,int old){
        for(CommunityRoom r:rooms(l)){
            boolean inside=r.interior(l,h.pos),was=r.interior(l,old)||old==r.door(l);
            if(r.kind==CommunityRoom.Kind.GOBLINS){Visit v=visits.get(r.key(l));if(v!=null&&v.gifted){if(was&&!inside&&h.pos!=r.door(l))v.left=true;if(inside&&v.left)v.returned=true;}}
            else if(r.kind==CommunityRoom.Kind.OPPOSITION&&!r.closed){
                if(inside&&!r.entered){r.entered=true;GLog.i(Messages.get(CommunityAPI.class,"club1"));GLog.i(Messages.get(CommunityAPI.class,"club2"));GLog.i(Messages.get(CommunityAPI.class,"club3"));}
                if(r.entered&&was&&!inside&&h.pos!=r.door(l)){if(!r.tookScroll)GLog.i(Messages.get(CommunityAPI.class,"club_exit"));close(l,r);}
            }
        }
        warm(l,h);
    }
    public static void warm(Level l,Hero h){for(CommunityRoom r:rooms(l))if(r.kind==CommunityRoom.Kind.TOURISTS&&r.interior(l,h.pos)&&l.distance(h.pos,r.center)<=2){Buff.detach(h,Frost.class);Buff.detach(h,Chill.class);Buff.detach(h,AlchemistEffects.BurningCold.class);Buff.detach(h,AlchemistEffects.ColdTicker.class);}}
    public static void picked(Item item,int pos){if(!(item instanceof Scroll))return;CommunityRoom r=at(Dungeon.level,pos);if(r!=null&&r.kind==CommunityRoom.Kind.OPPOSITION&&!r.tookScroll){r.tookScroll=true;GLog.i(Messages.get(CommunityAPI.class,"club_scroll"));}}
    public static void bookshelfBurned(Level l,int pos){CommunityRoom r=at(l,pos);if(r!=null&&r.kind==CommunityRoom.Kind.OPPOSITION&&!r.hostile)anger(l,r);}
    public static void depart(Level l){for(CommunityRoom r:rooms(l)){if(r.kind==CommunityRoom.Kind.OPPOSITION&&r.entered&&!r.closed)close(l,r);if(r.kind==CommunityRoom.Kind.GOBLINS){Visit v=visits.get(r.key(l));if(v!=null&&v.gifted)v.left=true;}}}
}
