// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.world;
import com.shatteredpixel.shatteredpixeldungeon.*;
import com.shatteredpixel.shatteredpixeldungeon.content.*;
import com.shatteredpixel.shatteredpixeldungeon.difficulty.DifficultyAPI;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.world.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.levels.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.StandardRoom;
import com.shatteredpixel.shatteredpixeldungeon.meta.*;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;
import java.util.*;
/** Persistent, per-run encounter state. New generation is separate from revisiting a floor. */
public final class WorldPopulationIII {
    public static final String LIMERICK = "item.limerick";
    private static boolean noonRun, shadowReward, cubeSpawned, gnomeSpawned;
    private static int solarStage, solarDepth, solarBranch, solarCell, solarDay;
    private WorldPopulationIII() {}
    public static void register() {
        MetaGame.registerUnlock(new MetaProgress.Unlock(LIMERICK,e->e.id.equals("content.limerick")));
        ContentGame.registerCraftedItem(LIMERICK,Limerick.class);
        ContentGame.registerCraftedItem("item.sun_pendant",SunPendant.class);
        ContentGame.registerCraftedItem("item.plastic_magnet",PlasticMagnet.class);
        Alpha71.ICONS.put(LIMERICK,ItemSpriteSheet.WORLD_LIMERICK);
    }
    public static void reset() {
        noonRun=shadowReward=cubeSpawned=gnomeSpawned=false;
        solarStage=solarDay=0; solarDepth=solarBranch=solarCell=-1;
    }
    public static void beginRun() {
        Calendar c=Calendar.getInstance();
        noonRun=PopulationIIIRules.solarStart(c.get(Calendar.HOUR_OF_DAY),c.get(Calendar.MINUTE));
    }
    private static int day() {
        Calendar c=Calendar.getInstance();
        return c.get(Calendar.YEAR)*1000+c.get(Calendar.DAY_OF_YEAR);
    }
    public static void store(Bundle b) {
        b.put("wp3_noon",noonRun); b.put("wp3_solar_stage",solarStage);
        b.put("wp3_solar_depth",solarDepth); b.put("wp3_solar_branch",solarBranch);
        b.put("wp3_solar_cell",solarCell); b.put("wp3_solar_day",solarDay);
        b.put("wp3_shadow_reward",shadowReward); b.put("wp3_cube",cubeSpawned); b.put("wp3_gnome",gnomeSpawned);
    }
    public static void restore(Bundle b) {
        reset(); if(!b.contains("wp3_noon"))return;
        noonRun=b.getBoolean("wp3_noon"); solarStage=b.getInt("wp3_solar_stage");
        solarDepth=b.getInt("wp3_solar_depth"); solarBranch=b.getInt("wp3_solar_branch");
        solarCell=b.getInt("wp3_solar_cell"); solarDay=b.getInt("wp3_solar_day");
        shadowReward=b.getBoolean("wp3_shadow_reward"); cubeSpawned=b.getBoolean("wp3_cube");gnomeSpawned=b.getBoolean("wp3_gnome");
    }
    private static boolean free(Level l,int p) {
        return p>=0&&p<l.length()&&l.insideMap(p)&&l.passable[p]&&!l.solid[p]&&!l.pit[p]&&!l.avoid[p]
            &&l.findMob(p)==null&&l.heaps.get(p)==null&&l.traps.get(p)==null&&l.plants.get(p)==null&&l.getTransition(p)==null
            &&!l.isRegionalSpecial(p)&&(Dungeon.level!=l||Dungeon.hero==null||Dungeon.hero.pos!=p);
    }
    private static void place(Level l,Mob m,int cell){m.pos=cell;l.mobs.add(m);}
    public static void generated(Level l) {
        if(Dungeon.bossLevel()||Dungeon.daily||Dungeon.dailyReplay)return;
        Random.pushGenerator(Dungeon.seedCurDepth() ^ 0x5750335AL);
        try {
            if(noonRun&&solarStage==0&&l instanceof ForgeLevel){
                int c=WorldPopulation.free(l); if(c>=0){place(l,new SunVampire(),c); solarStage=1; solarDepth=Dungeon.depth;solarBranch=Dungeon.branch;solarCell=c;}
            }
            if(l instanceof ShadowZoneLevel && ContentGame.allMainRegionsAlternative()) shadows((RegularLevel)l);
            if(!cubeSpawned && DifficultyAPI.hard() && l instanceof BonusLevel && Random.Int(PopulationIIIRules.FOAM_CHANCE)==0){
                ArrayList<Integer> cells=new ArrayList<>();
                for(int p=0;p<l.length();p++)if(free(l,p)&&((BonusLevel)l).sameRoom(p,p))cells.add(p);
                if(!cells.isEmpty()){place(l,new FoamCube(),Random.element(cells));cubeSpawned=true;}
            }
            int required=Challenges.NO_FOOD|Challenges.NO_HERBALISM|Challenges.NO_SCROLLS;
            if(!gnomeSpawned&&l instanceof GnomeRegularLevel&&PopulationIIIRules.exactChallenges(Dungeon.challenges,required)){
                int c=WorldPopulation.free(l);if(c>=0){place(l,new SleepyGnome(),c);gnomeSpawned=true;}
            }
        } finally {Random.popGenerator();}
    }
    private static void shadows(RegularLevel l){
        int count=Random.IntRange(4,7);
        ArrayList<ArrayList<Integer>> rooms=new ArrayList<>();
        for(Room r:l.rooms())if(r instanceof StandardRoom){
            ArrayList<Integer> cells=new ArrayList<>();for(int p=0;p<l.length();p++)if(free(l,p)&&l.room(p)==r)cells.add(p);
            if(cells.size()>=count)rooms.add(cells);
        }
        if(rooms.isEmpty())return;
        ArrayList<Integer> cells=Random.element(rooms);
        for(int i=0;i<count;i++)place(l,i==0?new SpeakingShadow():new SilentShadow(),cells.remove(Random.Int(cells.size())));
    }
    public static void arrive(Level l){
        if(solarStage!=2||Dungeon.depth!=solarDepth||Dungeon.branch!=solarBranch||!PopulationIIIRules.laterDay(solarDay,day()))return;
        // Merely reloading the same floor is not a second visit.
        if(com.shatteredpixel.shatteredpixeldungeon.scenes.InterlevelScene.mode==com.shatteredpixel.shatteredpixeldungeon.scenes.InterlevelScene.Mode.CONTINUE)return;
        for(Mob m:l.mobs)if(m instanceof SunVampire)return;
        int c=free(l,solarCell)?solarCell:WorldPopulation.free(l);
        if(c>=0)place(l,new SunVampire(),c);
    }
    public static void meetSun(SunVampire vampire,Hero hero){
        if(solarStage==1){solarDay=day();solarCell=vampire.pos;solarStage=2;vampire.say("first");vampire.leave(true);}
        else if(solarStage==2&&PopulationIIIRules.laterDay(solarDay,day())){solarStage=3;vampire.say("second");vampire.give(new SunPendant());vampire.leave(true);}
    }
    public static void rewardShadow(SpeakingShadow shadow){
        if(shadowReward)return;
        shadowReward=true;shadow.give(new Limerick());ContentGame.emit("limerick");
    }
    /** Rare repeatable generation on future runs after the profile unlock. */
    public static Item randomLimerick(){
        return ContentGame.specialRoll(LIMERICK,1d/PopulationIIIRules.LIMERICK_CHANCE)?new Limerick():null;
    }
}
