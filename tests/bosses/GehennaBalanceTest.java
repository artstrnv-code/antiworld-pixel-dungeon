import com.shatteredpixel.shatteredpixeldungeon.levels.GehennaBalance;
import com.shatteredpixel.shatteredpixeldungeon.meta.MetaProgress;
public final class GehennaBalanceTest {
    private static int count;
    private static void check(boolean b) { if (!b) throw new AssertionError("check " + count); count++; }
    public static void main(String[] args) {
        for (int d=0; d<=1000; d++) {
            check(GehennaBalance.bossDamage(d,30)==(d==0?0:Math.max(1,(d*70+50)/100)));
            check(GehennaBalance.bossDamage(d,35)==(d==0?0:Math.max(1,(d*65+50)/100)));
        }
        for(int r=-5;r<=10;r++) check(GehennaBalance.thiefSpeedMultiplier(r)==1+.25f*Math.min(4,Math.max(0,r)));
        for(int d=0;d<=100;d++) {check(GehennaBalance.fireDuration(d,true)==2*d);check(GehennaBalance.fireDuration(d,false)==d);}
        check(GehennaBalance.BEAR_TRAP_TURNS==10);check(GehennaBalance.DASH_RANGE==6);
        System.out.println("PASS " + count + " Gehenna balance checks");
    }
}
