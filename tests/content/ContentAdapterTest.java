import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator.Category;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Artifact;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.meta.MetaGame;
import com.shatteredpixel.shatteredpixeldungeon.routes.*;
import com.shatteredpixel.shatteredpixeldungeon.content.*;
import com.watabou.utils.Bundle;
import java.util.*;
import java.io.IOException;

/** Adapter compiled against minimal fixtures: no rendering, real game classes or libGDX. */
public class ContentAdapterTest {
    static int checks, placed;
    public static class NewItem extends com.shatteredpixel.shatteredpixeldungeon.items.food.Food {}
    public static class NewArtifact extends Artifact {}
    public static class NewMob extends Mob {}
    public static class NewLevel extends Level {}
    public static class BossLevel extends Level {}
    public static class RegionA extends Level {}
    public static class RegionB extends Level {}
    public static class BadItem extends com.shatteredpixel.shatteredpixeldungeon.items.food.Food { private BadItem() {} }
    static void check(boolean value,String desc){if(!value)throw new AssertionError(desc);checks++;}
    static void bad(Runnable r){try{r.run();}catch(IllegalArgumentException e){checks++;return;}throw new AssertionError("expected rejection");}
    static void floor(String id,int depth,boolean boss){RouteGame.graph.registerFloor(new RouteRegistry.Floor<>(id,"region",new RouteRegistry.Address(depth,0),boss,false,Level::new));}
    static ArrayList<Class<? extends Mob>> nativeRotation(){return new ArrayList<>(List.of(Mob.class,Mob.class,Mob.class));}
    public static void main(String[] args)throws IOException{
        RouteGame.graph.registerRegion("region");floor("floor.1",1,false);floor("floor.2",2,true);floor("floor.3",3,false);floor("floor.4",4,true);RouteGame.current="floor.1";
        Dungeon.seed=42;MetaGame.known.add("open");ContentGame.beginRun();
        Bundle beforeRegions = new Bundle(); ContentGame.store(beforeRegions);
        var nativeMobs=nativeRotation();
        check(ContentGame.drawItem(Category.FOOD)==null,"empty item fallback");
        check(ContentGame.mobRotation(nativeMobs)==nativeMobs,"empty mob fallback identity");
        check(ContentGame.createVariant(RouteGame.currentFloor())==null,"empty variant fallback");
        ContentGame.decorate(new Level());check(com.watabou.utils.Random.pushes==0,"no random pushes");
        ContentGame.registerItem("new.item",Category.FOOD,NewItem.class,"open",1000000,RouteRegistry.always());
        ContentGame.registerItem("new.artifact",Category.ARTIFACT,NewArtifact.class,"open",1000000,RouteRegistry.always());
        bad(()->ContentGame.registerItem("bad",Category.ARTIFACT,NewItem.class,null,1,RouteRegistry.always()));
        bad(()->ContentGame.registerItem("bad",Category.FOOD,com.shatteredpixel.shatteredpixeldungeon.items.food.Food.class,null,1,RouteRegistry.always()));
        bad(()->ContentGame.registerItem("bad",Category.FOOD,BadItem.class,null,1,RouteRegistry.always()));
        bad(()->ContentGame.registerItem("duplicate",Category.FOOD,NewItem.class,null,1,RouteRegistry.always()));
        ContentGame.registerMob("new.mob","region",true,NewMob.class,"open",1000000,RouteRegistry.always());
        bad(()->ContentGame.registerMob("bad","absent",false,NewMob.class,null,1,RouteRegistry.always()));
        ContentGame.registerVariant("new.floor","floor.1",NewLevel.class,"open",1000000,RouteRegistry.always());
        ContentGame.registerBossVariant("new.boss","boss.alt","floor.2",BossLevel.class,"open",1000000,RouteRegistry.always());
        ContentGame.registerRegionVariant("region.alt","region",Map.of("floor.3",RegionA.class,"floor.4",RegionB.class),"open",1000000);
        ContentGame.registerBossForVariant("boss.region","floor.4",RegionB.class);
        bad(()->ContentGame.registerRegionVariant("region.bad","region",Map.of("floor.3",RegionA.class),null,1));
        ContentGame.registerFloorEvent("test.event","floor.1","open",1,RouteRegistry.after("ready"),l->placed++);
        bad(()->ContentGame.registerFloorEvent("bad","floor.1",null,0,RouteRegistry.always(),l->{}));
        MetaGame.opened.add("open");check(!ContentGame.unlockedForRun("open"),"snapshot locks current run");
        check(ContentGame.drawItem(Category.FOOD)==null,"locked item");
        check(ContentGame.removeArtifact(NewArtifact.class)==Boolean.FALSE,"locked remains");
        check(ContentGame.mobRotation(nativeMobs)==nativeMobs,"locked mob");
        check(ContentGame.createVariant(RouteGame.currentFloor())==null,"locked level");
        ContentGame.beginRun();check(ContentGame.unlockedForRun("open"),"next run unlocks");
        ContentGame.setMissingItemSprite(508);
        Item drawn = ContentGame.drawItem(Category.FOOD);
        check(drawn instanceof NewItem,"item selected");
        check(drawn.image==508,"missing mod sprite fallback");
        Item withSprite = new NewItem(); withSprite.image=42;
        check(ContentGame.withItemSprite(withSprite).image==42,"existing sprite unchanged");
        check(ContentGame.drawItem(Category.ARTIFACT) instanceof NewArtifact,"artifact selected");
        check(ContentGame.drawItem(Category.ARTIFACT)==null,"artifact unique");
        check(ContentGame.removeArtifact(NewArtifact.class)==Boolean.FALSE,"artifact cannot repeat through remains");
        check(ContentGame.removeArtifact(Artifact.class)==null,"native artifact passthrough");
        var rotation=ContentGame.mobRotation(nativeMobs);check(rotation.size()==nativeMobs.size() && rotation.contains(NewMob.class),"mob rotation size");
        check(nativeMobs.equals(nativeRotation()),"native list unchanged");
        check(ContentGame.createVariant(RouteGame.currentFloor()) instanceof NewLevel,"level variant");
        check(ContentGame.createVariant(RouteGame.currentFloor()).getClass()==ContentGame.createVariant(RouteGame.currentFloor()).getClass(),"stable variant");
        ContentGame.decorate(new Level());check(placed==0,"event condition");
        RouteGame.run.record("ready");ContentGame.decorate(new Level());check(placed==1 && com.watabou.utils.Random.depth==0,"event placement and RNG pop");
        check(MetaGame.events.isEmpty(),"placement does not award");ContentGame.emit("test.event");check(MetaGame.events.contains("content.test.event"),"completion event");
        RouteGame.current="floor.2";check(ContentGame.mobRotation(nativeMobs)==nativeMobs,"boss rotation unchanged");
        check(ContentGame.createVariant(RouteGame.currentFloor()) instanceof BossLevel,"boss level variant");
        check(ContentGame.bossMatches("boss.alt",new BossLevel())&&!ContentGame.bossMatches("boss.alt",new Level()),"boss identity");
        check(!ContentGame.bossMatches("native",new BossLevel()),"native mark rejected on alternate boss floor");
        check(ContentGame.bossMatches("native",new Level()),"native boss on ordinary floor");
        check(!ContentGame.bossMatches("native",null),"boss requires actual level");
        check(ContentGame.regionVariantSelected("region.alt"),"region variant selected");
        check(ContentGame.createVariant(RouteGame.floor("floor.3")) instanceof RegionA && ContentGame.createVariant(RouteGame.floor("floor.4")) instanceof RegionB,"coherent region floors");
        check(ContentGame.bossMatches("boss.region",new RegionB())&&!ContentGame.bossMatches("boss.region",new RegionA()),"region boss identity");
        Bundle saved=new Bundle();ContentGame.store(saved);MetaGame.opened.clear();ContentGame.beginRun();ContentGame.restore(saved);
        check(ContentGame.unlockedForRun("open")&&ContentGame.drawItem(Category.ARTIFACT)==null,"restore snapshot and uniqueness");
        check(ContentGame.regionVariantSelected("region.alt"),"region selection restored");
        ContentGame.restore(new Bundle());check(ContentGame.drawItem(Category.FOOD)==null,"old save fallback");
        Dungeon.daily=true;MetaGame.opened.add("open");ContentGame.beginRun();check(ContentGame.drawItem(Category.FOOD)==null,"daily fallback");
        try{ContentGame.restore(saved);throw new AssertionError("daily rejects enabled saved state");}catch(IOException expected){checks++;}
        Dungeon.daily=false;ContentGame.beginRun();check(ContentGame.removeArtifact(NewArtifact.class)==Boolean.TRUE,"remains consumes custom artifact");
        check(ContentGame.drawItem(Category.ARTIFACT)==null,"remains uniqueness");
        ContentGame.restore(beforeRegions);
        check(!ContentGame.regionVariantSelected("region.alt"),"old run does not acquire newly registered regions");
        ContentGame.forceSewersForNextRun("region.alt");
        ContentGame.beginRun();
        check(ContentGame.regionVariantSelected("region.alt"),"debug forced variant selected");
        check(!ContentGame.hasPendingRegionOverride(),"force consumed exactly once");
        Bundle debugSaved=new Bundle();ContentGame.store(debugSaved);ContentGame.restore(debugSaved);
        check(ContentGame.regionVariantSelected("region.alt"),"debug forced variant survives save");
        bad(()->ContentGame.forceSewersForNextRun("absent"));
        check(ContentGame.registeredItems().get(NewItem.class).equals("new.item"),"debug catalogue uses registered items");
        check(!ContentGame.specialRoll("locked.special",1),"special source locked");
        check(ContentGame.specialRoll("open",1),"special source unlocked");
        Bundle beforeSpecial=new Bundle(); ContentGame.store(beforeSpecial);
        boolean result=ContentGame.specialRoll("open",.5);
        ContentGame.restore(beforeSpecial);
        check(ContentGame.specialRoll("open",.5)==result,"special source roll saved");
        ContentGame.setItemChanceBonus(() -> 40);
        check(ContentGame.specialRoll("open",.8),"special source relative bonus clamps at one");
        ContentGame.setItemChanceBonus(() -> 0);
        Dungeon.daily=true; ContentGame.beginRun();
        check(!ContentGame.specialRoll("open",1),"special source disabled in daily");
        // Regression for the ALPHA 9.2 bootstrap crash. Exercise the real loot adapter.
        Class<com.shatteredpixel.shatteredpixeldungeon.items.spells.DefiledShard> shardClass = com.shatteredpixel.shatteredpixeldungeon.items.spells.DefiledShard.class;
        bad(()->ContentGame.registerItem("item.defiled_shard",Category.FOOD,shardClass,DefiledShardLoot.UNLOCK,2,RouteRegistry.always()));
        DefiledShardLoot.register();
        check(DefiledShardLoot.ITEM_ID.equals(ContentGame.registeredItems().get(shardClass)),"shard registered in catalog without FOOD mismatch");
        Dungeon.daily=false; Dungeon.branch=0; MetaGame.known.add(DefiledShardLoot.UNLOCK);
        MetaGame.opened.clear(); ContentGame.beginRun();
        for(int i=0;i<100;i++)check(DefiledShardLoot.draw()==null,"locked shard never appears");
        MetaGame.opened.add(DefiledShardLoot.UNLOCK);
        check(DefiledShardLoot.draw()==null,"unlock snapshot remains locked until next run");
        ContentGame.beginRun();
        int normal=0,mirror=0;
        for(int i=0;i<10000;i++)if(DefiledShardLoot.draw()!=null)normal++;
        Dungeon.branch=MirrorContent.BRANCH; ContentGame.beginRun();
        for(int i=0;i<10000;i++)if(DefiledShardLoot.draw()!=null)mirror++;
        check(normal>100&&normal<300,"normal shard probability: "+normal);
        check(mirror>normal&&mirror<600,"mirror shard probability: "+mirror);
        check(ContentGame.drawItem(Category.FOOD)==null,"shard never added to FOOD pool");
        Bundle shardState=new Bundle(); ContentGame.store(shardState);
        boolean nextShard=DefiledShardLoot.draw()!=null; ContentGame.restore(shardState);
        check((DefiledShardLoot.draw()!=null)==nextShard,"shard stream survives save");
        Dungeon.daily=true; ContentGame.beginRun();
        for(int i=0;i<100;i++)check(DefiledShardLoot.draw()==null,"daily shard disabled");
        System.out.println("Content adapter: "+checks+" checks passed (fixtures, not full SPD runtime)");
    }
}
