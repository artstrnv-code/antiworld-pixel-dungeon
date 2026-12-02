import java.nio.file.Files;
import java.nio.file.Path;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.Comparator;
import javax.tools.ToolProvider;

/** Executes the production lifecycle method bodies with minimal scene fixtures.
 * This is an isolated regression, not a graphical scene/integration test. */
public final class AlchemyLifecycleTest {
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

    public static void main(String[] args) throws Exception {
        String source = Files.readString(Path.of("core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/scenes/AlchemyScene.java"));
        String create = method(source, "public void create()");
        int resize = create.indexOf("resizeInputSlots(great() ? 6 : 3)");
        if (resize < 0 || resize > create.indexOf("cancel = new IconButton") || resize > create.indexOf("repeat = new IconButton")) {
            throw new AssertionError("Resize must precede control initialization");
        }
        String fixture = String.join("\n",
            "public class AlchemyLifecycleFixture {",
            "static class Item { int collected; boolean fits; Item(boolean fits){this.fits=fits;} boolean collect(){collected++;return fits;} }",
            "static class InputButton { Item held; InputButton(Item i){held=i;} Item item(){return held;} void item(Item i){held=i;} }",
            "static class IconButton { boolean enabled; int calls; void enable(boolean b){enabled=b;calls++;} }",
            "static class Guide { int calls; void updateList(){calls++;} }",
            "static class Dungeon { static final Level level=new Level(); static final Hero hero=new Hero(); }",
            "static class Hero { int pos=42; }",
            "static class Level { int drops; int pos; Item last; void drop(Item i,int p){drops++;last=i;pos=p;} }",
            "static InputButton[] inputs=new InputButton[3]; IconButton cancel,repeat; Guide alchGuide; static Object lastRecipe;",
            method(source, "private void resizeInputSlots(int wanted)"),
            method(source, "private void returnIngredients()"),
            method(source, "public void clearSlots()"),
            "static int checks; static void check(boolean value){checks++;if(!value)throw new AssertionError(\"Lifecycle check \"+checks);}",
            "public static int run(){",
            "AlchemyLifecycleFixture scene=new AlchemyLifecycleFixture();",
            "scene.resizeInputSlots(6); check(inputs.length==6); check(scene.cancel==null && scene.repeat==null);",
            "Item kept=new Item(true); inputs[5]=new InputButton(kept); InputButton[] same=inputs; scene.resizeInputSlots(6);",
            "check(inputs==same && inputs[5].item()==kept && kept.collected==0);",
            "Item overflow=new Item(false); InputButton slot=new InputButton(overflow); inputs[0]=slot;",
            "scene.resizeInputSlots(3); check(inputs.length==3); check(kept.collected==1 && overflow.collected==1);",
            "check(slot.item()==null && same[5].item()==null); check(Dungeon.level.drops==1 && Dungeon.level.last==overflow && Dungeon.level.pos==42);",
            "Item again=new Item(true); inputs[2]=new InputButton(again); scene.resizeInputSlots(6); check(again.collected==1 && inputs.length==6);",
            "scene.clearSlots(); check(Dungeon.level.drops==1);",
            "scene.cancel=new IconButton(); scene.repeat=new IconButton(); scene.alchGuide=new Guide(); lastRecipe=new Object();",
            "Item manual=new Item(true); inputs[4]=new InputButton(manual); scene.clearSlots();",
            "check(manual.collected==1 && inputs[4].item()==null); check(!scene.cancel.enabled && scene.cancel.calls==1);",
            "check(scene.repeat.enabled && scene.repeat.calls==1 && scene.alchGuide.calls==1);",
            "lastRecipe=null; scene.clearSlots(); check(!scene.repeat.enabled && manual.collected==1);",
            "return checks; } }");
        Path temp = Files.createTempDirectory("apd-alchemy-lifecycle");
        try {
            Path java = temp.resolve("AlchemyLifecycleFixture.java");
            Files.writeString(java, fixture);
            int exit = ToolProvider.getSystemJavaCompiler().run(null, null, null, "--release", "11", "-d", temp.toString(), java.toString());
            if (exit != 0) throw new AssertionError("Lifecycle fixture compilation failed");
            try (URLClassLoader loader = new URLClassLoader(new URL[]{temp.toUri().toURL()})) {
                int checks = (Integer) loader.loadClass("AlchemyLifecycleFixture").getMethod("run").invoke(null);
                System.out.println("PASS " + (checks + 1) + " checks");
            }
        } finally {
            try (java.util.stream.Stream<Path> paths = Files.walk(temp)) {
                for (Path p : (Iterable<Path>) paths.sorted(Comparator.reverseOrder())::iterator) Files.delete(p);
            }
        }
    }
}
