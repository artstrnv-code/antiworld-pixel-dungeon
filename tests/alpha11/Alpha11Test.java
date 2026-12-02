import com.shatteredpixel.shatteredpixeldungeon.levels.ServerRules;
public final class Alpha11Test {
    private static int checks;
    private static void check(boolean value){checks++;if(!value)throw new AssertionError("check "+checks);}
    public static void main(String[] args){
        for(int mask=0;mask<16;mask++)for(int d=-1;d<100;d++){
            boolean powered=ServerRules.powersRobot((mask&1)!=0,(mask&2)!=0,(mask&4)!=0,(mask&8)!=0,d);
            check(powered==(mask==15 && d>=0 && d<=5));
        }
        check(ServerRules.canRevealLead(false));check(!ServerRules.canRevealLead(true));
        check(!ServerRules.canComplete(false,false));check(ServerRules.canComplete(true,false));
        check(!ServerRules.canComplete(true,true));check(!ServerRules.canComplete(false,true));
        check(!ServerRules.canExit(false));check(ServerRules.canExit(true));
        check(ServerRules.gateCell(15)==322);check(ServerRules.leadCell(15)==352);
        check(ServerRules.leadCell(15)-ServerRules.gateCell(15)==30);
        System.out.println("ALPHA 11: "+checks+" pure rule checks passed");
    }
}
