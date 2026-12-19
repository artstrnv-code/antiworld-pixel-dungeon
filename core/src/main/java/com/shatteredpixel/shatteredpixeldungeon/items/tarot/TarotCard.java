package com.shatteredpixel.shatteredpixeldungeon.items.tarot;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.ArchaeologistAPI;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.MagicReplayAPI;
import com.shatteredpixel.shatteredpixeldungeon.items.Ankh;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Artifact;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfUpgrade;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.Scroll;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfMagicMapping;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.Potion;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHealing;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.Runestone;
import com.shatteredpixel.shatteredpixeldungeon.items.futhark.FutharkRune;
import com.shatteredpixel.shatteredpixeldungeon.items.spells.Spell;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.Pickaxe;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.PhantomTome;
import com.shatteredpixel.shatteredpixeldungeon.items.heretic.PhantomCookbook;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.CursedWand;
import com.shatteredpixel.shatteredpixeldungeon.robots.RobotMob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.RatKing;
import com.shatteredpixel.shatteredpixeldungeon.difficulty.DifficultyAPI;
import com.shatteredpixel.shatteredpixeldungeon.jpm.game.JpmAddressBook;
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
import com.shatteredpixel.shatteredpixeldungeon.effects.SpellSprite;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Point;
import com.watabou.noosa.audio.Sample;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;

/** Identified consumables with a common action and serialized next-floor effect. */
public abstract class TarotCard extends Item {
 {stackable=true;defaultAction="READ";image=ItemSpriteSheet.SCROLL_KAUNAN;}
 @Override public boolean isIdentified(){return true;}
 @Override public boolean isUpgradable(){return false;}
 @Override public int value(){return 40*quantity();}
 @Override public ArrayList<String> actions(Hero h){ArrayList<String> a=super.actions(h);a.add("READ");return a;}
 @Override public void execute(Hero h,String action){super.execute(h,action);if(!"READ".equals(action)||!h.belongings.contains(this))return;if(this instanceof Chariot){((Chariot)this).choose(h);return;} if(this instanceof Empress){((Empress)this).choose(h);return;} consume(h);apply(h);if(h.isAlive() && !(this instanceof Death) && !(this instanceof ReversedHangedMan) && (!(this instanceof ReversedDeath) || h.HP>0))h.spendAndNext(1);}
 public boolean archaeologyReplay(Hero h,int cell){
  if(this instanceof Chariot){Level l=Dungeon.level;if(l.passable[cell]&&Actor.findChar(cell)==null){ScrollOfTeleportation.appear(h,cell);l.occupyCell(h);Dungeon.observe();GameScene.updateFog();}return false;}
  if(this instanceof Empress)return false;
  apply(h);return this instanceof Death||this instanceof ReversedHangedMan;
 }
 protected abstract void apply(Hero h);
 /** Upright and reversed arcana are explicit classes, not a property of the item's stack. */
 public final boolean upright(){return !getClass().getSimpleName().startsWith("Reversed");}
 protected final void consume(Hero h){if(!(this instanceof Empress))com.shatteredpixel.shatteredpixeldungeon.actors.hero.ArchaeologistAPI.record(h,this,com.shatteredpixel.shatteredpixeldungeon.actors.hero.ArchaeologistAPI.Kind.TAROT);detach(h.belongings.backpack);Catalog.countUse(getClass());AncientCityEventAPI.wake(Dungeon.level,h.pos,AncientCityEventAPI.Reason.ARCANA);com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.world.RoomItemEvents.used(h,this,h.pos);}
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
 public static class Magician extends TarotCard {{image=ItemSpriteSheet.lastSurvivorTarot(2);} protected void apply(Hero h){give(h,RemainsItem.get(Random.element(HeroClass.publicHeroes())));}}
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

