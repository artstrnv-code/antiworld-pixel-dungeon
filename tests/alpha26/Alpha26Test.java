import com.shatteredpixel.shatteredpixeldungeon.jpm.*;
import com.shatteredpixel.shatteredpixeldungeon.utils.*;
import com.shatteredpixel.shatteredpixeldungeon.content.*;
import java.security.MessageDigest;
import java.util.*;
public final class Alpha26Test {
    static int checks;
    static void check(boolean b){checks++;if(!b)throw new AssertionError("check "+checks);}
    static JpmInterpreter vm=new JpmInterpreter(JpmTestLibrary.create());
    static JpmInterpreter.Result run(String s){return vm.run(s,p->"input",x->{});}
    static void out(String src,String output){JpmInterpreter.Result r=run(src);if(!r.ok())throw new AssertionError(r.error);check(r.output.equals(output));}
    public static void main(String[] args)throws Exception{
        Random rng=new Random(26);
        Set<String> permutations=new HashSet<>();
        for(int key=0;key<26;key++){
            ExtendedSeed sample=new ExtendedSeed(0x12345678L,12345,123456789,key);check(permutations.add(sample.code().substring(0,sample.code().length()-2)));
            for(int i=0;i<1000;i++){
                ExtendedSeed x=new ExtendedSeed(Math.floorMod(rng.nextLong(),ExtendedSeed.BASE_LIMIT),rng.nextInt((int)ExtendedSeed.MOD_LIMIT),rng.nextInt((int)ExtendedSeed.REGION_LIMIT),key);
                ExtendedSeed y=ExtendedSeed.parse(x.code().toLowerCase(Locale.ROOT));check(y!=null&&x.base==y.base&&x.mod==y.mod&&x.region==y.region&&x.key==y.key);check(x.code().equals(y.code()));check(DungeonSeed.convertFromText(x.code())==x.base);check(DungeonSeed.formatText(x.code()).equals(x.code()));
                String legacy=DungeonSeed.convertToCode(x.base);check(DungeonSeed.convertFromText(legacy)==x.base);check(ExtendedSeed.parse(legacy)==null);
            }
        }
        ContentRun a=new ContentRun(),b=new ContentRun(),c=new ContentRun();for(ContentRun r:Arrays.asList(a,b,c))r.begin(42,true,Collections.emptyList());
        a.extended(new ExtendedSeed(42,100,200,0));b.extended(new ExtendedSeed(42,101,200,1));c.extended(new ExtendedSeed(42,100,201,2));
        for(int i=0;i<1000;i++){check(a.fixed("region.city",i)==b.fixed("region.city",i));check(a.fixed("region.city",i)!=c.fixed("region.city",i));check(a.fixed("item.WAND",i)==c.fixed("item.WAND",i));check(a.fixed("item.WAND",i)!=b.fixed("item.WAND",i));}
        String[] counts=a.counters();double first=a.next("item.WAND");ContentRun d=new ContentRun();d.restore(42,true,new String[0],new String[0],counts);d.extended(new ExtendedSeed(42,100,200,0));check(first==d.next("item.WAND"));
        for(int n=0;n<256;n++){byte[] input=new byte[n];rng.nextBytes(input);check(Arrays.equals(JpmHash.digest(input),MessageDigest.getInstance("SHA3-512").digest(input)));}
        AddressReconstructor.Result lib=AddressReconstructor.recover("library:test");
        String imp="core.libaries.impiort("+lib.formatted()+");", path="core.call.from."+lib.address+".";
        check(JpmHash.address(lib.formatted()).equals(JpmHash.address(lib.address)));
        out("core.memory.var.init.name(a);core.memory.var.set.int.a(10);core.math.base.summa(a,2)|core.io.format.out.print($);core.math.advanced.factoial(5)|core.io.format.out.print($)","12\n120\n");
        out("logic {core.lgc.bigger(4,3) && logic {core.lgc.smaller(2,3) || core.lgc.==(2,4)}}:|core.io.format.out.print($)","true\n");
        out("logic {true}|? |>> ::: |> ;core.io.format.out.print(\"false\");core.io.format.out.print(\"end\")","end\n");
        out("logic {false}|? |>> ::: |> ;core.io.format.out.print(\"false\");core.io.format.out.print(\"end\")","false\nend\n");
        out("core.memory.var.init.name(x);core.memory.var.set.int.x(0);core.math.base.summa(x,1)|core.memory.var.set.int.x($);logic {core.lgc.smaller(x,3)}|? |<<< ::: |> ;core.io.format.out.print(x)","3\n");
        out("#%^&*// abc ; | // * nope //*\\*&^%#core.io.format.out.print(\";|\")",";|\n");
        out("core.io.format.in.input(\"test\")|core.io.format.out.print($)","input\n");
        out(imp+path+"echo(\"OK\")|core.io.format.out.print($)","OK\n");
        JpmInterpreter.Result event=run(imp+path+"echo(\"button\")|"+path+"event.eval {core.io.format.out.print(\"clicked\")}");check(event.ok()&&event.value instanceof JpmInterpreter.Deferred);check(((JpmInterpreter.Deferred)event.value).invoke().output.equals("clicked\n"));
        for(String bad:new String[]{"core.io.format.out.print(a)",path+"echo(1)","core.libaries.impiort(FF FF FF FF)","#%^&*//no close", "core.math.base.divide(1,0)","core.math.advanced.factoial(21)","|<","core.io.format.out.print(\"x\");|<", "core.io.format.out.print(1)\ncore.io.format.out.print(2)","java.lang.Runtime.getRuntime()"})check(!run(bad).ok());
        System.out.println("ALPHA26 checks: "+checks);
    }
}
