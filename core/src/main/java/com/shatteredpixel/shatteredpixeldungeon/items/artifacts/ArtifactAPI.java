package com.shatteredpixel.shatteredpixeldungeon.items.artifacts;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.*;
import com.shatteredpixel.shatteredpixeldungeon.items.keys.*;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfWealth;
import com.watabou.utils.Random;
import java.util.ArrayList;

/** Jeweler artifact hooks. Direct bonus charge deliberately cannot trigger another transfer. */
public final class ArtifactAPI {
    private ArtifactAPI() {}
    // Provisional balance for effects whose numbers are not specified.
    public static final float PROC_CHANCE = .20f;
    public static String description(Artifact a){
        if(!TaintedMageAPI.isJeweler(Dungeon.hero))return "";
        String key=null;
        if(a instanceof TimekeepersHourglass)key="hourglass";
        else if(a instanceof ChaliceOfBlood)key="chalice";
        else if(a instanceof AlchemistsToolkit)key="toolkit";
        else if(a instanceof EtherealChains)key="chains";
        else if(a instanceof DriedRose)key="rose";
        else if(a instanceof HornOfPlenty)key="horn";
        else if(a instanceof TalismanOfForesight)key="talisman";
        else if(a instanceof UnstableSpellbook)key="book";
        else if(a instanceof SandalsOfNature)key="sandals";
        else if(a instanceof MasterThievesArmband)key="armband";
        else if(a instanceof SkeletonKey)key="key";
        if(key==null)return "";
        return "\n\n"+com.shatteredpixel.shatteredpixeldungeon.messages.Messages.get(ArtifactAPI.class,"jeweler")+" "+com.shatteredpixel.shatteredpixeldungeon.messages.Messages.get(ArtifactAPI.class,key);
    }
    public static boolean enhanced(Artifact a){return TaintedMageAPI.enhanced(a);}
    public static boolean primary(Artifact a){return TaintedMageAPI.primary(a);}
    public static boolean preserve(Artifact a){return enhanced(a)&&Random.Float()<PROC_CHANCE;}
    public static boolean primaryType(Class<? extends Artifact> type){return TaintedMageAPI.isJeweler(Dungeon.hero)&&type.isInstance(Dungeon.hero.belongings.artifact())&&primary(Dungeon.hero.belongings.artifact());}
    public static boolean stasis(Char target){return target==Dungeon.hero&&TaintedMageAPI.isJeweler(Dungeon.hero)&&target.buff(TimekeepersHourglass.timeStasis.class)!=null;}
    public static void crossCharge(Artifact source){
        if(!enhanced(source))return;
        float amount=TaintedMageRules.crossCharge(Dungeon.hero.pointsInTalent(Talent.MANA_FROM_ARTIFACTS));
        if(amount<=0)return;
        ArrayList<Artifact> choices=TaintedMageAPI.artifacts(Dungeon.hero);
        choices.remove(source);choices.removeIf(a->!a.canReceiveJewelerCharge());
        if(!choices.isEmpty())Random.element(choices).receiveJewelerCharge(amount);
    }
    public static void chains(Artifact a,Hero hero,Char enemy,int cost){
        if(preserve(a))Buff.affect(hero,Barrier.class).incShield(3);
        if(primary(a)&&enemy!=null&&enemy.alignment==Char.Alignment.ENEMY)enemy.damage(Math.max(1,2*cost),a);
    }
    public static void horn(Artifact a,Hero h,int charges){
        if(enhanced(a))h.HP=Math.min(h.HT,h.HP+2*charges);
        if(primary(a))for(Buff b:h.buffs())if(b instanceof FlavourBuff&&b.type==Buff.buffType.NEGATIVE)((FlavourBuff)b).shorten(.8f);
    }
    public static void key(Artifact a){
        if(!preserve(a))return;
        Key k;switch(Random.Int(3)){case 0:k=new IronKey(Dungeon.depth,Dungeon.branch);break;case 1:k=new GoldenKey(Dungeon.depth,Dungeon.branch);break;default:k=new CrystalKey(Dungeon.depth,Dungeon.branch);}
        com.shatteredpixel.shatteredpixeldungeon.journal.Notes.add(k);
    }
    public static float theftMultiplier(Artifact a,Hero hero){return enhanced(a)?RingOfWealth.dropChanceMultiplier(hero):1f;}
}
