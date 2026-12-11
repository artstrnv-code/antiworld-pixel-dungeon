// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.jdollar;

import com.shatteredpixel.shatteredpixeldungeon.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.*;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag;
import com.shatteredpixel.shatteredpixeldungeon.items.keys.*;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Food;
import com.shatteredpixel.shatteredpixeldungeon.journal.Notes;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.Potion;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.Scroll;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfIdentify;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfRemoveCurse;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfUpgrade;
import com.shatteredpixel.shatteredpixeldungeon.items.tarot.TarotCard;
import com.shatteredpixel.shatteredpixeldungeon.levels.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.RegionalRooms;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ToxicGas;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.Bomb;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfPurity;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfLevitation;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfFrost;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.ThrowingStone;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.Pickaxe;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.BearTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.routes.RouteGame;
import com.shatteredpixel.shatteredpixeldungeon.scenes.*;
import com.shatteredpixel.shatteredpixeldungeon.ui.ActionIndicator;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.noosa.Game;
import java.util.*;
import java.util.concurrent.Callable;
import java.util.function.Supplier;

/** Explicit, player-visible capabilities. No reflection, spawning, direct damage,
 * true names of unknown items, or direct writes to engine fields are exposed. */
final class JDollarGameAPI {
    private final ProgrammingChallenge.Session session;
    private final JDollarEnvironment env;
    private final List<Ingredient> ingredients=new ArrayList<>();
    private Level ingredientLevel;
    JDollarGameAPI(ProgrammingChallenge.Session session){this.session=session;env=new JDollarEnvironment(session::checkpoint);}
    private Hero h(){return session.hero;}
    private Level l(){return Dungeon.level;}
    private <T> T ask(Callable<T> task){return session.request(task);}
    private static IllegalArgumentException bad(String message){return new IllegalArgumentException(message);}
    private void getter(String object,String name,Supplier<Object> read){env.property(object,name,()->ask(read::get));}
    private void method(String object,String name,com.shatteredpixel.shatteredpixeldungeon.jpm.JpmLibraryRegistry.Method call){env.method(object,name,call);}
    private static void arity(List<?> a,int count){if(a.size()!=count)throw bad("expected "+count+" arguments");}
    private static int integer(Object value){long n=JDollarMemory.integer(value);if(n<Integer.MIN_VALUE||n>Integer.MAX_VALUE)throw bad("integer out of range");return (int)n;}
    private static int count(List<Object> a){arity(a,1);int n=integer(a.get(0));if(n<1||n>1024)throw bad("count range 1–1024");return n;}
    private boolean visible(int c){return c>=0&&c<l().length()&&l().heroFOV[c];}
    // Discovered active traps remain known outside FOV. Never expose secret traps.
    static boolean knownActiveTrap(Level level,int c){
        if(level==null||c<0||c>=level.length()||!(level.heroFOV[c]||level.visited[c]||level.mapped[c]))return false;
        com.shatteredpixel.shatteredpixeldungeon.levels.traps.Trap t=level.traps.get(c);
        return t!=null&&t.visible&&t.active;
    }
    private boolean known(int c){return c>=0&&c<l().length()&&(visible(c)||l().visited[c]||l().mapped[c]);}
    private int cell(int x,int y){if(x<0||y<0||x>=l().width()||y>=l().height())throw bad("cell outside level");return x+y*l().width();}
    private int cell(List<Object> a,int offset){return cell(integer(a.get(offset)),integer(a.get(offset+1)));}
    private int x(int c){return c%l().width();}private int y(int c){return c/l().width();}
    private long turn(){return h().apdActions;}
    private static final class Stamp {final Level floor;final int pos;final long turn;Stamp(Level floor,int pos,long turn){this.floor=floor;this.pos=pos;this.turn=turn;}}
    private Stamp stamp(){return new Stamp(l(),h().pos,turn());}
    /** Synchronize on the next ready hero turn, including failed and zero-cost actions. */
    private Stamp action(Runnable perform){
        Stamp before=ask(()->{Stamp s=stamp();perform.run();return s;});
        Stamp after=ask(this::stamp);if(after.turn!=before.turn||after.floor!=before.floor)env.actionCompleted();return after;
    }
    private void queue(HeroAction action){Hero hero=h();SafePathing.newGoal(hero);hero.curAction=action;hero.busy();hero.next();}
    private void directHandle(int c){if(session.avoidTraps&&knownActiveTrap(l(),c))throw bad("known active trap");if(!h().handle(c))throw bad("action not available");h().busy();h().next();}
    private void requireCell(int c){if(!known(c))throw bad("unknown cell");}
    // SOLID is also set on ordinary closed doors; native movement opens them.
    private boolean walkable(int c){
        return JDollarPath.walkable(l().insideMap(c), l().passable[c],
                l().solid[c], l().pit[c], l().map[c]==Terrain.DOOR);
    }
    private Object move(int dx,int dy,int n){
        // Directions are fixed step counts. No automatic stop just because an enemy appears.
        for(int i=0;i<n;i++){
            Stamp before=ask(this::stamp);
            int dest=ask(()->cell(x(h().pos)+dx,y(h().pos)+dy));
            Stamp after=action(()->{if(!l().insideMap(dest)||(l().solid[dest]&&!walkable(dest))||(session.avoidTraps&&knownActiveTrap(l(),dest)))throw bad("movement blocked");if(session.avoidTraps){boolean[] d=scriptDanger();if(d[dest]&&!d[h().pos])throw bad("hazard entry");}queue(new HeroAction.Move(dest));});
            if(after.floor!=before.floor)return true;
            if(after.pos==before.pos)throw bad("movement blocked");
        }
        return true;
    }
    private Object moveRelative(List<Object> a){
        arity(a,2);int dx=integer(a.get(0)),dy=integer(a.get(1));
        final int goal=ask(()->{int gx=Math.addExact(x(h().pos),dx),gy=Math.addExact(y(h().pos),dy),c=cell(gx,gy);requireCell(c);return c;});
        Level origin=ask(this::l);
        // Compute only a path through explored cells; send each step as a native move.
        for(int i=0;i<4096;i++){
            Stamp before=ask(this::stamp);if(before.floor!=origin||before.pos==goal)return true;
            Stamp after=action(()->{
                if(l()!=origin)throw bad("floor changed");
                int step=routeStep(h().pos,goal);if(step<0)throw bad("no known path");queue(new HeroAction.Move(step));
            });
            if(after.floor!=origin||after.pos==goal)return true;
            if(after.pos==before.pos)throw bad("movement blocked");
        }
        throw bad("path step limit");
    }
    private boolean[] knownWalkable(){
        boolean[] walk=new boolean[l().length()];
        for(int c=0;c<walk.length;c++)walk[c]=known(c)&&walkable(c)&&(!session.avoidTraps||!knownActiveTrap(l(),c));
        for(Mob m:l().mobs)if(m.isAlive()&&m.invisible<=0&&visible(m.pos))walk[m.pos]=false;
        walk[h().pos]=true;return walk;
    }
    private int routeStep(int from,int goal){
        boolean[] walk=knownWalkable();
        if(!session.avoidTraps)return JDollarPath.next(l().width(),l().height(),walk,from,goal);
        boolean[] danger=scriptDanger();
        com.watabou.utils.PathFinder.Path path=HazardEscapePolicy.find(l().width(),l().height(),from,goal,walk,danger,false,false);
        return path==null||path.isEmpty()?-1:path.getFirst();
    }
    private boolean[] scriptDanger(){
        boolean[] danger=SafePathing.environmentalHazards(h());
        BlobImmunity protection=h().buff(BlobImmunity.class);
        if(protection==null)return danger;
        Blob gas=l().blobs.get(ToxicGas.class);if(gas==null||gas.cur==null)return danger;
        // Distance to the nearest known non-gas cell, ignoring the current immunity only for the exit budget.
        boolean[] raw=danger.clone();for(int c=0;c<raw.length&&c<gas.cur.length;c++)if((visible(c)||c==h().pos)&&gas.cur[c]>0)raw[c]=true;
        JDollarLootRoutes exit=new JDollarLootRoutes(l().width(),l().height(),knownWalkable(),raw,h().pos);
        int safe=exit.nearestSafe(raw),dist=safe<0?raw.length:exit.distance(safe);
        if(protection.cooldown()<=Math.max(6f,(dist+3)/Math.max(.1f,h().speed())+2f))return raw;
        return danger;
    }
    private Object escapeStep(){
        boolean[] danger=scriptDanger();
        int from=h().pos;if(!danger[from])return null;
        JDollarLootRoutes routes=new JDollarLootRoutes(l().width(),l().height(),knownWalkable(),danger,from);
        int safe=routes.nearestSafe(danger);return safe<0?null:coordinates(routes.first(safe));
    }
    private Map<String,Object> coordinates(int c){Map<String,Object> f=new LinkedHashMap<>();f.put("X",(long)x(c));f.put("Y",(long)y(c));return Collections.unmodifiableMap(f);}
    /** One physical step, including an intermediate step out of a gas cloud. */
    private Object safeStep(List<Object> a){arity(a,2);Stamp before=ask(this::stamp);
        Stamp after=action(()->{int c=cell(a,0);requireCell(c);if(!l().adjacent(h().pos,c)||!knownWalkable()[c]||knownActiveTrap(l(),c))throw bad("unsafe step");boolean[] d=scriptDanger();if(d[c]&&!d[h().pos])throw bad("hazard entry");queue(new HeroAction.Move(c));});
        return before.floor!=after.floor||before.pos!=after.pos;
    }
    private Object waitTurns(List<Object> a){int n=count(a);for(int i=0;i<n;i++)action(()->h().rest(false));return true;}
    private List<EnemyHandle> enemies(){
        List<EnemyHandle> result=new ArrayList<>();
        for(Mob m:l().mobs)if(m.isAlive()&&m.alignment==Char.Alignment.ENEMY&&m.invisible<=0&&visible(m.pos))result.add(new EnemyHandle(m,l()));
        result.sort(Comparator.comparingInt(e->l().distance(h().pos,e.mob.pos)));return result;
    }
    private static final class EnemyHandle implements JDollarEnvironment.PublicValue {
        final Mob mob;final Level floor;final Map<String,Object> fields;
        EnemyHandle(Mob m,Level l){mob=m;floor=l;Map<String,Object> f=new LinkedHashMap<>();f.put("Name",m.name());f.put("X",(long)(m.pos%l.width()));f.put("Y",(long)(m.pos/l.width()));f.put("Boss",Char.hasProp(m,Char.Property.BOSS));f.put("Hunting",m.state==m.HUNTING);f.put("Speed",(double)m.speed());f.put("Immovable",Char.hasProp(m,Char.Property.IMMOVABLE));f.put("Attackable",Dungeon.hero.canAttack(m));f.put("Surprised",m.surprisedBy(Dungeon.hero));fields=Collections.unmodifiableMap(f);}
        public Object property(String name){if(!fields.containsKey(name))throw bad("unknown enemy property");return fields.get(name);}
        public String toString(){return String.valueOf(fields.get("Name"));}
    }
    private Mob enemy(Object obj){
        if(!(obj instanceof EnemyHandle))throw bad("expected visible enemy");EnemyHandle e=(EnemyHandle)obj;
        if(e.floor!=l()||!l().mobs.contains(e.mob)||!e.mob.isAlive()||e.mob.invisible>0||!visible(e.mob.pos)||e.mob.alignment!=Char.Alignment.ENEMY)throw bad("enemy no longer visible");return e.mob;
    }
    private static final class ItemHandle implements JDollarEnvironment.PublicValue {
        final Item item;final Map<String,Object> fields;
        ItemHandle(Item item,Hero h){this(item,h,false);}
        ItemHandle(Item item,Hero h,boolean prize){this.item=item;Map<String,Object> f=new LinkedHashMap<>();f.put("Name",item.name());f.put("Quantity",(long)item.quantity());f.put("Identified",item.isIdentified());f.put("Level",(long)item.visiblyUpgraded());f.put("Cursed",item.visiblyCursed());f.put("Equipped",item.isEquipped(h));f.put("Actions",Collections.unmodifiableList(new ArrayList<>(item.actions(h))));
            f.put("Kind",item instanceof Potion?"POTION":item instanceof Scroll?"SCROLL":item instanceof MeleeWeapon?"WEAPON":item instanceof Armor?"ARMOR":item instanceof Food?"FOOD":"OTHER");
            f.put("ID",item.isIdentified()?item.getClass().getSimpleName():"");
            f.put("Appearance",item instanceof Potion?((Potion)item).jdollarColor():item.name());
            f.put("CurseKnown",item.cursedKnown);f.put("PuzzlePrize",prize);
            int req=0; double rating=0;
            if(item instanceof MeleeWeapon){MeleeWeapon weapon=(MeleeWeapon)item;int lvl=item.visiblyUpgraded();req=weapon.STRReq(lvl);rating=(weapon.min(lvl)+weapon.max(lvl))/2.0/Math.max(0.1,weapon.DLY);}
            if(item instanceof Armor){Armor armor=(Armor)item;int lvl=item.visiblyUpgraded();req=armor.STRReq(lvl);rating=(armor.DRMin(lvl)+armor.DRMax(lvl))/2.0;}
            f.put("StrengthRequired",(long)req);f.put("Rating",rating);
            f.put("Tier",item instanceof MeleeWeapon?(long)((MeleeWeapon)item).tier:item instanceof Armor?(long)((Armor)item).tier:0L);
            // Restrict experiments to normal unidentified potions; custom brews/exotics may open selectors.
            f.put("Testable",item instanceof Potion&&!item.isIdentified()&&item.getClass().getPackage().equals(Potion.class.getPackage())&&item.actions(h).contains(Potion.AC_DRINK));
            fields=Collections.unmodifiableMap(f);}
        public Object property(String name){if(!fields.containsKey(name))throw bad("unknown item property");return fields.get(name);}
        public String toString(){return String.valueOf(fields.get("Name"));}
    }
    // Provenance is session memory, not a hidden item property. Use weak identity keys to avoid retaining discarded gear.
    private final Set<Item> puzzlePrizes=Collections.newSetFromMap(new WeakHashMap<Item,Boolean>());
    private List<ItemHandle> inventory(){List<ItemHandle> items=new ArrayList<>();for(Item i:h().belongings)if(h().belongings.contains(i)&&i.quantity()>0)items.add(new ItemHandle(i,h(),puzzlePrizes.contains(i)));return items;}
    private Item item(Object value){
        if(!(value instanceof ItemHandle))throw bad("expected inventory item");Item i=((ItemHandle)value).item;
        if(!h().belongings.contains(i)||i.quantity()<=0||i instanceof PortableJDollarTerminal)throw bad("item unavailable");
        if(!TaintedRogueAPI.allowed(h(),i))throw bad("item unavailable in current form");return i;
    }
    private ItemHandle find(String name){for(ItemHandle v:inventory())if(v.item.name().equalsIgnoreCase(name)||(v.item.isIdentified()||v.item instanceof Pickaxe||v.item instanceof ThrowingStone)&&v.item.getClass().getSimpleName().equalsIgnoreCase(name))return v;return null;}
    private Item selectInventory(String kind,String label){
        for(ItemHandle v:inventory()){
            Item i=v.item;
            switch(kind.toLowerCase(Locale.ROOT)){
                case "potion":if(i instanceof Potion&&(((Potion)i).jdollarColor().equalsIgnoreCase(label)||label.equalsIgnoreCase("red")&&((Potion)i).jdollarColor().equalsIgnoreCase("crimson")))return item(v);break;
                case "scroll":if(i instanceof Scroll&&((Scroll)i).jdollarRune().equalsIgnoreCase(label))return item(v);break;
                case "tarot":if(i instanceof TarotCard&&(i.getClass().getSimpleName().equalsIgnoreCase(label)||i.name().equalsIgnoreCase(label)))return item(v);break;
                case "item":if(i.name().equalsIgnoreCase(label)||i.isIdentified()&&i.getClass().getSimpleName().equalsIgnoreCase(label))return item(v);break;
                default:throw bad("unknown item selector: "+kind);
            }
        }
        throw bad("item not found");
    }
    private void use(Item item,String action){if(action==null||!item.actions(h()).contains(action))throw bad("item action not available");item.execute(h(),action);}
    private Object useItem(List<Object> a){
        if(a.size()<1||a.size()>2)throw bad("use! expects item [, action]");
        action(()->{Item i=item(a.get(0));use(i,a.size()==2?JDollarMemory.text(a.get(1)):i.defaultAction());});return true;
    }
    private Object useSelected(List<Object> a){arity(a,2);String kind=JDollarMemory.text(a.get(0)),label=JDollarMemory.text(a.get(1));action(()->{Item i=selectInventory(kind,label);use(i,i.defaultAction());});return true;}
    private Object itemAction(List<Object> a,String actionName){arity(a,1);action(()->use(item(a.get(0)),actionName));return true;}
    private Object target(List<Object> a){arity(a,2);action(()->{int c=cell(a,0);requireCell(c);if(!GameScene.jdollarTarget(c))throw bad("no target selector");});return true;}
    private Object itemTarget(List<Object> a,String actionName){arity(a,3);action(()->{Item i=item(a.get(0));int c=cell(a,1);requireCell(c);use(i,actionName);if(!GameScene.jdollarTarget(c))throw bad("no target selector");});return true;}
    private Object stairs(boolean down){
        // Use a visible/explored transition and the native transition action, never a teleport.
        int dest=ask(()->{LevelTransition best=null;int d=Integer.MAX_VALUE;for(LevelTransition t:l().transitions){if(!known(t.cell()))continue;boolean desc=t.type==LevelTransition.Type.REGULAR_EXIT||t.type==LevelTransition.Type.BRANCH_EXIT&&t.destDepth>Dungeon.depth||t.destDepth>Dungeon.depth;if(desc!=down)continue;int nd=l().distance(h().pos,t.cell());if(nd<d){d=nd;best=t;}}if(best==null)throw bad("no known transition");return best.cell();});
        Level old=ask(this::l);Stamp p=ask(this::stamp);int gx=ask(()->x(dest)),gy=ask(()->y(dest));int px=ask(()->x(h().pos)),py=ask(()->y(h().pos));
        if(p.pos!=dest)moveRelative(Arrays.asList((long)(gx-px),(long)(gy-py)));
        if(ask(this::l)!=old)return true;
        action(()->queue(new HeroAction.LvlTransition(dest)));return true;
    }
    private Map<String,Object> cellInfo(int c){
        Map<String,Object> f=new LinkedHashMap<>();f.put("X",(long)x(c));f.put("Y",(long)y(c));f.put("Visible",visible(c));f.put("Visited",l().visited[c]);f.put("Known",known(c));f.put("Danger",known(c)&&scriptDanger()[c]);
        if(!known(c)){f.put("Terrain","unknown");f.put("Passable",false);f.put("Enemy",null);f.put("Items",Collections.emptyList());f.put("Trap",false);return Collections.unmodifiableMap(f);}
        int terrain=l().map[c];if(terrain==Terrain.SECRET_DOOR)terrain=Terrain.WALL;if(terrain==Terrain.SECRET_TRAP)terrain=Terrain.EMPTY;
        f.put("Terrain",(long)terrain);f.put("Passable",walkable(c)&&terrain!=Terrain.WALL);f.put("Trap",knownActiveTrap(l(),c));
        EnemyHandle e=null;for(EnemyHandle m:enemies())if(m.mob.pos==c){e=m;break;}f.put("Enemy",e);
        Heap heap=visible(c)?l().heaps.get(c):null;List<Object> items=new ArrayList<>();if(heap!=null&&heap.type==Heap.Type.HEAP&&!heap.isEmpty())items.add(heap.peek().name());f.put("Items",Collections.unmodifiableList(items));return Collections.unmodifiableMap(f);
    }
    /** Public terrain snapshot, row-major. Unknown cells are -1; secrets stay masked. */
    private List<Long> knownMap(){
        List<Long> cells=new ArrayList<>(l().length());
        for(int c=0;c<l().length();c++){
            int t=known(c)?l().map[c]:-1;
            if(t==Terrain.SECRET_DOOR)t=Terrain.WALL;
            if(t==Terrain.SECRET_TRAP)t=Terrain.EMPTY;
            cells.add((long)t);
        }
        return Collections.unmodifiableList(cells);
    }
    /** Actual discovered doors, not guesses based on narrow corridors. */
    private List<Map<String,Object>> doors(){
        List<Map<String,Object>> result=new ArrayList<>();
        for(int c=0;c<l().length();c++)if(known(c)&&(l().map[c]==Terrain.DOOR||l().map[c]==Terrain.OPEN_DOOR)){
            Map<String,Object> f=new LinkedHashMap<>();f.put("X",(long)x(c));f.put("Y",(long)y(c));result.add(Collections.unmodifiableMap(f));
        }
        result.sort(Comparator.comparingInt(v->l().distance(h().pos,cell(((Long)v.get("X")).intValue(),((Long)v.get("Y")).intValue()))));
        return Collections.unmodifiableList(result);
    }
    /** Generic threat-aware route table. Only currently visible enemies are included.
     * Script decides which destination and which tactic to use. */
    private List<Map<String,Object>> retreatRoutes(){
        List<EnemyHandle> observed=enemies();int[] positions=new int[observed.size()];
        for(int i=0;i<positions.length;i++)positions[i]=observed.get(i).mob.pos;
        return JDollarRetreatRoutes.snapshot(l().width(),l().height(),knownWalkable(),scriptDanger(),h().pos,positions);
    }
    /** A single safe step to a known goal; no turn is spent on a query. */
    private Object pathStep(List<Object> a){
        arity(a,2);return ask(()->{
            int goal=cell(a,0);requireCell(goal);
            int step=routeStep(h().pos,goal);if(step<0)return null;
            Map<String,Object> f=new LinkedHashMap<>();f.put("X",(long)x(step));f.put("Y",(long)y(step));return Collections.unmodifiableMap(f);
        });
    }
    private Object emotion(List<Object> a){
        arity(a,1);String name=JDollarMemory.text(a.get(0)).toUpperCase(Locale.ROOT);
        if(!Arrays.asList("SLEEP","QUESTION","ALERT","THINK","CLEAR").contains(name))throw bad("unknown emotion");
        return ask(()->{if(h().sprite instanceof com.shatteredpixel.shatteredpixeldungeon.sprites.HeroSprite)
            ((com.shatteredpixel.shatteredpixeldungeon.sprites.HeroSprite)h().sprite).jdollarEmotion(name);return true;});
    }
    // Locked objects use the native journal, not backpack counts. No contents of closed chests are exposed.
    private Key requiredKey(int c,Heap heap){
        if(heap!=null)return heap.requiredKey();
        switch(l().map[c]){case Terrain.LOCKED_DOOR:return new IronKey(Dungeon.depth);case Terrain.CRYSTAL_DOOR:return new CrystalKey(Dungeon.depth);case Terrain.LOCKED_EXIT:return new WornKey(Dungeon.depth);default:return null;}
    }
    private boolean ordinaryLock(int c){int t=l().map[c];return t==Terrain.LOCKED_DOOR||t==Terrain.CRYSTAL_DOOR||t==Terrain.LOCKED_EXIT||t==Terrain.RED_DOOR;}
    private boolean hasDoorKey(int c){if(l().map[c]==Terrain.RED_DOOR)return h().belongings.getItem(RedKey.class)!=null;Key key=requiredKey(c,null);return key!=null&&Notes.keyCount(key)>0;}
    private boolean observedPrize(int c){
        if(puzzleFloor!=l()||!visible(c))return false;
        Room r=RegionalRooms.at(l(),c);if(r==null)return false;
        if(r instanceof AttractionPortalRoom&&portalVault())return true;
        for(int seen:puzzleMemory.keySet())if(RegionalRooms.at(l(),seen)==r)return true;
        // Keep the provenance after a barrier has been cleared.
        return observedPuzzleRooms.contains(r);
    }
    private String lootKind(Heap heap){
        if(heap.type==Heap.Type.HEAP){Item top=heap.peek();if(top instanceof Pickaxe||top instanceof Bomb||top instanceof ThrowingStone||top.isIdentified()&&(top instanceof PotionOfFrost||top instanceof PotionOfPurity||top instanceof PotionOfLevitation||top instanceof com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfInvisibility||top instanceof ScrollOfTeleportation))return "PUZZLE";return top instanceof Key||top instanceof RedKey?"KEY":top instanceof Food?"FOOD":observedPrize(heap.pos)?"PRIZE":top instanceof Potion?"POTION":top instanceof Scroll?"SCROLL":"HEAP";}
        return observedPrize(heap.pos)?"PRIZE":"CHEST";
    }
    private boolean collectable(Heap heap){return heap!=null&&!heap.isEmpty()&&!heap.hidden&&heap.type!=Heap.Type.FOR_SALE&&heap.type!=Heap.Type.IMPOSSIBLE_CHEST&&heap.type!=Heap.Type.STASIS_CHEST;}
    private static final class SeenLoot {final String kind;final boolean approach;final Key key;SeenLoot(String kind,boolean approach,Key key){this.kind=kind;this.approach=approach;this.key=key;}}
    private final Map<Integer,SeenLoot> lootMemory=new LinkedHashMap<>();
    private Level lootFloor;
    private List<Map<String,Object>> lootTargets(){
        if(lootFloor!=l()){lootFloor=l();lootMemory.clear();}
        boolean[] danger=scriptDanger();
        boolean[] walk=knownWalkable();
        JDollarLootRoutes routes=new JDollarLootRoutes(l().width(),l().height(),walk,danger,h().pos);
        // Only update memories with cells the hero can currently see. Do not inspect unseen chest contents.
        for(Iterator<Integer> it=lootMemory.keySet().iterator();it.hasNext();){int c=it.next();if(visible(c))it.remove();}
        for(Heap heap:l().heaps.valueList())if(visible(heap.pos)&&collectable(heap))lootMemory.put(heap.pos,new SeenLoot(lootKind(heap),heap.type!=Heap.Type.HEAP,requiredKey(heap.pos,heap)));
        List<Map<String,Object>> result=new ArrayList<>();
        for(Map.Entry<Integer,SeenLoot> entry:lootMemory.entrySet()){
            int c=entry.getKey();SeenLoot seen=entry.getValue();
            Key key=seen.key; // requirement remembered from the last visible observation
            if(key!=null&&Notes.keyCount(key)<1)continue;
            if(danger[c]||knownActiveTrap(l(),c))continue;
            if(visible(c)){Char occupant=Actor.findChar(c);if(occupant!=null&&occupant!=h()&&occupant.invisible<=0)continue;}
            addLootTarget(result,routes,c,seen.kind,seen.approach,visible(c));
        }
        for(int c=0;c<l().length();c++)if(known(c)&&ordinaryLock(c)&&!danger[c]){
            if(hasDoorKey(c))addLootTarget(result,routes,c,"LOCK",true,visible(c));
        }
        result.sort(Comparator.comparingLong(v->(Long)v.get("Distance")));
        return Collections.unmodifiableList(result);
    }
    /** Known descending transitions, no automatic traversal or secret exits. */
    private Object downStep(){
        if(l().locked)return null;boolean[] danger=scriptDanger();
        JDollarLootRoutes routes=new JDollarLootRoutes(l().width(),l().height(),knownWalkable(),danger,h().pos);
        int best=-1;for(LevelTransition t:l().transitions){int c=t.cell();if(!known(c)||danger[c]||routes.distance(c)<0)continue;
            boolean desc=t.type==LevelTransition.Type.REGULAR_EXIT||t.destDepth>Dungeon.depth;if(desc&&(best<0||routes.distance(c)<routes.distance(best)))best=c;}
        if(best<0)return null;Map<String,Object> f=new LinkedHashMap<>(coordinates(routes.first(best)));f.put("Ready",best==h().pos);return Collections.unmodifiableMap(f);
    }
    /** Reachable, known cells bordering unexplored territory. The script selects one. */
    private List<Map<String,Object>> frontiers(){
        boolean[] danger=scriptDanger();JDollarLootRoutes routes=new JDollarLootRoutes(l().width(),l().height(),knownWalkable(),danger,h().pos);
        List<Map<String,Object>> result=new ArrayList<>();int w=l().width(),height=l().height();
        for(int c=0;c<l().length();c++)if(routes.distance(c)>0&&!danger[c]){
            boolean edge=false;int cx=x(c),cy=y(c);for(int dy=-1;dy<=1&&!edge;dy++)for(int dx=-1;dx<=1;dx++){
                int nx=cx+dx,ny=cy+dy;if(Math.abs(dx)+Math.abs(dy)!=1||nx<0||ny<0||nx>=w||ny>=height)continue;if(!known(nx+ny*w)){edge=true;break;}}
            if(edge){Map<String,Object> f=new LinkedHashMap<>(coordinates(c));int step=routes.first(c);f.put("StepX",(long)x(step));f.put("StepY",(long)y(step));f.put("Distance",(long)routes.distance(c));result.add(Collections.unmodifiableMap(f));}
        }result.sort(Comparator.comparingLong(v->(Long)v.get("Distance")));return Collections.unmodifiableList(result);
    }
    private void addLootTarget(List<Map<String,Object>> result,JDollarLootRoutes routes,int c,String kind,boolean approach,boolean seen){
        int dest=approach?routes.bestApproach(c):c;
        if(dest<0||routes.distance(dest)<0)return;
        // A remembered chest can be approached but not opened without seeing it.
        boolean ready=dest==h().pos&&seen;
        if(!ready&&dest==h().pos)return;
        int step=ready?dest:routes.first(dest);
        if(step<0)return;
        Map<String,Object> f=new LinkedHashMap<>(coordinates(c));f.put("Kind",kind);f.put("Distance",(long)routes.distance(dest));f.put("Ready",ready);f.put("StepX",(long)x(step));f.put("StepY",(long)y(step));result.add(Collections.unmodifiableMap(f));
    }
    /** Perform exactly one native pickup/open/unlock action, and report actual state change. */
    private Object takeLoot(List<Object> a){arity(a,2);
        int c=ask(()->cell(a,0));Level floor=ask(this::l);
        final Heap[] original=new Heap[1];final Heap.Type[] type=new Heap.Type[1];final Item[] top=new Item[1];final int[] terrain=new int[1];final boolean[] prize=new boolean[1];
        action(()->{
            if(l()!=floor||!visible(c)||!TaintedRogueAPI.canInteract(h())||knownActiveTrap(l(),c)||scriptDanger()[c])throw bad("loot unavailable");
            if(Actor.findChar(c)!=null&&Actor.findChar(c)!=h())throw bad("occupied loot");
            Heap heap=l().heaps.get(c);original[0]=heap;terrain[0]=l().map[c];
            if(collectable(heap)){
                type[0]=heap.type;top[0]=heap.peek();prize[0]=heap.type==Heap.Type.HEAP&&observedPrize(c);Key key=requiredKey(c,heap);
                if(key!=null&&Notes.keyCount(key)<1)throw bad("key required");
                if(heap.type==Heap.Type.HEAP){if(h().pos!=c)throw bad("stand on item first");queue(new HeroAction.PickUp(c));}
                else {if(h().pos!=c&&!l().adjacent(h().pos,c))throw bad("approach chest first");queue(new HeroAction.OpenChest(c));}
            }else if(heap==null&&ordinaryLock(c)){
                if(!l().adjacent(h().pos,c)||!hasDoorKey(c))throw bad("lock unavailable");queue(new HeroAction.Unlock(c));
            }else throw bad("no collectible object");
        });
        return ask(()->{if(l()!=floor)return true;Heap now=l().heaps.get(c);if(original[0]==null)return terrain[0]!=l().map[c];
            if(prize[0]&&top[0]!=null&&(top[0] instanceof Armor||top[0] instanceof MeleeWeapon)&&h().belongings.contains(top[0]))puzzlePrizes.add(top[0]);
            return now!=original[0]||now.isEmpty()||now.type!=type[0]||now.peek()!=top[0];});
    }
    private List<Map<String,Object>> talents(){
        List<Map<String,Object>> result=new ArrayList<>();
        for(int i=0;i<h().talents.size();i++)for(Map.Entry<Talent,Integer> entry:h().talents.get(i).entrySet()){
            Talent t=entry.getKey();int rank=entry.getValue();Map<String,Object> f=new LinkedHashMap<>();
            f.put("ID",t.name());f.put("Name",t.title());f.put("Description",t.desc());f.put("Tier",(long)i+1);f.put("Level",(long)rank);f.put("MaxLevel",(long)t.maxPoints());f.put("Available",h().talentPointsAvailable(i+1)>0&&rank<t.maxPoints());result.add(Collections.unmodifiableMap(f));
        }return Collections.unmodifiableList(result);
    }
    private Map<String,Object> talent(String id){for(Map<String,Object> t:talents())if(t.get("ID").equals(id))return t;return null;}
    private Object upgradeTalent(List<Object> a){arity(a,1);String id=JDollarMemory.text(a.get(0));return ask(()->{Map<String,Object> t=talent(id);if(t==null||!Boolean.TRUE.equals(t.get("Available")))return false;Talent value=Talent.valueOf(id);int old=h().pointsInTalent(value);h().upgradeTalent(value);return h().pointsInTalent(value)>old;});}
    /** Journal keys only; ordinary items are returned by inventory.Items. */
    private List<Map<String,Object>> keys(){List<Map<String,Object>> result=new ArrayList<>();for(Notes.KeyRecord key:Notes.getRecords(Notes.KeyRecord.class))if(key.belongsTo(Dungeon.depth,Dungeon.branch)){
        Map<String,Object> f=new LinkedHashMap<>();f.put("ID",key.type().getSimpleName());f.put("Quantity",(long)key.quantity());result.add(Collections.unmodifiableMap(f));}return Collections.unmodifiableList(result);}
    private List<Map<String,Object>> equipment(){List<Map<String,Object>> result=new ArrayList<>();for(ItemHandle item:inventory())if(item.item.isEquipped(h()))result.add(item.fields);return Collections.unmodifiableList(result);}
    /** Standard potions known to be safe or untested. Reject confirmed throw-only potions, rather than opening a confirmation modal. */
    /** Safe equipment action for automation, without opening a dual-wield choice window. */
    private Object equipSafe(List<Object> a){arity(a,1);final Item[] candidate=new Item[1];
        action(()->{Item i=item(a.get(0));if(!(i instanceof MeleeWeapon||i instanceof Armor)||i.visiblyCursed()||i.isEquipped(h())||h().subClass==HeroSubClass.CHAMPION)throw bad("equipment unavailable");
            int req=i instanceof MeleeWeapon?((MeleeWeapon)i).STRReq(i.visiblyUpgraded()):((Armor)i).STRReq(i.visiblyUpgraded());if(req>h().STR())throw bad("too heavy");if(MechanicalHunterAPI.robot(h())||TaintedMageAPI.isMage(h()))throw bad("class cannot equip");if(i instanceof MeleeWeapon&&h().heroClass==HeroClass.MAGE&&h().belongings.weapon() instanceof com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MagesStaff)throw bad("preserve mage staff");candidate[0]=i;use(i,EquipableItem.AC_EQUIP);});
        return ask(()->candidate[0].isEquipped(h()));
    }
    /** Use a recognized inventory scroll on a chosen item, via the normal read and selector code. */
    private Object readOn(List<Object> a){arity(a,2);final Scroll[] scroll=new Scroll[1];final int[] quantity=new int[1];
        action(()->{
            Item source=item(a.get(0)),target=item(a.get(1));
            if(!(source instanceof Scroll)||!source.isIdentified()||source==target||!source.actions(h()).contains(Scroll.AC_READ))throw bad("known scroll required");
            if(source instanceof ScrollOfIdentify){if(target.isIdentified())throw bad("already identified");}
            else if(source instanceof ScrollOfRemoveCurse){if(!target.visiblyCursed())throw bad("known curse required");}
            else if(source instanceof ScrollOfUpgrade){if(!target.isUpgradable()||TaintedHeroAPI.warrior(h()))throw bad("upgrade unavailable");}
            else throw bad("unsupported inventory scroll");
            scroll[0]=(Scroll)source;quantity[0]=source.quantity();use(source,Scroll.AC_READ);
            if(ProgrammingChallenge.selectingItem()){
                try{ProgrammingChallenge.selectItemForScript(target);}
                catch(RuntimeException ex){if(ProgrammingChallenge.selectingItem())ProgrammingChallenge.selectItem(null);throw ex;}
            }
        });
        return ask(()->!h().belongings.contains(scroll[0])||scroll[0].quantity()<quantity[0]);
    }
    private Object drinkPotion(List<Object> a){arity(a,1);final Potion[] potion=new Potion[1];final int[] quantity=new int[1];
        action(()->{Item i=item(a.get(0));if(!(i instanceof Potion)||!i.actions(h()).contains(Potion.AC_DRINK)||!TaintedRogueAPI.canInteract(h()))throw bad("not drinkable");Potion p=(Potion)i;if(p.isKnown()&&Potion.AC_THROW.equals(p.defaultAction())&&!(p instanceof PotionOfPurity)&&!(p instanceof PotionOfLevitation))throw bad("known throwing potion");potion[0]=p;quantity[0]=p.quantity();use(p,Potion.AC_DRINK);});
        return ask(()->!h().belongings.contains(potion[0])||potion[0].quantity()<quantity[0]);
    }
    /** Observable puzzle obstacles, remembered only until revisited. Coordinates and approach
     * geometry are public observations; the script chooses the consumable and action. */
    private Level puzzleFloor;
    private final Map<Integer,String> puzzleMemory=new LinkedHashMap<>();
    private final Set<Room> observedPuzzleRooms=Collections.newSetFromMap(new IdentityHashMap<Room,Boolean>());
    private boolean observedPortal;
    private void resetPuzzleMemory(){if(puzzleFloor!=l()){puzzleFloor=l();puzzleMemory.clear();observedPuzzleRooms.clear();observedPortal=false;}}
    private boolean blobAt(Class<? extends Blob> type,int c){Blob b=l().blobs.get(type);return b!=null&&b.cur!=null&&c<b.cur.length&&b.cur[c]>0;}
    private String puzzleClue(int c){
        // Only called for visible cells. Room membership disambiguates otherwise identical ordinary hazards.
        Room r=RegionalRooms.at(l(),c);int t=l().map[c];
        if(t==Terrain.ATTRACTION_RUNE&&r instanceof AttractionPortalRoom)return "RUNE";
        if(t==Terrain.CATACOMB_CRACKED&&r instanceof StoneBarrierRoom)return "STONE";
        if(r instanceof MagicalFireRoom&&blobAt(MagicalFireRoom.EternalFire.class,c))return "FIRE";
        if(r instanceof ToxicGasRoom&&blobAt(ToxicGas.class,c)&&!h().isImmune(ToxicGas.class))return "GAS";
        if(r instanceof MinedPassageRoom&&knownActiveTrap(l(),c)&&l().traps.get(c) instanceof BearTrap)return "MINE";
        if(r instanceof TrapsRoom&&(t==Terrain.CHASM||knownActiveTrap(l(),c)))return "LEVITATION";
        if(r instanceof PoolRoom&&visible(c)&&Actor.findChar(c) instanceof com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Piranha&&Actor.findChar(c).invisible<=0)return "POOL";
        return null;
    }
    private boolean portalVault(){resetPuzzleMemory();return observedPortal&&com.shatteredpixel.shatteredpixeldungeon.levels.rooms.AttractionPortals.inVault(l(),h());}
    private boolean portalSource(){Room r=RegionalRooms.at(l(),h().pos);return observedPortal&&r instanceof AttractionPortalRoom&&((AttractionPortalRoom)r).source(l().cellToPoint(h().pos));}
    private List<Integer> nearby(int c,int radius){List<Integer> cells=new ArrayList<>();for(int yy=Math.max(0,y(c)-radius);yy<=Math.min(l().height()-1,y(c)+radius);yy++)for(int xx=Math.max(0,x(c)-radius);xx<=Math.min(l().width()-1,x(c)+radius);xx++)cells.add(xx+yy*l().width());return cells;}
    private List<Map<String,Object>> puzzleClues(){
        resetPuzzleMemory();
        for(int c=0;c<l().length();c++)if(visible(c)){
            String kind=puzzleClue(c);if(kind==null)puzzleMemory.remove(c);else{puzzleMemory.put(c,kind);Room r=RegionalRooms.at(l(),c);if(r!=null)observedPuzzleRooms.add(r);if(kind.equals("RUNE"))observedPortal=true;}
        }
        boolean[] danger=scriptDanger();boolean[] walk=knownWalkable();
        JDollarLootRoutes routes=new JDollarLootRoutes(l().width(),l().height(),walk,danger,h().pos);
        List<Map<String,Object>> result=new ArrayList<>();
        for(Map.Entry<Integer,String> e:puzzleMemory.entrySet()){
            int c=e.getKey();String kind=e.getValue();int aim=c,stand=-1;
            if(kind.equals("RUNE")){if(portalSource())stand=h().pos;else if(routes.distance(c)>=0)stand=c;}
            else if(kind.equals("GAS")||kind.equals("LEVITATION")||kind.equals("POOL"))stand=routes.bestApproach(c);
            else if(kind.equals("FIRE")||kind.equals("MINE")){
                // Keep out of the eternal flame's adjacent burn radius and use an unobstructed throw.
                int best=Integer.MAX_VALUE;
                for(int a:nearby(c,4))if(routes.distance(a)>=0&&visible(a)&&!danger[a]&&l().distance(a,c)>=(kind.equals("FIRE")?2:1)){
                    if(new com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica(a,c,com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica.PROJECTILE).collisionPos!=c)continue;
                    if(routes.distance(a)<best){best=routes.distance(a);stand=a;}
                }
                if(stand<0&&!visible(c))stand=routes.bestApproach(c);
            }else if(kind.equals("STONE")){
                // Bomb lands on ordinary floor next to the barrier; throw from outside its blast.
                // Pick only currently visible landing tiles, so a blocked trajectory never burns a bomb.
                int best=Integer.MAX_VALUE;
                for(int a:nearby(c,1))if(visible(a)&&walk[a]&&!danger[a]&&l().adjacent(a,c)&&l().heaps.get(a)==null){
                    for(int b:nearby(a,4))if(routes.distance(b)>=0&&!danger[b]&&visible(b)&&l().distance(a,b)>=2&&l().distance(a,b)<=4){
                        // Use the ordinary projectile geometry, not an invented path through walls.
                        if(new com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica(b,a,com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica.PROJECTILE).collisionPos!=a)continue;
                        int score=routes.distance(b);if(score<best){best=score;stand=b;aim=a;}
                    }
                }
            }
            boolean reachable=stand>=0&&routes.distance(stand)>=0&&!danger[stand];
            int step=reachable?routes.first(stand):h().pos;Map<String,Object> f=new LinkedHashMap<>(coordinates(c));
            f.put("Kind",kind);f.put("Visible",visible(c));f.put("Reachable",reachable);f.put("Ready",reachable&&stand==h().pos&&(visible(aim)||kind.equals("RUNE")&&portalSource()));
            f.put("Distance",reachable?(long)routes.distance(stand):999999L);f.put("StepX",(long)x(step));f.put("StepY",(long)y(step));
            f.put("AimX",(long)x(aim));f.put("AimY",(long)y(aim));result.add(Collections.unmodifiableMap(f));
            if(kind.equals("STONE")){
                int approach=routes.bestApproach(c);boolean ok=approach>=0&&routes.distance(approach)>=0&&!danger[approach];int first=ok?routes.first(approach):h().pos;
                Map<String,Object> mining=new LinkedHashMap<>(coordinates(c));mining.put("Kind","MASONRY");mining.put("Visible",visible(c));mining.put("Reachable",ok);mining.put("Ready",ok&&approach==h().pos&&visible(c));mining.put("Distance",ok?(long)routes.distance(approach):999999L);mining.put("StepX",(long)x(first));mining.put("StepY",(long)y(first));mining.put("AimX",(long)x(c));mining.put("AimY",(long)y(c));result.add(Collections.unmodifiableMap(mining));
            }
        }
        result.sort(Comparator.comparingLong(v->(Long)v.get("Distance")));return Collections.unmodifiableList(result);
    }
    /** One ordinary rest action. Re-check native regeneration, hunger and visible threats before each turn. */
    private boolean canRecover(){
        Hunger hunger=h().buff(Hunger.class);
        if(h().HP>=h().HT||!Regeneration.regenOn()||h().buff(Regeneration.class)==null||MechanicalHunterAPI.robot(h())||TaintedRogueAPI.ghost(h())||h().isStarving()||l().locked||h().rooted||h().flying||h().buff(BlobImmunity.class)!=null||!enemies().isEmpty()||knownActiveTrap(l(),h().pos)||scriptDanger()[h().pos])return false;
        if(hunger!=null&&hunger.hunger()>=250)return false;
        for(Buff b:h().buffs())if(b.type==Buff.buffType.NEGATIVE&&b.icon()!=BuffIndicator.NONE)return false;
        return true;
    }
    private Object recover(List<Object> a){arity(a,0);if(!ask(this::canRecover))return false;Stamp before=ask(this::stamp);Stamp after=action(()->{if(canRecover())h().rest(false);});return after.turn!=before.turn;}
    /** Check the actual native landing point before committing a valuable projectile. */
    private Object checkedThrow(List<Object> a){arity(a,4);String mode=JDollarMemory.text(a.get(3));
        final Item[] used=new Item[1];final int[] quantity=new int[1];
        action(()->{Item i=item(a.get(0));int c=cell(a,1);if(!visible(c)||!enemies().isEmpty()||i.isEquipped(h())||i.throwPos(h(),c)!=c)throw bad("unsafe projectile target");
            String verb=Item.AC_THROW;
            if(mode.equals("BOMB")){
                if(i.getClass()!=Bomb.class||((Bomb)i).fuse!=null||l().distance(h().pos,c)<=((Bomb)i).navigationBlastRange())throw bad("unsafe blast");
                boolean masonry=false;for(int blastCell:nearby(c,1))if(visible(blastCell)&&l().map[blastCell]==Terrain.CATACOMB_CRACKED&&RegionalRooms.mineable(l(),blastCell))masonry=true;if(!masonry)throw bad("no visible masonry in blast");
                for(Heap heap:l().heaps.valueList())if(visible(heap.pos)&&l().distance(c,heap.pos)<=((Bomb)i).navigationBlastRange())throw bad("visible loot in blast");
                verb="LIGHTTHROW";
            }else if(mode.equals("FROST")){if(!(i instanceof PotionOfFrost)||!i.isIdentified()||!blobAt(MagicalFireRoom.EternalFire.class,c)||l().distance(h().pos,c)<2)throw bad("known frost and visible eternal fire required");}
            else if(mode.equals("STONE")){if(!(i instanceof ThrowingStone)||!knownActiveTrap(l(),c)||!(l().traps.get(c) instanceof BearTrap))throw bad("safe disarming target required");}
            else throw bad("unknown throw mode");
            used[0]=i;quantity[0]=i.quantity();use(i,verb);if(!GameScene.jdollarTarget(c))throw bad("no target selector");
        });return ask(()->!h().belongings.contains(used[0])||used[0].quantity()<quantity[0]);
    }
    /** Native mining action; no ability to destroy arbitrary walls or bypass mining rules. */
    private Object mineObserved(List<Object> a){arity(a,2);int c=ask(()->cell(a,0));Level old=ask(this::l);action(()->{if(l()!=old||!visible(c)||!l().adjacent(h().pos,c)||l().map[c]!=Terrain.CATACOMB_CRACKED||!RegionalRooms.mineable(l(),c)||h().belongings.getItem(Pickaxe.class)==null||!enemies().isEmpty())throw bad("mineable visible masonry and pickaxe required");queue(new HeroAction.Mine(c));});return ask(()->l()==old&&l().map[c]!=Terrain.CATACOMB_CRACKED);}
    /** Native non-targeted teleportation scroll; no teleport destination exposed. */
    private Object portalRead(List<Object> a){arity(a,1);final boolean[] wasVault=new boolean[1];
        action(()->{Item i=item(a.get(0));wasVault[0]=portalVault();if(!(i instanceof ScrollOfTeleportation)||!i.isIdentified()||(!portalSource()&&!wasVault[0])||!enemies().isEmpty())throw bad("known teleportation scroll in observed portal required");use(i,Scroll.AC_READ);});
        return ask(()->portalVault()!=wasVault[0]);
    }
    private List<Map<String,Object>> worldItems(){List<Map<String,Object>> a=new ArrayList<>();for(Heap heap:l().heaps.valueList())if(visible(heap.pos)&&!heap.isEmpty()){
        Map<String,Object> f=new LinkedHashMap<>();f.put("X",(long)x(heap.pos));f.put("Y",(long)y(heap.pos));f.put("Name",heap.type==Heap.Type.HEAP?heap.peek().name():heap.type.name());a.add(Collections.unmodifiableMap(f));
    }a.sort(Comparator.comparingInt(v->l().distance(h().pos,cell(((Long)v.get("X")).intValue(),((Long)v.get("Y")).intValue()))));return a;}
    private static final class Ingredient {final Item item;final int quantity;Ingredient(Item item,int quantity){this.item=item;this.quantity=quantity;}}
    private void checkAlchemy(){if(ingredientLevel!=l()){ingredients.clear();ingredientLevel=l();}if(!AlchemyScene.jdollarAvailable())throw bad("no accessible alchemy pot");}
    private ArrayList<Item> previewIngredients(){checkAlchemy();ArrayList<Item> a=new ArrayList<>();IdentityHashMap<Item,Integer> used=new IdentityHashMap<>();for(Ingredient v:ingredients){if(!h().belongings.contains(v.item)||v.item.isEquipped(h())||!AlchemyScene.jdollarUsable(v.item))throw bad("ingredient unavailable");int n=used.getOrDefault(v.item,0)+v.quantity;used.put(v.item,n);if(n>v.item.quantity())throw bad("not enough ingredients");a.add(v.item.duplicate().quantity(v.quantity));}return a;}
    private Object putIngredient(List<Object> a){if(a.size()<1||a.size()>2)throw bad("put! expects item [, quantity]");return ask(()->{checkAlchemy();Item i=item(a.get(0));int n=a.size()==2?integer(a.get(1)):1;if(n<1||n>i.quantity()||ingredients.size()>=6||i.isEquipped(h())||!AlchemyScene.jdollarUsable(i))throw bad("invalid ingredient");ingredients.add(new Ingredient(i,n));try{previewIngredients();}catch(RuntimeException ex){ingredients.remove(ingredients.size()-1);throw ex;}return true;});}
    private Object removeIngredient(List<Object> a){arity(a,1);return ask(()->{checkAlchemy();Item i=item(a.get(0));for(Iterator<Ingredient> it=ingredients.iterator();it.hasNext();)if(it.next().item==i){it.remove();return true;}return false;});}
    private Object brew(List<Object> a){if(a.size()>1)throw bad("brew! expects optional recipe index");int index=a.isEmpty()?0:integer(a.get(0));return ask(()->{ArrayList<Item> preview=previewIngredients();ArrayList<Item> originals=new ArrayList<>();int[] quantities=new int[ingredients.size()];for(int i=0;i<ingredients.size();i++){originals.add(ingredients.get(i).item);quantities[i]=ingredients.get(i).quantity;}String result=AlchemyScene.jdollarBrew(preview,originals,quantities,index);ingredients.clear();return result;});}