 /** Wheel acts once per inventory object, including equipped gear and bag contents. */
 private static void fortune(Hero h,boolean reversed){
  int half=com.shatteredpixel.shatteredpixeldungeon.content.V7Rules.halfCurrent(h.HP);
  java.util.Set<Item> seen=java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<Item,Boolean>());
  for(Item i:h.belongings)seen.add(i);
  for(Item i:seen){if(!i.isUpgradable()&&!(i instanceof EquipableItem)&&!(i instanceof com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand))continue;
   boolean upgrade=i.isUpgradable()&&(reversed||Random.Int(2)==0);
   if(upgrade&&i.isUpgradable())i.upgrade(2);
   if(reversed||!upgrade)i.setCursed(true);
  }
  h.updateHT(false);GameScene.updateItemDisplays=true;
  if(reversed){Buff.affect(h,FortunePoints.class).grant(Random.Int(4));h.HP=Math.max(1,h.HP-half);}
 }
 public static class FortunePoints extends Buff {
  {revivePersists=true;}
  private int[] counts=new int[4];
  public void grant(int index){counts[index]+=2;}
  public static int points(Hero h,int tier){FortunePoints b=h.buff(FortunePoints.class);return b==null||tier<1||tier>4?0:b.counts[tier-1];}
  @Override public boolean act(){spend(TICK);return true;}
  @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("counts",counts);}
  @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);if(b.contains("counts")){int[] c=b.getIntArray("counts");if(c.length==4)counts=c;}}
 }
 public static class WheelOfFortune extends TarotCard {{image=ItemSpriteSheet.V7_TAROT_BASE;} protected void apply(Hero h){fortune(h,false);}}
 public static class ReversedWheelOfFortune extends TarotCard {{image=ItemSpriteSheet.V7_TAROT_BASE+1;} protected void apply(Hero h){fortune(h,true);}}
 public static class Devil extends TarotCard {{image=ItemSpriteSheet.V7_TAROT_BASE+2;} protected void apply(Hero h){for(Char c:Actor.chars())if(c!=h&&c.isAlive()&&com.shatteredpixel.shatteredpixeldungeon.content.GiantHeroAPI.reach(h,c)<=5)c.damage(Random.IntRange(60,100),this);GameScene.flash(0x80AA3322);}}
 public static class ReversedDevil extends TarotCard implements Hero.Doom {{image=ItemSpriteSheet.V7_TAROT_BASE+3;} protected void apply(Hero h){Buff.detach(h,Berserk.class);h.ghostForm=false;h.ghostHP=-1;h.HP=0;h.die(this);}public void onDeath(){Dungeon.updateLevelExplored();com.shatteredpixel.shatteredpixeldungeon.Statistics.gameWon=true;com.shatteredpixel.shatteredpixeldungeon.Rankings.INSTANCE.submit(true,this);}}
 public static class Moon extends TarotCard {{image=ItemSpriteSheet.V7_TAROT_BASE+4;} protected void apply(Hero h){Buff.affect(h,MoonAura.class).start(false,h.pos);}}
 public static class ReversedMoon extends TarotCard {{image=ItemSpriteSheet.V7_TAROT_BASE+5;} protected void apply(Hero h){Buff.affect(h,ReverseMoonAura.class).start(true,h.pos);}}
 public static class MoonAura extends Buff {
  private int left,center,depth,branch;private boolean reversed;
  public void start(boolean reverse,int at){left=30;center=at;depth=Dungeon.depth;branch=Dungeon.branch;reversed=reverse;}
  @Override public boolean act(){if(Dungeon.level==null||!target.isAlive()||left--<=0||(reversed&&(depth!=Dungeon.depth||branch!=Dungeon.branch))){detach();return true;}
   int at=reversed?center:target.pos,r=reversed?4:3;Level l=Dungeon.level;
   for(Char c:Actor.chars())if(c!=target&&c.isAlive()&&c.alignment==Char.Alignment.ENEMY){boolean hit=false;int[] body=c instanceof com.shatteredpixel.shatteredpixeldungeon.actors.MultiCellBody?((com.shatteredpixel.shatteredpixeldungeon.actors.MultiCellBody)c).occupied(l):new int[]{c.pos};for(int p:body)if(l.distance(at,p)<=r){hit=true;break;}if(hit){if(reversed){c.HP=Math.min(c.HT,c.HP+8);Buff.affect(c,com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Doom.class);}else c.damage(Random.IntRange(5,10),this);}}
   if(l.insideMap(at)&&l.heroFOV[at]){com.watabou.noosa.Halo halo=new com.watabou.noosa.Halo(r*16,reversed?0xAA55CC:0xAADDFF,.25f){float life=.4f;@Override public void update(){super.update();life-=com.watabou.noosa.Game.elapsed;if(life<=0)killAndErase();}};halo.point((at%l.width()+.5f)*16,(at/l.width()+.5f)*16);GameScene.effect(halo);}spend(TICK);return true;
  }
  @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("left",left);b.put("center",center);b.put("depth",depth);b.put("branch",branch);b.put("reversed",reversed);}
  @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);left=b.getInt("left");center=b.getInt("center");depth=b.getInt("depth");branch=b.getInt("branch");reversed=b.getBoolean("reversed");}
 }
 public static class ReverseMoonAura extends MoonAura {}

 /** Multiplier consumed by both wand and artifact recharge code. */
 public static float rechargeMultiplier(Char target){
  return target!=null && target.buff(PermanentRecharge.class)!=null ? 2f : 1f;
 }

 private static boolean magicObject(Item item){
  return item instanceof Scroll || item instanceof Potion || item instanceof Wand || item instanceof Runestone
    || item instanceof FutharkRune || item instanceof TarotCard
    || item instanceof Spell && ((Spell)item).archaeologySupported();
 }

 private static ArrayList<Item> magicInventory(Hero h){
  ArrayList<Item> result=new ArrayList<>();
  for(Item item:h.belongings)if(magicObject(item))result.add(item);
  return result;
 }

 private static void summon(Mob mob,Hero h,boolean ally){
  ArrayList<Integer> cells=DifficultyAPI.freeCells(h.pos,5);
  if(cells.isEmpty())return;
  mob.pos=cells.remove(0);
  if(ally){
   mob.makeSummonedAlly();
   // Native summoned allies must use their normal ally AI. A programmable
   // robot is the exception: it stays passive until its J$ program runs.
   mob.state=mob instanceof RobotMob ? mob.PASSIVE : mob.WANDERING;
  }else mob.state=mob.HUNTING;
  GameScene.add(mob);
  Dungeon.level.occupyCell(mob);
 }

 private static void fillCharges(Hero h){
  for(Item item:h.belongings){
   if(item instanceof Wand){Wand wand=(Wand)item;wand.curCharges=wand.maxCharges;wand.partialCharge=0;}
   else if(item instanceof Artifact)((Artifact)item).fillCharges();
  }
  Item.updateQuickslot();
  GameScene.updateItemDisplays=true;
 }

 private static void emptyCharges(Hero h){
  for(Item item:h.belongings){
   if(item instanceof Wand){Wand wand=(Wand)item;wand.curCharges=0;wand.partialCharge=0;}
   else if(item instanceof Artifact)((Artifact)item).emptyCharges();
  }
  Item.updateQuickslot();
  GameScene.updateItemDisplays=true;
 }

 /** The Sun applies three safe, randomly generated magic items without adding them to inventory. */
 private static void randomSpells(Hero h,int count){
  int applied=0,attempts=0;
  while(applied<count&&attempts<count*4&&h.isAlive()){
   attempts++;
   Item spell=Generator.randomUsingDefaults(Random.oneOf(Generator.Category.POTION,Generator.Category.SCROLL,
     Generator.Category.WAND,Generator.Category.STONE,Generator.Category.RUNE));
   if(spell!=null){
    // replay() returns true only when the effect changes floors. It is not a
    // success flag, so count the generated item explicitly; otherwise an
    // ordinary potion or wand would make the loop run twelve times.
    boolean travel=MagicReplayAPI.replay(h,spell,MagicReplayAPI.target(h));
    applied++;
    if(travel)break;
   }
  }
 }
 public static class Sun extends TarotCard {{image=ItemSpriteSheet.extraTarot(0);} protected void apply(Hero h){randomSpells(h,3);}}

 /** The reversed Sun consumes up to four prepared magic objects and repeats each effect three times. */
 public static class ReversedSun extends TarotCard {{image=ItemSpriteSheet.extraTarot(1);} protected void apply(Hero h){
  ArrayList<Item> candidates=magicInventory(h);Random.shuffle(candidates);
  if(candidates.isEmpty())return;
  int count=Math.min(4,candidates.size());
  for(int i=0;i<count;i++){
   Item source=candidates.get(i).detach(h.belongings.backpack);
   if(source==null)continue;
   for(int repeat=0;repeat<3&&h.isAlive();repeat++){
    boolean travel=MagicReplayAPI.replay(h,source,MagicReplayAPI.target(h));
    if(travel)break;
   }
  }
  Item.updateQuickslot();GameScene.updateItemDisplays=true;
 }}

 /** Friendly DM-200, deliberately using the same summoned-ally flag as other ally creators. */
 public static class Emperor extends TarotCard {{image=ItemSpriteSheet.extraTarot(2);} protected void apply(Hero h){summon(new DM200(),h,true);}}
 /** A blank droid is a real RobotMob, so its normal J$ terminal can be opened immediately. */
 public static class ReversedEmperor extends TarotCard {{image=ItemSpriteSheet.extraTarot(3);} protected void apply(Hero h){summon(new RobotMob(),h,true);}}

 public static class Strength extends TarotCard {{image=ItemSpriteSheet.extraTarot(4);} protected void apply(Hero h){
  for(int i=0;i<10;i++){YogDzewa.Larva larva=new YogDzewa.Larva();larva.HP=1;larva.HT=1;summon(larva,h,false);}
 }}
 /** An icicle warning is shown on every floor cell, with the native icicle hit source. */
 public static class ReversedStrength extends TarotCard {{image=ItemSpriteSheet.extraTarot(5);} protected void apply(Hero h){
  Level level=Dungeon.level;
  for(int cell=0;cell<level.length();cell++)if(level.insideMap(cell)&&level.passable[cell]){
   GameScene.targetedCell(cell,.2f);
   Char ch=Actor.findChar(cell);
   if(ch!=null&&ch.isAlive())ch.damage(Random.IntRange(3,6),new IceGolem.Icicle());
  }
 }}

 public static class Hermit extends TarotCard {{image=ItemSpriteSheet.extraTarot(6);} protected void apply(Hero h){summon(new RatKing(),h,true);}}

 /** Finds a distant room with no graph exits when one exists, then loads it with a large loot cache. */
 private static void lootRoom(Hero h){
  Level level=Dungeon.level;Room selected=null;Room current=null;
  if(level instanceof RegularLevel){
   RegularLevel regular=(RegularLevel)level;current=regular.room(h.pos);
   int best=-1;
   for(Room room:regular.rooms()){
    if(room==current)continue;
    int center=level.pointToCell(room.center());
    if(!level.insideMap(center)||!level.passable[center]||Actor.findChar(center)!=null)continue;
    int distance=level.distance(h.pos,center);
    boolean noExit=room.connected.isEmpty();
    boolean selectedNoExit=selected!=null&&selected.connected.isEmpty();
    if(selected==null || noExit&&!selectedNoExit || noExit==selectedNoExit&&distance>best){selected=room;best=distance;}
   }
  }
  ArrayList<Integer> cells=new ArrayList<>();
  if(selected!=null){
   for(int y=selected.top+1;y<selected.bottom;y++)for(int x=selected.left+1;x<selected.right;x++){
    int cell=x+y*level.width();
    if(level.insideMap(cell)&&level.passable[cell]&&!level.pit[cell]&&Actor.findChar(cell)==null&&level.heaps.get(cell)==null)cells.add(cell);
   }
  }
  if(cells.isEmpty())cells=DifficultyAPI.freeCells(h.pos,Math.max(8,level.width()/2));
  if(cells.isEmpty())return;
  Random.shuffle(cells);int destination=cells.remove(0);ScrollOfTeleportation.appear(h,destination);level.occupyCell(h);Dungeon.observe();GameScene.updateFog();
  int amount=Math.min(8,cells.size());
  for(int i=0;i<amount;i++){Item loot=Generator.randomUsingDefaults();if(loot!=null)level.drop(loot,cells.get(i)).sprite.drop();}
 }
 public static class ReversedHermit extends TarotCard {{image=ItemSpriteSheet.extraTarot(7);} protected void apply(Hero h){lootRoom(h);}}

 public static class Justice extends TarotCard {{image=ItemSpriteSheet.extraTarot(8);} protected void apply(Hero h){fillCharges(h);}}
 /** Permanent recharge speed is a buff, so it survives floor transitions and saves cleanly. */
 public static class PermanentRecharge extends Buff {{revivePersists=true;type=buffType.POSITIVE;}}
 public static class ReversedJustice extends TarotCard {{image=ItemSpriteSheet.extraTarot(9);} protected void apply(Hero h){emptyCharges(h);Buff.affect(h,PermanentRecharge.class);}}

 public static class Star extends TarotCard {{image=ItemSpriteSheet.extraTarot(10);} protected void apply(Hero h){h.futharkLevel();Buff.prolong(h,Weakness.class,100f);}}
 public static class ReversedStar extends TarotCard {{image=ItemSpriteSheet.extraTarot(11);} protected void apply(Hero h){
  SuperNovaTracker nova=Buff.append(h,SuperNovaTracker.class);nova.pos=h.pos;nova.harmsAllies=true;
  SuperNovaRepeat repeat=Buff.affect(h,SuperNovaRepeat.class);repeat.turnsLeft=250;
 }}
 public static class SuperNovaRepeat extends Buff {
  {revivePersists=true;}
  private int turnsLeft;
  @Override public boolean act(){if(--turnsLeft<=0){if(target!=null&&target.isAlive()){SuperNovaTracker nova=Buff.append(target,SuperNovaTracker.class);nova.pos=target.pos;nova.harmsAllies=true;}detach();return true;}spend(TICK);return true;}
  @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("turns_left",turnsLeft);}
  @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);turnsLeft=b.getInt("turns_left");}
 }

 public static class Temperance extends TarotCard {{image=ItemSpriteSheet.extraTarot(12);} protected void apply(Hero h){Buff.affect(h,TemperanceBlessing.class);}}
 public static class TemperanceBlessing extends Buff {{revivePersists=true;type=buffType.POSITIVE;}}
 /** Called before ordinary death handling. The card consumes any Ankh, including an unblessed one. */
 public static boolean tryTemperanceRevive(Hero h){
  TemperanceBlessing blessing=h.buff(TemperanceBlessing.class);if(blessing==null)return false;
  ArrayList<Ankh> ankhs=h.belongings.getAllItems(Ankh.class);if(ankhs.isEmpty())return false;
  Ankh ankh=ankhs.get(0);blessing.detach();h.interrupt();h.ghostForm=false;h.ghostHP=-1;h.HP=h.HT/4;PotionOfHealing.cure(h);Buff.prolong(h,Invulnerability.class,Invulnerability.DURATION);
  SpellSprite.show(h,SpellSprite.ANKH);GameScene.flash(0x80FFFF40);Sample.INSTANCE.play(Assets.Sounds.TELEPORT);GLog.w(Messages.get(h,"revive"));Statistics.ankhsUsed++;Catalog.countUse(Ankh.class);ankh.detach(h.belongings.backpack);return true;
 }

 /** Full restoration followed by a lethal wave; nearby enemies also receive the visible high-damage hit. */
 public static class ReversedTemperance extends TarotCard {{image=ItemSpriteSheet.extraTarot(13);} protected void apply(Hero h){
  h.HP=h.HT;fillCharges(h);h.STR=Math.max(1,h.STR-2);
  for(Char ch:new ArrayList<Char>(Actor.chars()))if(ch!=h&&ch.isAlive()&&ch.alignment==Char.Alignment.ENEMY){
   if(Dungeon.level.distance(h.pos,ch.pos)<=3)ch.damage(Random.IntRange(80,120),this);
   if(ch.isAlive()&&ch instanceof Mob){ch.HP=0;ch.die(this);}
  }
  GameScene.flash(0xAAFFCC66);
 }}

 public static class Tower extends TarotCard {{image=ItemSpriteSheet.extraTarot(14);} protected void apply(Hero h){String hash=JpmAddressBook.randomHash();if(hash!=null)GLog.p(Messages.get(this,"address",hash));}}
 public static class ReversedTower extends TarotCard {{image=ItemSpriteSheet.extraTarot(15);} protected void apply(Hero h){give(h,new Pickaxe().level(7).identify());}}

 public static class World extends TarotCard {{image=ItemSpriteSheet.extraTarot(16);} protected void apply(Hero h){ScrollOfMagicMapping.reveal(h);WorldMapping mapping=Buff.affect(h,WorldMapping.class);mapping.turnsLeft=1234;}}
 public static class WorldMapping extends Buff {
  {revivePersists=true;type=buffType.POSITIVE;}
  private int turnsLeft;
  @Override public boolean act(){if(--turnsLeft<=0){if(target instanceof Hero&&target.isAlive())ScrollOfMagicMapping.reveal((Hero)target);detach();return true;}spend(TICK);return true;}
  @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("turns_left",turnsLeft);}
  @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);turnsLeft=b.getInt("turns_left");}
 }

 public static class ReversedWorld extends TarotCard {{image=ItemSpriteSheet.extraTarot(17);} protected void apply(Hero h){
  ArrayList<Class<? extends Mob>> bosses=new ArrayList<>();bosses.add(Goo.class);bosses.add(Tengu.class);bosses.add(DM300.class);bosses.add(DwarfKing.class);bosses.add(YogDzewa.class);bosses.add(IceGolem.class);bosses.add(Vanishing.class);Random.shuffle(bosses);
  for(int i=0;i<5&&i<bosses.size();i++){Mob boss=com.watabou.utils.Reflection.newInstance(bosses.get(i));if(boss!=null)summon(boss,h,false);}
  Buff.prolong(h,Invulnerability.class,10f);for(Item item:h.belongings)if(item.isUpgradable())item.upgrade(2);Item.updateQuickslot();GameScene.updateItemDisplays=true;
 }}
}
