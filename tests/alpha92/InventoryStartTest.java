import java.nio.file.*;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.Comparator;
import javax.tools.ToolProvider;

/** Exercises the actual changed method bodies with isolated engine fixtures. */
public final class InventoryStartTest {
    private static String method(String source, String signature) {
        int start = source.indexOf(signature);
        if (start < 0) throw new AssertionError("Missing method: " + signature);
        int brace = source.indexOf('{', start), depth = 1;
        for (int i = brace + 1; i < source.length(); i++) {
            char c = source.charAt(i);
            if (c == '{') depth++;
            if (c == '}' && --depth == 0) return source.substring(start, i + 1);
        }
        throw new AssertionError("Unclosed method: " + signature);
    }
    private static String read(String relative) throws Exception {
        return Files.readString(Path.of("core/src/main/java/com/shatteredpixel/shatteredpixeldungeon", relative));
    }
    public static void main(String[] args) throws Exception {
        String pane=read("ui/InventoryPane.java");
        if (!method(pane,"public void updateInventory()").contains("refreshItemAvailability();")
                || !method(pane,"public synchronized void update()").contains("refreshItemAvailability();")) {
            throw new AssertionError("Both inventory paths must filter slots");
        }
        String fixture = String.join("\n",
            "import java.util.*; public class InventoryStartFixture {",
            "static class Item { boolean identified, kept; boolean isIdentified(){return identified;} boolean keptThroughLostInventory(){return kept;} boolean collect(){inventory.add(this);return true;} }",
            "static class WndBag { static class Placeholder extends Item {} }",
            "static class InventorySlot { boolean visible=true,enabled; Item value; InventorySlot(Item i){value=i;} Item item(){return value;} void enable(boolean b){enabled=b;} }",
            "static class Selector { int calls; boolean itemSelectable(Item item){calls++;return !item.isIdentified();} }",
            "boolean lastEnabled=true; Selector selector=new Selector(); List<InventorySlot> equipped=new ArrayList<>(),bagItems=new ArrayList<>();",
            "static class Belongings { boolean lost; SuperBrewer mageBrewer; Ring ring; boolean lostInventory(){return lost;} }",
            "static class Hero { Belongings belongings=new Belongings(); boolean htUpdated; void updateHT(boolean boost){htUpdated=boost;} }",
            "static class Quickslot { void setSlot(int i, Item v){} }",
            "static class Dungeon { static Hero hero=new Hero(); static Quickslot quickslot=new Quickslot(); }",
            method(pane,"private boolean slotSelectable(InventorySlot slot, boolean lostInvent)"),
            method(pane,"private void refreshItemAvailability()"),
            "static class Handler<T extends Item> { Set<Class<? extends T>> all=new LinkedHashSet<>(),known=new LinkedHashSet<>(); Set<Class<? extends T>> unknown(){Set<Class<? extends T>> r=new LinkedHashSet<>(all);r.removeAll(known);return r;} void know(Class<? extends T> c){known.add(c);} }",
            "static class Potion extends Item { static Handler<Potion> handler; " + method(read("items/potions/Potion.java"),"public static void knowAllForRun()")+" }",
            "static class Scroll extends Item { static Handler<Scroll> handler; " + method(read("items/scrolls/Scroll.java"),"public static void knowAllForRun()")+" }",
            "static class OtherPotion extends Potion {} static class OtherScroll extends Scroll {}",
            "static class ExoticScroll extends Scroll { static Map<Class<? extends Scroll>,Class<? extends ExoticScroll>> regToExo=new LinkedHashMap<>(); }",
            "static class ExoticA extends ExoticScroll {} static class ExoticB extends ExoticScroll {}",
            "static class Random { static <T> T element(Collection<? extends T> c){return c.iterator().next();} }",
            "static class Reflection { static <T> T newInstance(Class<T> c){try{return c.getDeclaredConstructor().newInstance();}catch(Exception e){throw new RuntimeException(e);}} }",
            "static class SuperBrewer extends Item { void identify(){} void activate(Hero h){} } static class Waterskin extends Item {} static class Food extends Item {}",
            "static class Challenges { static boolean isItemBlocked(Item i){return false;} }",
            "static class Ring extends Item { int lvl=2; boolean cursed=true, active; void level(int n){lvl=n;} void identify(){identified=true;} void activate(Hero h){active=h.belongings.ring==this;} }",
            "static class Generator { enum Category { POTION, SCROLL, RING } static Item randomUsingDefaults(Category c){return c==Category.POTION?new Potion():c==Category.RING?new Ring():new Scroll();} }",
            "static List<Item> inventory=new ArrayList<>(); static void give(Hero h, Item i){i.collect();}",
            method(read("actors/hero/TaintedMageAPI.java"),"public static void init(Hero h)"),
            "static int checks; static void check(boolean b){checks++;if(!b)throw new AssertionError(\"Inventory/start check \"+checks);}",
            "public static int run(){ InventoryStartFixture f=new InventoryStartFixture();",
            "InventorySlot hidden=new InventorySlot(null), empty=new InventorySlot(null), placeholder=new InventorySlot(new WndBag.Placeholder()), valid=new InventorySlot(new Item()), known=new InventorySlot(new Item()); hidden.visible=false; known.value.identified=true;",
            "f.equipped.addAll(Arrays.asList(hidden,placeholder,valid)); f.bagItems.addAll(Arrays.asList(empty,known));",
            "f.refreshItemAvailability(); check(!hidden.enabled&&!empty.enabled&&!placeholder.enabled);check(valid.enabled&&!known.enabled);check(f.selector.calls==2);",
            "hidden.value=new Item(); f.refreshItemAvailability();check(!hidden.enabled&&f.selector.calls==4);",
            "hidden.visible=true; f.refreshItemAvailability();check(hidden.enabled&&f.selector.calls==7);",
            "f.lastEnabled=false; f.refreshItemAvailability();check(!hidden.enabled&&!valid.enabled&&f.selector.calls==7);",
            "f.lastEnabled=true; Dungeon.hero.belongings.lost=true;valid.value.kept=true; f.refreshItemAvailability();check(valid.enabled&&!hidden.enabled);",
            "f.selector=null; Dungeon.hero.belongings.lost=false; f.refreshItemAvailability(); check(known.enabled&&valid.enabled&&!empty.enabled&&!placeholder.enabled);",
            "Potion.knowAllForRun(); Scroll.knowAllForRun(); check(Potion.handler==null&&Scroll.handler==null);",
            "Potion.handler=new Handler<>(); Scroll.handler=new Handler<>(); Potion.handler.all.addAll(Arrays.asList(Potion.class,OtherPotion.class)); Scroll.handler.all.addAll(Arrays.asList(Scroll.class,OtherScroll.class));",
            "ExoticScroll.regToExo.put(Scroll.class,ExoticA.class);ExoticScroll.regToExo.put(OtherScroll.class,ExoticB.class);",
            "init(Dungeon.hero); check(Potion.handler.unknown().isEmpty()&&Scroll.handler.unknown().isEmpty()); check(Dungeon.hero.belongings.mageBrewer!=null);",
            "check(inventory.stream().filter(i->i instanceof Potion).count()==3); check(inventory.stream().filter(i->i.getClass()==Scroll.class).count()==1); check(inventory.stream().filter(i->i instanceof ExoticScroll).count()==1);check(inventory.size()==7);check(Dungeon.hero.belongings.ring!=null);check(Dungeon.hero.belongings.ring.lvl==0&&!Dungeon.hero.belongings.ring.cursed&&Dungeon.hero.belongings.ring.identified);check(Dungeon.hero.belongings.ring.active&&Dungeon.hero.htUpdated);",
            "Potion.knowAllForRun();Scroll.knowAllForRun();check(Potion.handler.known.size()==2&&Scroll.handler.known.size()==2);",
            "return checks; } }");
        Path temp=Files.createTempDirectory("apd-inventory-start");
        try {
            Path java=temp.resolve("InventoryStartFixture.java"); Files.writeString(java,fixture);
            int exit=ToolProvider.getSystemJavaCompiler().run(null,null,null,"--release","11","-d",temp.toString(),java.toString());
            if(exit!=0)throw new AssertionError("Fixture compilation failed");
            try(URLClassLoader loader=new URLClassLoader(new URL[]{temp.toUri().toURL()})){
                int checks=(Integer)loader.loadClass("InventoryStartFixture").getMethod("run").invoke(null);
                System.out.println("PASS "+(checks+2)+" checks");
            }
        } finally {
            try(java.util.stream.Stream<Path> paths=Files.walk(temp)){
                for(Path p:(Iterable<Path>)paths.sorted(Comparator.reverseOrder())::iterator)Files.delete(p);
            }
        }
    }
}