    JDollarEnvironment environment(){
        getter("hero","HP",()->(long)h().HP);getter("hero","MaxHP",()->(long)h().HT);getter("hero","STR",()->(long)h().STR());getter("hero","LVL",()->(long)h().lvl);getter("hero","EXP",()->(long)h().exp);
        getter("hero","Hunger",()->{Hunger b=h().buff(Hunger.class);return b==null?0L:(long)b.hunger();});getter("hero","PositionX",()->(long)x(h().pos));getter("hero","PositionY",()->(long)y(h().pos));getter("hero","Alive",()->h().isAlive());
        getter("hero","Buffs",()->{List<String> a=new ArrayList<>();for(Buff b:h().buffs())if(b.icon()!=BuffIndicator.NONE)a.add(b.name());return a;});
        getter("hero","Class",()->h().heroClass.name());getter("hero","AilmentCount",()->{long count=0;for(Buff b:h().buffs())if(b.type==Buff.buffType.NEGATIVE&&b.icon()!=BuffIndicator.NONE)count++;return count;});getter("hero","InWater",()->l().water[h().pos]);getter("hero","InDanger",()->scriptDanger()[h().pos]);
        getter("hero","Equipment",this::equipment);getter("hero","TalentList",this::talents);
        method("hero","talent!list",a->{arity(a,0);return ask(this::talents);});
        method("hero","talent!points",a->{arity(a,1);int tier=integer(a.get(0));if(tier<1||tier>4)throw bad("invalid tier");return ask(()->(long)h().talentPointsAvailable(tier));});
        method("hero","talent!level",a->{arity(a,1);return ask(()->{Map<String,Object> t=talent(JDollarMemory.text(a.get(0)));return t==null?0L:t.get("Level");});});
        method("hero","talent!canUpgrade",a->{arity(a,1);return ask(()->{Map<String,Object> t=talent(JDollarMemory.text(a.get(0)));return t!=null&&Boolean.TRUE.equals(t.get("Available"));});});
        method("hero","talent!upgrade",this::upgradeTalent);
        getter("world","PuzzleClues",this::puzzleClues);getter("world","PortalVault",this::portalVault);getter("hero","CanRecover",this::canRecover);method("hero","recover!",this::recover);method("hero","throw!checked",this::checkedThrow);method("hero","portal!read",this::portalRead);method("hero","mine!observed",this::mineObserved);
        getter("world","LootTargets",this::lootTargets);getter("world","DownStep",this::downStep);getter("world","Frontiers",this::frontiers);getter("inventory","Keys",this::keys);
        getter("world","EscapeStep",this::escapeStep);method("hero","step!",this::safeStep);
        method("hero","loot!take",this::takeLoot);method("hero","drink!",this::drinkPotion);method("hero","equipSafe!",this::equipSafe);method("hero","read!on",this::readOn);
        getter("hero","Speed",()->(double)h().speed());getter("hero","CanSurprise",()->h().canSurpriseAttack());
        getter("world","Map",this::knownMap);getter("world","Doors",this::doors);getter("world","RetreatRoutes",this::retreatRoutes);method("world","path!step",this::pathStep);
        method("hero","avoidTraps!",a->{arity(a,1);session.avoidTraps=JDollarMemory.bool(a.get(0));return true;});
        method("hero","emotion!show",this::emotion);
        getter("world","EnemyNear",()->!enemies().isEmpty());getter("world","EnemyCount",()->(long)enemies().size());getter("world","Enemies",this::enemies);getter("world","NearestEnemy",()->{List<EnemyHandle>a=enemies();return a.isEmpty()?null:a.get(0);});
        getter("world","ItemNear",()->!worldItems().isEmpty());getter("world","Items",this::worldItems);getter("world","NearestItem",()->{List<Map<String,Object>>a=worldItems();return a.isEmpty()?null:a.get(0);});
        getter("world","SpecialRoom",()->com.shatteredpixel.shatteredpixeldungeon.levels.rooms.RegionalRooms.puzzle(l(),h().pos));
        method("tools","std!pause",a->{arity(a,0);session.pause();return null;});
        getter("world","Depth",()->(long)Dungeon.depth);getter("world","Region",()->RouteGame.currentFloor()==null?"unknown":RouteGame.currentFloor().region);getter("world","BossFloor",Dungeon::bossLevel);getter("world","Width",()->(long)l().width());getter("world","Height",()->(long)l().height());getter("world","Turn",this::turn);
        method("world","cell!",a->{arity(a,2);return ask(()->cellInfo(cell(a,0)));});
        getter("inventory","Items",this::inventory);getter("inventory","Count",()->(long)inventory().size());getter("inventory","FreeSlots",()->(long)Math.max(0,h().belongings.backpack.capacity()-h().belongings.backpack.items.size()));method("inventory","find!",a->{arity(a,1);return ask(()->find(JDollarMemory.text(a.get(0))));});
        String[] directions={"up","down","left","right","upLeft","upRight","downLeft","downRight"};int[][] delta={{0,-1},{0,1},{-1,0},{1,0},{-1,-1},{1,-1},{-1,1},{1,1}};
        for(int i=0;i<directions.length;i++){final int dx=delta[i][0],dy=delta[i][1];method("hero","move!"+directions[i],a->move(dx,dy,count(a)));}
        method("hero","move!to",this::moveRelative);method("hero","wait",this::waitTurns);method("hero","search",a->{arity(a,0);action(()->h().search(true));return true;});
        method("hero","pick!item",a->{arity(a,0);action(()->{Heap heap=l().heaps.get(h().pos);if(heap==null||heap.isEmpty())throw bad("no item at hero");directHandle(h().pos);});return true;});
        method("hero","attack!",a->{arity(a,1);action(()->{Mob m=enemy(a.get(0));if(!h().canAttack(m))throw bad("enemy out of reach");queue(new HeroAction.Attack(m));});return true;});
        method("hero","interact!",a->{if(a.size()!=2)throw bad("interact! expects x,y");action(()->{int c=cell(a,0);requireCell(c);if(l().map[c]==Terrain.ALCHEMY)throw bad("use alchemy API");directHandle(c);});return true;});
        method("hero","stairs!up",a->{arity(a,0);return stairs(false);});method("hero","stairs!down",a->{arity(a,0);return stairs(true);});
        method("hero","use!FromInventory",this::useSelected);method("hero","use!",this::useItem);method("hero","equip!",a->itemAction(a,EquipableItem.AC_EQUIP));method("hero","unequip!",a->itemAction(a,EquipableItem.AC_UNEQUIP));
        method("hero","drop!",a->{if(a.size()<1||a.size()>2)throw bad("drop! expects item [, quantity]");action(()->{Item i=item(a.get(0));int n=a.size()==2?integer(a.get(1)):i.quantity();if(n<1||n>i.quantity())throw bad("invalid quantity");if(n!=i.quantity()){if(i.isEquipped(h())||!i.actions(h()).contains(Item.AC_DROP))throw bad("cannot split this item");Item part=i.split(n);if(part==null)throw bad("cannot split item");int pos=h().pos;h().spendAndNext(1f);l().drop(part,pos).sprite.drop(pos);Item.updateQuickslot();}else use(i,Item.AC_DROP);});return true;});
        method("hero","throw!",a->itemTarget(a,Item.AC_THROW));method("hero","zap!",a->itemTarget(a,"ZAP"));method("hero","target!",this::target);
        method("hero","select!item",a->{arity(a,1);action(()->ProgrammingChallenge.selectItem(item(a.get(0))));return true;});
        method("hero","cancel!",a->{arity(a,0);action(()->{if(ProgrammingChallenge.selectingItem())ProgrammingChallenge.selectItem(null);else if(!ProgrammingChallenge.selectCell(null))GameScene.cancelCellSelector();});return true;});
        method("hero","ability!",a->{if(a.size()>1)throw bad("ability! expects optional item");action(()->{if(a.isEmpty()){if(!ActionIndicator.jdollarAction())throw bad("no current ability");}else {Item i=item(a.get(0));use(i,"ABILITY");}});return true;});
        method("hero","jump!",a->{arity(a,2);action(()->{int c=cell(a,0);requireCell(c);if(!l().adjacent(h().pos,c)||!l().pit[c])throw bad("not an adjacent chasm");directHandle(c);});return true;});
        getter("alchemy","Energy",()->(long)Dungeon.energy);getter("alchemy","Ingredients",()->{checkAlchemy();List<ItemHandle>a=new ArrayList<>();for(Ingredient i:ingredients)a.add(new ItemHandle(i.item,h()));return a;});getter("alchemy","Result",()->AlchemyScene.jdollarPreview(previewIngredients(),0,false));getter("alchemy","Cost",()->AlchemyScene.jdollarPreview(previewIngredients(),0,true));
        method("alchemy","put!",this::putIngredient);method("alchemy","remove!",this::removeIngredient);method("alchemy","brew!",this::brew);
        return env;
    }
}
