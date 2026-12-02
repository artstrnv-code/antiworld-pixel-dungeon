import java.nio.file.*;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.Comparator;
import javax.tools.ToolProvider;

/** Runs the production combat hook against minimal fixtures, not a game simulation. */
public final class UnstableBloodTest {
    private static String method(String source, String signature) {
        int start=source.indexOf(signature);
        if(start<0)throw new AssertionError(signature);
        int brace=source.indexOf('{',start), depth=1;
        for(int i=brace+1;i<source.length();i++) {
            char c=source.charAt(i);
            if(c=='{')depth++;
            if(c=='}'&&--depth==0)return source.substring(start,i+1);
        }
        throw new AssertionError(signature);
    }
    public static void main(String[] args) throws Exception {
        Path hero=Path.of("core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/actors/hero");
        String api=Files.readString(hero.resolve("TaintedMageAPI.java"));
        String h=Files.readString(hero.resolve("Hero.java"));
        String common=Files.readString(hero.resolve("TaintedHeroAPI.java"));
        if(!method(h,"public int attackProc(").contains("TaintedMageAPI.unstableBlood(this, enemy)") ||
           !method(h,"public int attackSkill(").contains("TaintedMageAPI.accuracyFactor(this)") ||
           !method(h,"public float attackDelay()").contains("/ TaintedMageAPI.attackSpeedFactor(this)") ||
           !method(h,"public float speed()").contains("TaintedHeroAPI.speedFactor(this)") ||
           !method(common,"public static float speedFactor(").contains("TaintedMageAPI.speedFactor(h)")) throw new AssertionError("Combat hook not wired");
        String fixture=String.join("\n",
            "import com.shatteredpixel.shatteredpixeldungeon.actors.hero.TaintedMageRules;",
            "public class BloodFixture {",
            "enum HeroClass { TAINTED_MAGE, WARRIOR }",
            "static class Char { int alignment=1; boolean alive=true; boolean isAlive(){return alive;} }",
            "static class Belongings { Object weapon; Object attackingWeapon(){return weapon;} }",
            "static class Hero extends Char { HeroClass heroClass=HeroClass.TAINTED_MAGE; Belongings belongings=new Belongings(); Hero(){alignment=0;} }",
            "static class Random { static int roll,calls; static int Int(int n){if(n!=10)throw new AssertionError();calls++;return roll;} }",
            "static int effect; static float duration; static Char target;",
            "static class Burning { void reignite(Char ch){if(ch!=target)throw new AssertionError();effect=1;} }",
            "static class Poison { void set(float d){effect=2;duration=d;} } static class Chill {}",
            "static class Buff { static <T> T affect(Char ch,Class<T> type){target=ch;return type.cast(type==Burning.class?new Burning():new Poison());} static void prolong(Char ch,Class<?> type,float d){if(type!=Chill.class)throw new AssertionError();target=ch;effect=3;duration=d;} }",
            method(api,"public static boolean isMage("),method(api,"public static float speedFactor("),method(api,"public static float attackSpeedFactor("),method(api,"public static float accuracyFactor("),method(api,"public static void unstableBlood("),
            "static int checks; static void check(boolean b){checks++;if(!b)throw new AssertionError(\"Blood check \"+checks);}",
            "public static int run(){Hero mage=new Hero(), warrior=new Hero(); warrior.heroClass=HeroClass.WARRIOR; Char enemy=new Char();",
            "check(speedFactor(mage)==1.15f && attackSpeedFactor(mage)==1.20f && accuracyFactor(mage)==1.10f); check(speedFactor(warrior)==1 && attackSpeedFactor(warrior)==1 && accuracyFactor(warrior)==1);",
            "for(int roll=0;roll<10;roll++){Random.roll=roll;effect=0;duration=0;target=null;unstableBlood(mage,enemy);check(effect==(roll<3?1:roll<6?2:roll<9?3:0));if(roll<9)check(target==enemy);if(roll>=3&&roll<9)check(duration==3f);}",
            "int calls=Random.calls;unstableBlood(warrior,enemy);unstableBlood(mage,null);unstableBlood(mage,mage);enemy.alive=false;unstableBlood(mage,enemy);enemy.alive=true;enemy.alignment=0;unstableBlood(mage,enemy);enemy.alignment=1;mage.belongings.weapon=new Object();unstableBlood(mage,enemy);check(Random.calls==calls);",
            "return checks; } }" );
        Path tmp=Files.createTempDirectory("apd-blood");
        try {
            Path java=tmp.resolve("BloodFixture.java"); Files.writeString(java,fixture);
            int status=ToolProvider.getSystemJavaCompiler().run(null,null,null,"--release","11","-cp",System.getProperty("java.class.path"),"-d",tmp.toString(),java.toString());
            if(status!=0)throw new AssertionError("Fixture compile failed");
            try(URLClassLoader loader=new URLClassLoader(new URL[]{tmp.toUri().toURL()})){
                System.out.println("PASS "+((Integer)loader.loadClass("BloodFixture").getMethod("run").invoke(null)+5)+" checks");
            }
        } finally {try(java.util.stream.Stream<Path> paths=Files.walk(tmp)){for(Path p:(Iterable<Path>)paths.sorted(Comparator.reverseOrder())::iterator)Files.delete(p);}}
    }
}
