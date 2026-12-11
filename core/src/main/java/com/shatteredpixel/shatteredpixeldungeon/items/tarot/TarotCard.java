package com.shatteredpixel.shatteredpixeldungeon.items.tarot;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfUpgrade;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.PhantomTome;
import com.shatteredpixel.shatteredpixeldungeon.items.heretic.PhantomCookbook;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.InterlevelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.journal.Catalog;
import com.watabou.utils.Random;
import com.watabou.utils.Bundle;
import java.util.ArrayList;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.*;
import com.shatteredpixel.shatteredpixeldungeon.items.EquipableItem;
import com.shatteredpixel.shatteredpixeldungeon.items.remains.RemainsItem;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.ThrowingStone;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.PhantomMagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.*;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.levels.*;
import com.shatteredpixel.shatteredpixeldungeon.routes.*;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.watabou.utils.Point;

/** Identified consumables with a common action and serialized next-floor effect. */
public abstract class TarotCard extends Item {
 {stackable=true;defaultAction="READ";image=ItemSpriteSheet.SCROLL_KAUNAN;}
 @Override public boolean isIdentified(){return true;}
 @Override public boolean isUpgradable(){return false;}
 @Override public int value(){return 40*quantity();}
 @Override public ArrayList<String> actions(Hero h){ArrayList<String> a=super.actions(h);a.add("READ");return a;}
 @Override public void execute(Hero h,String action){super.execute(h,action);if(!"READ".equals(action)||!h.belongings.contains(this))return;if(this instanceof Chariot){((Chariot)this).choose(h);return;} if(this instanceof Empress){((Empress)this).choose(h);return;} consume(h);apply(h);if(h.isAlive() && !(this instanceof Death) && !(this instanceof ReversedHangedMan) && (!(this instanceof ReversedDeath) || h.HP>0))h.spendAndNext(1);}
 protected abstract void apply(Hero h);
 /** Upright and reversed arcana are explicit classes, not a property of the item's stack. */
 public final boolean upright(){return !getClass().getSimpleName().startsWith("Reversed");}
 protected final void consume(Hero h){detach(h.belongings.backpack);Catalog.countUse(getClass());AncientCityEventAPI.wake(Dungeon.level,h.pos,AncientCityEventAPI.Reason.ARCANA);com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.world.RoomItemEvents.used(h,this,h.pos);}
 private static void give(Hero h,Item i){if(!i.collect())Dungeon.level.drop(i,h.pos);}
 public static class NextFloor extends Buff {
  public int chances,penalty,source=-1;
  @Override public boolean act(){spend(1);return true;}
  @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("chances",chances);b.put("penalty",penalty);b.put("source",source);}
  @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);chances=b.getInt("chances");penalty=b.getInt("penalty");source=b.getInt("source");}
 }
 public static class Priestess extends TarotCard { {image=ItemSpriteSheet.TAROT_BASE+0;} protected void apply(Hero h){NextFloor b=Buff.affect(h,NextFloor.class);b.source=Dungeon.depth+1000*Dungeon.branch;b.chances++;}}
 public static class ReversedPriestess extends TarotCard { {image=ItemSpriteSheet.TAROT_BASE+1;} protected void apply(Hero h){NextFloor b=Buff.affect(h,NextFloor.class);b.source=Dungeon.depth+1000*Dungeon.branch;b.penalty-=2;h.tarotHT+=20;h.updateHT(true);}}
 public static class Death extends TarotCard { {image=ItemSpriteSheet.TAROT_BASE+2;} protected void apply(Hero h){Dungeon.tarotReset();InterlevelScene.mode=InterlevelScene.Mode.RESET;ShatteredPixelDungeon.switchNoFade(InterlevelScene.class);}}
 public static class ReversedDeath extends TarotCard implements Hero.Doom { {image=ItemSpriteSheet.TAROT_BASE+3;} protected void apply(Hero h){give(h,new ScrollOfUpgrade().quantity(4));h.HP=0;h.die(this);}public void onDeath(){Dungeon.fail(this);}}
 private static void randomEffects(Hero h,boolean good,int count){ArrayList<Class<? extends FlavourBuff>> pool=new ArrayList<>();if(good){pool.add(Haste.class);pool.add(Bless.class);pool.add(Invisibility.class);pool.add(Levitation.class);pool.add(Adrenaline.class);pool.add(MindVision.class);pool.add(Recharging.class);}else{pool.add(Blindness.class);pool.add(Weakness.class);pool.add(Vulnerable.class);pool.add(Slow.class);pool.add(Roots.class);pool.add(Vertigo.class);pool.add(Cripple.class);pool.add(Hex.class);}for(int i=0;i<count;i++)Buff.prolong(h,pool.remove(Random.Int(pool.size())),15);}
 public static class Lovers extends TarotCard { {image=ItemSpriteSheet.TAROT_BASE+4;} protected void apply(Hero h){randomEffects(h,true,3);}}
 public static class ReversedLovers extends TarotCard { {image=ItemSpriteSheet.TAROT_BASE+5;} protected void apply(Hero h){randomEffects(h,false,5);h.HP=h.HT;GameScene.updateItemDisplays=true;}}
 public static class Hierophant extends TarotCard { {image=ItemSpriteSheet.TAROT_BASE+6;} protected void apply(Hero h){give(h,new PhantomTome());}}
 public static class ReversedHierophant extends TarotCard { {image=ItemSpriteSheet.TAROT_BASE+7;} protected void apply(Hero h){give(h,new PhantomCookbook());}}

 // The room API is preferred; fixed arenas use the connected visible area as fallback.
 public static class Fool extends TarotCard {{image=ItemSpriteSheet.lastSurvivorTarot(0);} protected void apply(Hero h){give(h,new ThrowingStone().level(15).quantity(1));}}
 public static class ReversedFool extends TarotCard {{image=ItemSpriteSheet.lastSurvivorTarot(1);} protected void apply(Hero h){
  Level l=Dungeon.level; com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room room=l instanceof RegularLevel?((RegularLevel)l).room(h.pos):null;
  for(Char c:new ArrayList<Char>(Actor.chars()))if(c.isAlive()&&(c==h||(room!=null?room.inside(new Point(c.pos%l.width(),c.pos/l.width())):l.heroFOV[c.pos])))c.damage(1,this);
 }}
 public static class Magician extends TarotCard {{image=ItemSpriteSheet.lastSurvivorTarot(2);} protected void apply(Hero h){give(h,RemainsItem.get(Random.element(HeroClass.values())));}}
 public static class ReversedMagician extends TarotCard {{image=ItemSpriteSheet.lastSurvivorTarot(3);} protected void apply(Hero h){give(h,new PhantomMagicMissile());}}
 public static class Chariot extends TarotCard {{image=ItemSpriteSheet.lastSurvivorTarot(4);} protected void apply(Hero h){} void choose(Hero h){GameScene.selectCell(new CellSelector.Listener(){
  public void onSelect(Integer c){Level l=Dungeon.level;if(c==null||!h.belongings.contains(Chariot.this)||c<0||c>=l.length()||!(l.visited[c]||l.mapped[c])||!l.passable[c]||l.pit[c]||Actor.findChar(c)!=null)return;
   consume(h);ScrollOfTeleportation.appear(h,c);l.occupyCell(h);Dungeon.observe();GameScene.updateFog();h.spendAndNext(1);}
  public String prompt(){return Messages.get(Chariot.this,"prompt");}
 });}}
 public static class ReversedChariot extends TarotCard {{image=ItemSpriteSheet.lastSurvivorTarot(5);} protected void apply(Hero h){Buff.affect(h,ChariotCycle.class).start();}}
 /** Persistent curse: forty active turns, then a random dormant interval. */
 public static class ChariotCycle extends Buff {
  {revivePersists=true;}
  private int left=40;private boolean active=true;
  @Override public int icon(){return active?com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator.ROOTS:super.icon();}
  public static boolean active(Char ch){ChariotCycle b=ch.buff(ChariotCycle.class);return b!=null&&b.active;}
  public void start(){active=true;left=40;target.rooted=true;}
  @Override public boolean attachTo(Char ch){boolean attached=super.attachTo(ch);if(attached&&active)ch.rooted=true;return attached;}
  @Override public boolean act(){if(--left<=0){active=!active;left=active?40:Random.IntRange(60,240);if(!active&&target.buff(Roots.class)==null)target.rooted=false;}if(active)target.rooted=true;spend(1);return true;}
  @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("left",left);b.put("active",active);}
  @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);left=b.getInt("left");active=b.getBoolean("active");if(target!=null&&active)target.rooted=true;}
  @Override public void detach(){if(target.buff(Roots.class)==null)target.rooted=false;super.detach();}
 }
 public static class HangedMan extends TarotCard {{image=ItemSpriteSheet.lastSurvivorTarot(6);} protected void apply(Hero h){
  ArrayList<Item> best=new ArrayList<>();int lvl=-1;for(Item i:h.belongings){if(!i.isUpgradable()||i.level()<0)continue;if(i.level()>lvl){best.clear();lvl=i.level();}if(i.level()==lvl)best.add(i);}if(best.isEmpty())return;
  Item i=Random.element(best);if(i.isEquipped(h)&&i instanceof EquipableItem){boolean wasCursed=i.cursed;i.cursed=false;boolean removed=((EquipableItem)i).doUnequip(h,false,false);i.cursed=wasCursed;if(!removed)return;}else i.detachAll(h.belongings.backpack);give(h,new ScrollOfUpgrade().quantity(lvl+1));
 }}
 public static class ReversedHangedMan extends TarotCard {{image=ItemSpriteSheet.lastSurvivorTarot(7);} protected void apply(Hero h){
  RouteRegistry.Floor<Level> current=RouteGame.currentFloor();if(current==null){h.spendAndNext(1);return;}ArrayList<RouteRegistry.Floor<Level>> floors=new ArrayList<>();for(RouteRegistry.Floor<Level> f:RouteGame.floors())if(f.region.equals(current.region)&&f!=current)floors.add(f);if(floors.isEmpty()){h.spendAndNext(1);return;}
  RouteRegistry.Floor<Level> f=Random.element(floors);InterlevelScene.returnDepth=f.address.depth;InterlevelScene.returnBranch=f.address.branch;InterlevelScene.returnPos=-1;InterlevelScene.mode=InterlevelScene.Mode.RETURN;ShatteredPixelDungeon.switchNoFade(InterlevelScene.class);
 }}
 public static class Empress extends TarotCard {{image=ItemSpriteSheet.lastSurvivorTarot(8);} protected void apply(Hero h){} void choose(Hero h){if(h.belongings.weapon() instanceof MeleeWeapon)((MeleeWeapon)h.belongings.weapon()).tarotAbility(h,this);}
  public void used(Hero h){if(h.belongings.contains(this))consume(h);}
 }
 private static ArrayList<Integer> freeCells(){Level l=Dungeon.level;ArrayList<Integer> cells=new ArrayList<>();for(int i=0;i<l.length();i++)if(l.insideMap(i)&&l.passable[i]&&!l.pit[i]&&Actor.findChar(i)==null&&l.heaps.get(i)==null&&l.getTransition(i)==null)cells.add(i);return cells;}
 public static class ReversedEmpress extends TarotCard {{image=ItemSpriteSheet.lastSurvivorTarot(9);} protected void apply(Hero h){ArrayList<Integer> cells=freeCells();for(int i=0;i<4&&!cells.isEmpty();i++){Bee bee=new Bee();bee.spawn(Dungeon.scalingDepth());bee.HP=bee.HT;bee.pos=cells.remove(Random.Int(cells.size()));bee.setPotInfo(-1,null);GameScene.add(bee);}}}
 public static class Judgement extends TarotCard {{image=ItemSpriteSheet.lastSurvivorTarot(10);} protected void apply(Hero h){ArrayList<Mob> mobs=new ArrayList<>();for(Mob m:Dungeon.level.mobs)if(m.isAlive()&&m.alignment==Char.Alignment.ENEMY&&!Char.hasProp(m,Char.Property.BOSS))mobs.add(m);if(!mobs.isEmpty()){Mob m=Random.element(mobs);m.HP=0;m.die(this);}}}
 public static class ReversedJudgement extends TarotCard {{image=ItemSpriteSheet.lastSurvivorTarot(11);} protected void apply(Hero h){ArrayList<Integer> cells=freeCells();for(int i=0;i<3&&!cells.isEmpty();i++){Firebomb b=new Firebomb();int pos=cells.remove(Random.Int(cells.size()));Actor.addDelayed(b.fuse=new Bomb.Fuse().ignite(b),2);Dungeon.level.drop(b,pos);}}}
}
