import com.shatteredpixel.shatteredpixeldungeon.bosses.BossPhases;
import com.shatteredpixel.shatteredpixeldungeon.bosses.TelegraphedAttack;
import com.shatteredpixel.shatteredpixeldungeon.meta.MetaProgress;
import java.util.Arrays;

public class BossMechanicsTest {
    private static int checks;
    private static void check(boolean ok,String name){if(!ok)throw new AssertionError(name);checks++;System.out.println("PASS "+name);}
    public static void main(String[] args){
        BossPhases p=new BossPhases(60,20);
        check(p.index()==0 && p.maxHealth()==60,"phase one HP");
        check(p.advance() && p.index()==1 && p.maxHealth()==20,"phase two separate HP");
        check(!p.advance() && p.index()==1,"only two phases");
        BossPhases loaded=new BossPhases(60,20);loaded.restore(p.index());
        check(loaded.index()==1 && loaded.maxHealth()==20,"restore second phase");
        try{loaded.restore(2);throw new AssertionError();}catch(IllegalArgumentException e){checks++;}
        int[] source={7,8,9,9};
        TelegraphedAttack attack=new TelegraphedAttack(TelegraphedAttack.Kind.SHARD,source);
        source[0]=3;
        check(Arrays.equals(attack.cells(),new int[]{7,8,9}),"fixed unique trajectory");
        int[] exported=attack.cells();exported[1]=4;
        check(attack.hits(8)&&!attack.hits(4)&&!attack.hits(3),"snapshot immutable");
        check(!attack.hits(10),"move off marked line");
        TelegraphedAttack restored=new TelegraphedAttack(TelegraphedAttack.Kind.valueOf(attack.kind.name()),attack.cells());
        check(restored.kind==attack.kind&&Arrays.equals(restored.cells(),attack.cells()),"warning snapshot roundtrip");
        check(TelegraphedAttack.warningTime(.5f)>1,"minimum warning time");
        check(TelegraphedAttack.warningTime(2.5f)>2.5f,"slow action warning time");
        MetaProgress meta=new MetaProgress();meta.registerMark("yog","boss.yog");
        meta.registerUnlock(new MetaProgress.Unlock("item.fused_vessel",e->e.id.equals("boss.goo")));
        meta.restore(new String[]{"WARRIOR/goo=NORMAL","WARRIOR/yog=NORMAL"},new String[]{"item.fused_vessel"});
        check(meta.markIds().size()==1&&meta.markIds().contains("yog"),"only final boss registered");
        check(meta.completion(Arrays.asList("WARRIOR","MAGE","ROGUE","HUNTRESS","DUELIST","CLERIC")).total==6,"six marks total");
        check(meta.completion(Arrays.asList("WARRIOR")).normal==1&&meta.isUnlocked("item.fused_vessel"),"old progress retained");
        check(meta.mark("WARRIOR","goo")==MetaProgress.Mark.NORMAL,"legacy Goo mark retained for migration");
        meta.record(new MetaProgress.Event("boss.ice_golem","MAGE",MetaProgress.Difficulty.NORMAL,true));
        check(meta.completion(Arrays.asList("MAGE")).normal==0,"regional golem does not award mark");
        meta.record(new MetaProgress.Event("boss.goo","MAGE",MetaProgress.Difficulty.NORMAL,true));
        check(meta.completion(Arrays.asList("MAGE")).normal==0,"regional Goo does not award mark");
        meta.record(new MetaProgress.Event("boss.yog","MAGE",MetaProgress.Difficulty.NORMAL,true));
        check(meta.completion(Arrays.asList("MAGE")).normal==1,"Yog awards independent hero mark");
        System.out.println("PASS "+checks+" checks");
    }
}
