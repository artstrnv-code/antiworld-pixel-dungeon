import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HereticRules;
public class Alpha96Test {
    static int checks;
    static void check(boolean b){checks++;if(!b)throw new AssertionError("check "+checks);}
    public static void main(String[] args){
        int[] expected={0,1,2,2,3,3,3,3,4,4,5};
        for(int t=0;t<=3;t++)for(int c=0;c<=10;c++)check(HereticRules.charm(c,t)==expected[c]*t);
        for(int t=0;t<=3;t++)check(Math.abs(HereticRules.bloodChance(t)-(t==0?0:(1+2*t)/100f))<.00001f);
        for(int lvl=1;lvl<=30;lvl++){check(HereticRules.capacity(lvl)>=4);check(HereticRules.capacity(lvl)<=10);check(HereticRules.capacity(lvl)>=HereticRules.capacity(lvl-1));}
        for(int c=0;c<50;c++)for(int d=0;d<20;d++)for(int t=1;t<=3;t++)check(Math.abs(HereticRules.loot(c,d,t)-(1+.05f*c+(t>=2?.10f*d:0)))<.00001f);
        System.out.println("ALPHA 9.6: "+checks+" checks passed");
    }
}
