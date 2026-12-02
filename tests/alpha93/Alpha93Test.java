import com.shatteredpixel.shatteredpixeldungeon.actors.hero.TaintedRogueRules;
import java.nio.file.*;
/** Tests pure production balance and checks wiring of the new runtime hooks. */
public class Alpha93Test {
    static int count;
    static void check(boolean ok){count++;if(!ok)throw new AssertionError("Check "+count);}
    static boolean eq(float a,float b){return Math.abs(a-b)<.00001f;}
    public static void main(String[] args) throws Exception {
        for(int i=0;i<=3;i++){
            check(eq(TaintedRogueRules.spawnChance(i),.15f+.1f*i));
            check(eq(TaintedRogueRules.survival(i),.1f*i));
            check(eq(TaintedRogueRules.fearChance(i),i==0?0:.05f+.05f*i));
            check(TaintedRogueRules.spawnCount(i)==(i==3?2:1));
        }
        for(int p=0;p<=2;p++)for(int t=0;t<=12;t++)check(TaintedRogueRules.armor(p,t)==p*Math.min(t,5));
        for(int l=0;l<=50;l++){
            check(TaintedRogueRules.cap(l,false)==Math.min(10,l+6));
            check(TaintedRogueRules.cap(l,true)==l+6);
        }
        check(eq(TaintedRogueRules.PHYSICAL_FACTOR,.75f));check(TaintedRogueRules.TURNS_PER_CHARGE==8);
        Path j=Path.of("core/src/main/java/com/shatteredpixel/shatteredpixeldungeon");
        String h=Files.readString(j.resolve("actors/hero/Hero.java"));
        for(String needle:new String[]{"TaintedRogueAPI.maintain(this)","TaintedRogueAPI.turn(this,time)","TaintedRogueAPI.restored(this)","TaintedRogueAPI.survive(this)","TaintedRogueAPI.defense(this,dr)"})check(h.contains(needle));
        String f=Files.readString(j.resolve("items/artifacts/PoundOfFlesh.java"));
        check(f.contains("!TaintedRogueAPI.negative(h)"));check(f.contains("remaining=2"));check(f.contains("b.put(\"dashReady\""));
        check(Files.readString(j.resolve("windows/WndJournal.java")).contains("APD_PAGE=9"));
        check(Files.readString(j.resolve("levels/Level.java")).contains("TaintedRogueAPI.ghost(ch)"));
        check(Files.readString(j.resolve("sprites/HeroSprite.java")).contains("tainted_rogue_ghost.png"));
        System.out.println("PASS "+count+" checks");
    }
}
