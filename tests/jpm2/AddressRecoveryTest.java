package com.shatteredpixel.shatteredpixeldungeon.jpm;

import java.nio.file.*;
import java.security.MessageDigest;
import java.util.*;
import java.util.concurrent.CancellationException;

/** Dependency-free tests. The optional private TSV is never part of the game or patch. */
public final class AddressRecoveryTest {
    private static int checks;
    private static void check(boolean value) { checks++; if(!value) throw new AssertionError("check " + checks); }
    public static void main(String[] args) throws Exception {
        Map<String,String[]> expected=new HashMap<>();
        if(args.length==1){
            List<String> lines=Files.readAllLines(Paths.get(args[0]));
            for(String line:lines.subList(1,lines.size())){String[] p=line.split("\t");expected.put(p[0],p);}
            check(expected.keySet().equals(JpmFragmentBook.keys()));
        }
        Random random=new Random(282);
        for(int length=0;length<300;length++){
            byte[] data=new byte[length];random.nextBytes(data);
            for(int bytes:new int[]{32,64})check(Arrays.equals(JpmHash.sha3(data,bytes),MessageDigest.getInstance("SHA3-"+(bytes*8)).digest(data)));
        }
        long start=System.nanoTime(),attempts=0,max=0;
        Set<String> addresses=new HashSet<>();
        for(String key:JpmFragmentBook.keys()){
            AddressReconstructor.Result r=AddressReconstructor.recover(key);
            check(r.address.matches("[0-9a-f]{16}"));check(addresses.add(r.address));
            check(JpmHash.address(r.address).equals(JpmFragmentBook.hash(key)));
            check(r.attempts>0&&r.attempts<=r.maximum&&r.maximum==AddressReconstructor.maximum(key));
            if(!expected.isEmpty()){
                check(r.formatted().equals(expected.get(key)[1]));
                check(r.maximum==Long.parseLong(expected.get(key)[2]));
            }
            attempts+=r.attempts;max=Math.max(max,r.maximum);
        }
        double seconds=(System.nanoTime()-start)/1e9;
        String key="class:com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfMindVision";
        JpmFragmentBook.Entry entry=JpmFragmentBook.entry(key);
        check(AddressReconstructor.recover(key,entry,true).address.equals(AddressReconstructor.recover(key).address));
        // Every recovery verifies the final hash, independent of the fragment hashes.
        try{AddressReconstructor.recover(key,new JpmFragmentBook.Entry("0".repeat(128),entry.descriptor),false);throw new AssertionError("bad full hash accepted");}catch(IllegalStateException ok){check(true);}
        try{AddressReconstructor.recover(key,new JpmFragmentBook.Entry(entry.hash,"0,invalid"),false);throw new AssertionError("bad metadata accepted");}catch(IllegalArgumentException ok){check(true);}
        Thread.currentThread().interrupt();
        try{AddressReconstructor.recover(key);throw new AssertionError("interrupt ignored");}catch(CancellationException ok){check(true);}finally{Thread.interrupted();}
        // Exercise real J+- address syntax and hash validation without the game engine.
        JpmLibraryRegistry registry=JpmTestLibrary.create();
        Set<String> itemHashes=new HashSet<>();
        String[] itemKeys={key,"class:com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfMagicMapping"};
        for(String itemKey:itemKeys)itemHashes.add(JpmFragmentBook.hash(itemKey));
        registry.registerMethod("core.world.item.give",a->{
            JpmArguments.arity(a,2,2);
            if(!itemHashes.contains(JpmArguments.address(a.get(0))))throw new IllegalArgumentException("Unknown item");
            return (long)JpmArguments.integer(a.get(1),1,99);
        });
        for(String itemKey:itemKeys){
            String code="core.world.item.give("+AddressReconstructor.recover(itemKey).formatted()+",10)|core.io.format.out.print($)";
            JpmInterpreter.Result r=new JpmInterpreter(registry).run(code,prompt->"",line->{});
            check(r.ok()&&r.output.equals("10\n"));
        }
        check(JpmFragmentBook.hash("missing")==null);
        System.out.printf(Locale.ROOT,"JPM2: %d/%d recovered, %d checks, %,d attempts, max budget %,d, %.3f s%n",addresses.size(),JpmFragmentBook.keys().size(),checks,attempts,max,seconds);
    }
}
