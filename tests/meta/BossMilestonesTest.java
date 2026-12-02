import com.shatteredpixel.shatteredpixeldungeon.meta.*;
public class BossMilestonesTest {
 public static void main(String[] args){
  MetaProgress p=new MetaProgress();int count=0;
  for(String id:new String[]{"item.excalibur","feature.hard","mob.destroyer"})p.registerUnlock(new MetaProgress.Unlock(id,e->false));
  if(BossMilestones.advance(count,false,true)!=0||BossMilestones.advance(count,true,false)!=0)throw new AssertionError("invalid runs");
  for(int i=1;i<=12;i++){
   count=BossMilestones.advance(count,true,true);BossMilestones.applyDwarfRewards(p,count);
   if(count!=i || p.isUnlocked("item.excalibur")!=(i>=1)||p.isUnlocked("feature.hard")!=(i>=5)||p.isUnlocked("mob.destroyer")!=(i>=10))throw new AssertionError("threshold "+i);
  }
  MetaProgress loaded=new MetaProgress();loaded.restore(p.exportMarks(),p.exportUnlocks());
  if(!loaded.isUnlocked("mob.destroyer")||BossMilestones.advance(count,true,false)!=12)throw new AssertionError("restore / replay");
  System.out.println("PASS ALPHA 7.1 dwarf milestones: 1/5/10, replay, ineligible run and unlock snapshot");
 }
}