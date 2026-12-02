import static com.shatteredpixel.shatteredpixeldungeon.content.HardBestiaryRules.*;

/** Pure policy tests; this deliberately does not pretend to run the game engine. */
public final class Alpha19Test {
    static int checks;
    static void check(boolean ok){checks++;if(!ok)throw new AssertionError("check "+checks);}
    public static void main(String[] args){
        for(int i=0;i<=1000;i++){
            float roll=i/1000f;
            check(replacement(false,roll,COMMON,RARE)==0);
            check(!event(false,roll,ANT));check(!event(false,roll,JACK));check(!event(false,roll,INNER_EGG));check(!event(false,roll,ROTTEN_EGG));
            int expected=roll<RARE?2:roll<RARE+COMMON?1:0;
            check(replacement(true,roll,COMMON,RARE)==expected);
        }
        int n=TRAIL_TURNS;
        for(int i=0;i<3;i++){check(n>0);n=trailNext(n);}check(n==0);check(trailNext(n)==0);
        for(int max=10;max<=250;max++){
            int bat=batMax(max);check(bat<max);
            for(int hp=1;hp<=max;hp++){
                int toBat=transformHealth(hp,max,bat),back=transformHealth(toBat,bat,max);
                check(toBat>=1&&toBat<=bat);check(back>=1&&back<=max);check(back<=hp+1);
            }
            check(transformHealth(max,max,bat)==bat);
        }
        System.out.println("ALPHA19 pure policy checks: "+checks);
    }
}
