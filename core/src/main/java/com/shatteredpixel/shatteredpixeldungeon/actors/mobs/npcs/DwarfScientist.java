package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs;
import com.shatteredpixel.shatteredpixeldungeon.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.*;
import com.shatteredpixel.shatteredpixeldungeon.items.*;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.utils.*;
import java.util.ArrayList;
import com.shatteredpixel.shatteredpixeldungeon.items.dinosaur.*;
import com.shatteredpixel.shatteredpixeldungeon.items.food.ChargrilledMeat;
import com.shatteredpixel.shatteredpixeldungeon.sprites.DinosaurSprite;
import com.shatteredpixel.shatteredpixeldungeon.windows.*;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.watabou.noosa.Game;
/** Quest state is serialized with the scientist. Existing smith room provides the branch entrance. */
public class DwarfScientist extends NPC {
 public boolean given,completed,mutagen,hostile;private int points,meat,upgrades,ticks; private FocusedFireWand returnedWand;
 {spriteClass=DinosaurSprite.DwarfScientist.class;}
 private String msg(String key){return Messages.get(this,key);}
 public void makeHostile(){if(hostile)return;hostile=true;HP=HT=444;alignment=Alignment.ENEMY;state=HUNTING;properties.add(Property.MINIBOSS);}
 @Override protected boolean act(){if(!hostile)return super.act();if(paralysed==0&&++ticks%4==0){for(int p:PathFinder.NEIGHBOURS8)DinosaurTerrain.place(Dungeon.level,pos+p,DinosaurTerrain.Kind.RESIN,true);spend(TICK);return true;}if(paralysed==0&&Dungeon.level.distance(pos,Dungeon.hero.pos)<=5&&new com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica(pos,Dungeon.hero.pos,com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica.PROJECTILE).collisionPos.intValue()==Dungeon.hero.pos&&ticks%3==0){Dungeon.hero.damage(Random.IntRange(8,16),new FocusedFireWand());Buff.affect(Dungeon.hero,Burning.class).reignite(Dungeon.hero);spend(TICK);return true;}return super.act();}
 @Override public int damageRoll(){return Random.IntRange(8,15);}@Override public int attackSkill(Char c){return 22;}
 @Override public boolean interact(Char c){if(hostile)return false;if(c!=Dungeon.hero)return super.interact(c);Hero h=Dungeon.hero;Game.runOnRenderThread(()->{if(!given){GameScene.show(new WndQuest(this,msg("intro")));given=true;FocusedFireWand w=new FocusedFireWand();w.questLoan=true;w.identify(false);if(!w.collect())Dungeon.level.drop(w,h.pos).sprite.drop();return;}if(!completed){int count=0;for(AmberMosquito i:h.belongings.getAllItems(AmberMosquito.class))count+=i.quantity();if(count<3){GameScene.show(new WndQuest(this,msg("reminder")));return;}boolean boss=com.shatteredpixel.shatteredpixeldungeon.routes.RouteGame.context().event("resin.pterodactyl."+Dungeon.depth);for(AmberMosquito i:h.belongings.getAllItems(AmberMosquito.class))i.detachAll(h.belongings.backpack);points=DinosaurRules.questPoints(count,boss);for(FocusedFireWand w:h.belongings.getAllItems(FocusedFireWand.class))if(w.questLoan){returnedWand=(FocusedFireWand)w.detachAll(h.belongings.backpack);break;}completed=true;}rewards(h);});return true;}
 private void rewards(Hero h){GameScene.show(new WndOptions(name(),msg("points")+" "+points,msg("wand")+" (250)",msg("upgrade")+" ("+(1000+1000*upgrades)+")",msg("mutagen")+" (400)",msg("meat")+" (30; "+meat+"/30)"){
 @Override protected void onSelect(int i){if(i==0){if(points>=250&&returnedWand!=null){FocusedFireWand w=returnedWand;returnedWand=null;w.questLoan=false;points-=250;if(!w.collect())Dungeon.level.drop(w,h.pos).sprite.drop();}}else if(i==1){int cost=1000*(1+upgrades);if(points>=cost)GameScene.selectItem(new WndBag.ItemSelector(){public String textPrompt(){return msg("upgrade");}public boolean itemSelectable(Item item){return item.isUpgradable()&&item.isIdentified()&&!item.cursed&&item.level()<2;}public void onSelect(Item item){if(item!=null&&points>=cost){points-=cost;upgrades++;item.upgrade();GameScene.updateItemDisplays=true;}}});}else if(i==2&&points>=400&&!mutagen){points-=400;mutagen=true;Item m=new Mutagen();if(!m.collect())Dungeon.level.drop(m,h.pos).sprite.drop();}else if(i==3&&points>=30&&meat<30){points-=30;meat++;Item food=new ChargrilledMeat();if(!food.collect())Dungeon.level.drop(food,h.pos).sprite.drop();}}});}
 @Override public boolean reset(){return true;}
 @Override public boolean isInvulnerable(Class effect){return !hostile||super.isInvulnerable(effect);}
 @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("given",given);b.put("completed",completed);b.put("mutagen",mutagen);b.put("hostile",hostile);b.put("points",points);b.put("meat",meat);b.put("upgrades",upgrades);b.put("ticks",ticks);if(returnedWand!=null)b.put("returned_wand",returnedWand);}
 @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);given=b.getBoolean("given");completed=b.getBoolean("completed");mutagen=b.getBoolean("mutagen");hostile=b.getBoolean("hostile");points=b.getInt("points");meat=b.getInt("meat");upgrades=b.getInt("upgrades");ticks=b.getInt("ticks");returnedWand=(FocusedFireWand)b.get("returned_wand");if(hostile){alignment=Alignment.ENEMY;properties.add(Property.MINIBOSS);}}
}
