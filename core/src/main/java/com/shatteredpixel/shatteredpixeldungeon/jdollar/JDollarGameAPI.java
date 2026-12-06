// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.jdollar;

import com.shatteredpixel.shatteredpixeldungeon.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.*;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.Potion;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.Scroll;
import com.shatteredpixel.shatteredpixeldungeon.items.tarot.TarotCard;
import com.shatteredpixel.shatteredpixeldungeon.levels.*;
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
    private void directHandle(int c){if(!h().handle(c))throw bad("action not available");h().busy();h().next();}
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
            Stamp after=action(()->{if(!l().insideMap(dest)||(l().solid[dest]&&!walkable(dest)))throw bad("movement blocked");queue(new HeroAction.Move(dest));});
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
    private int routeStep(int from,int goal){
        int w=l().width(),n=l().length();boolean[] walk=new boolean[n];
        for(int c=0;c<n;c++)walk[c]=known(c)&&walkable(c);
        // Treat only visible occupants as blocked, avoiding information leakage from hidden actors.
        for(Mob m:l().mobs)if(m.isAlive()&&m.invisible<=0&&visible(m.pos))walk[m.pos]=false;
        walk[from]=true;return JDollarPath.next(w,l().height(),walk,from,goal);
    }
    private Object waitTurns(List<Object> a){int n=count(a);for(int i=0;i<n;i++)action(()->h().rest(false));return true;}
    private List<EnemyHandle> enemies(){
        List<EnemyHandle> result=new ArrayList<>();
        for(Mob m:l().mobs)if(m.isAlive()&&m.alignment==Char.Alignment.ENEMY&&m.invisible<=0&&visible(m.pos))result.add(new EnemyHandle(m,l()));
        result.sort(Comparator.comparingInt(e->l().distance(h().pos,e.mob.pos)));return result;
    }
    private static final class EnemyHandle implements JDollarEnvironment.PublicValue {
        final Mob mob;final Level floor;final Map<String,Object> fields;
        EnemyHandle(Mob m,Level l){mob=m;floor=l;Map<String,Object> f=new LinkedHashMap<>();f.put("Name",m.name());f.put("X",(long)(m.pos%l.width()));f.put("Y",(long)(m.pos/l.width()));f.put("Boss",Char.hasProp(m,Char.Property.BOSS));fields=Collections.unmodifiableMap(f);}
        public Object property(String name){if(!fields.containsKey(name))throw bad("unknown enemy property");return fields.get(name);}
        public String toString(){return String.valueOf(fields.get("Name"));}
    }
    private Mob enemy(Object obj){
        if(!(obj instanceof EnemyHandle))throw bad("expected visible enemy");EnemyHandle e=(EnemyHandle)obj;
        if(e.floor!=l()||!l().mobs.contains(e.mob)||!e.mob.isAlive()||e.mob.invisible>0||!visible(e.mob.pos)||e.mob.alignment!=Char.Alignment.ENEMY)throw bad("enemy no longer visible");return e.mob;
    }
    private static final class ItemHandle implements JDollarEnvironment.PublicValue {
        final Item item;final Map<String,Object> fields;
        ItemHandle(Item item,Hero h){this.item=item;Map<String,Object> f=new LinkedHashMap<>();f.put("Name",item.name());f.put("Quantity",(long)item.quantity());f.put("Identified",item.isIdentified());f.put("Level",(long)item.visiblyUpgraded());f.put("Cursed",item.visiblyCursed());f.put("Equipped",item.isEquipped(h));f.put("Actions",Collections.unmodifiableList(new ArrayList<>(item.actions(h))));fields=Collections.unmodifiableMap(f);}
        public Object property(String name){if(!fields.containsKey(name))throw bad("unknown item property");return fields.get(name);}
        public String toString(){return String.valueOf(fields.get("Name"));}
    }
    private List<ItemHandle> inventory(){List<ItemHandle> items=new ArrayList<>();for(Item i:h().belongings)if(h().belongings.contains(i)&&i.quantity()>0)items.add(new ItemHandle(i,h()));return items;}
    private Item item(Object value){
        if(!(value instanceof ItemHandle))throw bad("expected inventory item");Item i=((ItemHandle)value).item;
        if(!h().belongings.contains(i)||i.quantity()<=0||i instanceof PortableJDollarTerminal)throw bad("item unavailable");
        if(!TaintedRogueAPI.allowed(h(),i))throw bad("item unavailable in current form");return i;
    }
    private ItemHandle find(String name){for(ItemHandle v:inventory())if(v.item.name().equalsIgnoreCase(name)||v.item.isIdentified()&&v.item.getClass().getSimpleName().equalsIgnoreCase(name))return v;return null;}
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
        Map<String,Object> f=new LinkedHashMap<>();f.put("X",(long)x(c));f.put("Y",(long)y(c));f.put("Visible",visible(c));f.put("Visited",l().visited[c]);f.put("Known",known(c));
        if(!known(c)){f.put("Terrain","unknown");f.put("Passable",false);f.put("Enemy",null);f.put("Items",Collections.emptyList());f.put("Trap",false);return Collections.unmodifiableMap(f);}
        int terrain=l().map[c];if(terrain==Terrain.SECRET_DOOR)terrain=Terrain.WALL;if(terrain==Terrain.SECRET_TRAP)terrain=Terrain.EMPTY;
        f.put("Terrain",(long)terrain);f.put("Passable",walkable(c)&&terrain!=Terrain.WALL);f.put("Trap",visible(c)&&l().traps.get(c)!=null&&l().traps.get(c).visible);
        EnemyHandle e=null;for(EnemyHandle m:enemies())if(m.mob.pos==c){e=m;break;}f.put("Enemy",e);
        Heap heap=visible(c)?l().heaps.get(c):null;List<Object> items=new ArrayList<>();if(heap!=null&&heap.type==Heap.Type.HEAP&&!heap.isEmpty())items.add(heap.peek().name());f.put("Items",Collections.unmodifiableList(items));return Collections.unmodifiableMap(f);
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
