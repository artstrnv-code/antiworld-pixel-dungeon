import com.shatteredpixel.shatteredpixeldungeon.levels.FrozenRules;
public final class FrozenRulesTest {
    private static int checks;
    private static void check(boolean condition){checks++;if(!condition)throw new AssertionError("check "+checks);}
    public static void main(String[] args){
        for(int v=0;v<=20;v++){
            check(FrozenRules.fireAfterTurn(v,true)==Math.max(0,v-2));
            check(FrozenRules.fireAfterTurn(v,false)==Math.max(0,v-1));
        }
        check(!FrozenRules.canSpread(true,0));check(FrozenRules.canSpread(true,1));
        check(FrozenRules.canSpread(false,0));check(FrozenRules.canSpread(false,1));
        for(int d=-1;d<=25;d++)check(FrozenRules.chainLengthAllowed(d)==(d>=0&&d<=20));
        for(int dx=-1;dx<=1;dx++)for(int dy=-1;dy<=1;dy++)if(dx!=0||dy!=0){
            int count=0;
            for(int x=-3;x<=3;x++)for(int y=-3;y<=3;y++){
                boolean hits=FrozenRules.sweepCell(dx,dy,x,y);
                check(!hits||(Math.max(Math.abs(x),Math.abs(y))<=2));
                check(!hits||!FrozenRules.sweepCell(dx,dy,-x,-y));
                if(hits)count++;
            }
            check(count==10);
        }
        System.out.println("PASS "+checks+" frozen-rule checks");
    }
}
