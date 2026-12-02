package com.shatteredpixel.shatteredpixeldungeon.actors.mobs;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.NPC;
import com.shatteredpixel.shatteredpixeldungeon.content.MusicStudio;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.RockerGuitar;
import com.shatteredpixel.shatteredpixeldungeon.items.keys.RedKey;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.*;
import com.shatteredpixel.shatteredpixeldungeon.windows.*;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;
import java.util.ArrayList;
/** Per-floor quest state lives with the NPC; record rewards live in the profile. */
public class GnomeRocker extends NPC {
 private boolean accepted,completed;
 {spriteClass=GnomeSprites.Rocker.class;properties.add(Property.IMMOVABLE);}
 @Override public boolean reset(){return true;}
 @Override public boolean isInvulnerable(Class effect){return true;}
 @Override public void damage(int amount,Object src){}
 @Override public boolean interact(Char c){if(c!=Dungeon.hero)return false;Hero h=Dungeon.hero;
  if(TaintedHuntressAPI.huntress(h)){dialog("punk");return true;}
  if(completed){dialog("done");return true;}
  RockerGuitar guitar=h.belongings.getItem(RockerGuitar.class);
  if(accepted&&guitar!=null){int record=MusicStudio.reward();if(record==MusicStudio.ERROR){dialog("error");return true;}
   guitar.detachAll(h.belongings.backpack);completed=true;
   if(record==MusicStudio.COMPLETE){Dungeon.level.drop(new Gold(com.shatteredpixel.shatteredpixeldungeon.content.MusicStudioRules.COMPLETE_GOLD),h.pos).sprite.drop();dialog("gold");}
   else com.watabou.noosa.Game.runOnRenderThread(()->GameScene.show(new WndTitledMessage(new ItemSprite(MusicStudio.icon(record)),Messages.get(this,"record"),MusicStudio.title(record))));
   return true;}
  if(!accepted){Level l=Dungeon.level;boolean[] reachable=reachable(l,h.pos);ArrayList<Integer> cells=new ArrayList<>();for(int p=0;p<l.length();p++)if(reachable[p]&&l.insideMap(p)&&l.passable[p]&&!l.pit[p]&&(!(l instanceof com.shatteredpixel.shatteredpixeldungeon.levels.GnomeRegularLevel)||!(((com.shatteredpixel.shatteredpixeldungeon.levels.GnomeRegularLevel)l).room(p) instanceof com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.RockerGuitarRoom))&&(!(l instanceof com.shatteredpixel.shatteredpixeldungeon.levels.GnomeMinesLevel)||p%l.width()<35)&&l.distance(p,h.pos)>=5&&l.getTransition(p)==null&&Actor.findChar(p)==null&&l.heaps.get(p)==null)cells.add(p);
   if(!cells.isEmpty()){Keykeeper k=new Keykeeper();k.pos=Random.element(cells);GameScene.add(k);accepted=true;}
   dialog("quest");}
  else dialog("waiting");return true;
 }
 private static boolean[] reachable(Level l,int start){boolean[] seen=new boolean[l.length()];java.util.ArrayDeque<Integer> q=new java.util.ArrayDeque<>();q.add(start);seen[start]=true;while(!q.isEmpty()){int p=q.remove();for(int off:com.watabou.utils.PathFinder.NEIGHBOURS8){int n=p+off;if(l.insideMap(n)&&!seen[n]&&l.passable[n]&&!l.pit[n]){seen[n]=true;q.add(n);}}}return seen;}
 private void dialog(String key){com.watabou.noosa.Game.runOnRenderThread(()->GameScene.show(new WndQuest(this,Messages.get(this,key))));}
 @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("accepted",accepted);b.put("completed",completed);}
 @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);accepted=b.getBoolean("accepted");completed=b.getBoolean("completed");}
 public static class Keykeeper extends DinosaurMob {
  private boolean noticed;private int targetCell=-1,delay,cooldown;
  {spriteClass=GnomeSprites.Keykeeper.class;HP=HT=64;low=8;high=15;EXP=10;maxLvl=30;}
  @Override public void notice(){super.notice();if(!noticed){noticed=true;yell(Messages.get(this,"notice"));}}
  @Override protected boolean act(){if(paralysed>0)return super.act();if(targetCell>=0){if(--delay<=0){int p=targetCell;targetCell=-1;for(Char c:new ArrayList<Char>(Actor.chars()))if(c!=this&&Dungeon.level.distance(c.pos,p)<=1){c.damage(Random.NormalIntRange(12,20),this);if(c==Dungeon.hero&&!c.isAlive())Dungeon.fail(this);}com.watabou.noosa.audio.Sample.INSTANCE.play(com.shatteredpixel.shatteredpixeldungeon.Assets.Sounds.BLAST);com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter.get(p).burst(com.shatteredpixel.shatteredpixeldungeon.effects.Speck.factory(com.shatteredpixel.shatteredpixeldungeon.effects.Speck.ROCK),8);cooldown=3;}else warnRock(1f);spend(TICK);return true;}
   if(cooldown>0)cooldown--;if(seesHero()){if(!noticed)notice();if(cooldown==0&&Dungeon.level.distance(pos,Dungeon.hero.pos)>1){targetCell=Dungeon.hero.pos;delay=2;warnRock(2f);GameScene.effect(new com.shatteredpixel.shatteredpixeldungeon.effects.RockerRock(pos,targetCell));spend(TICK);return true;}}
   return super.act();}
  private void warnRock(float duration){for(int p=0;p<Dungeon.level.length();p++)if(Dungeon.level.insideMap(p)&&Dungeon.level.distance(p,targetCell)<=1)GameScene.targetedCell(p,duration);}
  @Override public void updateSpriteState(){super.updateSpriteState();if(targetCell>=0)warnRock(Math.max(1,delay));}
  @Override public void die(Object cause){int p=pos;super.die(cause);Dungeon.level.drop(new RedKey(),p).sprite.drop();}
  @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("noticed",noticed);b.put("target",targetCell);b.put("delay",delay);b.put("cooldown",cooldown);}
  @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);noticed=b.getBoolean("noticed");targetCell=b.contains("target")?b.getInt("target"):-1;delay=b.getInt("delay");cooldown=b.getInt("cooldown");}
 }
}
