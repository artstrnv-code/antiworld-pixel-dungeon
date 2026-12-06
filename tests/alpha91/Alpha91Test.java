import com.shatteredpixel.shatteredpixeldungeon.actors.hero.TaintedRules;
import com.shatteredpixel.shatteredpixeldungeon.content.MirrorRules;
public class Alpha91Test {
 static int checks; static void check(boolean b){if(!b)throw new AssertionError("check "+checks);checks++;}
 public static void main(String[] args){
  // ALPHA18 replaces the obsolete level-based training curve with permanent STR.
  check(Math.abs(TaintedRules.trainingChance(10)-.40)<1e-9);check(Math.abs(TaintedRules.trainingChance(30)-.05)<1e-9);
  for(int i=10;i<=20;i++)check(Math.abs(TaintedRules.trainingChance(i)-Math.max(.05,.4*Math.pow(.8,i-10)))<1e-9);
  check(TaintedRules.trainingChance(0)==TaintedRules.trainingChance(10));
  check(TaintedRules.trainingChance(21)==TaintedRules.trainingChance(30));
  check(TaintedRules.trainingChance(Integer.MIN_VALUE)==.40);
  check(TaintedRules.trainingChance(Integer.MAX_VALUE)==.05);
  check(TaintedRules.WARRIOR_ACCURACY_MULTIPLIER==1.25f);
  for(int i=10;i<20;i++)check(TaintedRules.trainingChance(i)>TaintedRules.trainingChance(i+1));
  check(TaintedRules.experience(10)==12);check(TaintedRules.experience(100)==115);
  check(TaintedRules.health(1)==5);check(TaintedRules.health(2)==15);check(TaintedRules.meal(1)==3);check(TaintedRules.meal(2)==5);
  for(int i=0;i<=3;i++){check(TaintedRules.weightStrength(i)==i+1);check(TaintedRules.weightDuration(i)==(i>=2?400:300));check(TaintedRules.sumoDamage(20,i)==20*i);}
  check(TaintedRules.crushDamage(1)>TaintedRules.crushDamage(2));check(Math.abs(TaintedRules.negativeDuration(3)-.4f)<.0001f);
  // Balance hotfix: use native STR and retain the earned +1 reward.
  check(TaintedRules.startingStrength(10,false)==10);
  check(TaintedRules.startingStrength(10,true)==11);
  check(TaintedRules.KETTLEBELL_STRENGTH==20);
  check(TaintedRules.KETTLEBELL_ACCURACY==4f);
  check(Math.abs(1f/TaintedRules.KETTLEBELL_DELAY-3f)<1e-6f);
  check(TaintedRules.kettlebellDamage(5)==10);
  check(TaintedRules.kettlebellDamage(30)==60);
  check(TaintedRules.kettlebellDamage(6)==12);
  check(TaintedRules.kettlebellDamage(36)==72);
  check(MirrorRules.EXTRA_MIN==15);check(MirrorRules.EXTRA_MAX==30);
  System.out.println("ALPHA 9.1 regression (ALPHA18 balance): "+checks+" pure rule checks passed");
 }
}
