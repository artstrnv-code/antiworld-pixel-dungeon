package com.shatteredpixel.shatteredpixeldungeon.actors.mobs;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.TaintedHuntressAPI;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.*;
import com.shatteredpixel.shatteredpixeldungeon.items.*;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.*;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.*;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.*;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.levels.*;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.*;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;
import java.util.ArrayList;
/** NPC combat only for the tainted huntress. No ordinary quest or shop callbacks. */
public class HostileNPC extends Mob {
    public enum Role { GHOST, SKELETON, MERCHANT, WANDMAKER, SMITH, IMP, RAT_KING }
    private Role role=Role.GHOST;
    private boolean revived, shieldGiven;
    private int turns;
    private ArrayList<Item> stock=new ArrayList<>();
    {alignment=Alignment.ENEMY;state=HUNTING;EXP=0;lootChance=0;defenseSkill=10;}
    public HostileNPC(){}
    private HostileNPC(Role role, Mob original){this.role=role;pos=original.pos;HP=HT=role==Role.MERCHANT||role==Role.WANDMAKER?120:role==Role.SMITH?230:role==Role.IMP?100:1;setup();}
    private void setup(){switch(role){case GHOST:spriteClass=GhostSprite.class;flying=true;break;case SKELETON:spriteClass=ChainedSkeletonSprite.class;break;case MERCHANT:spriteClass=ShopkeeperSprite.class;break;case WANDMAKER:spriteClass=WandmakerSprite.class;break;case SMITH:spriteClass=BlacksmithSprite.class;break;case IMP:spriteClass=ImpSprite.class;break;default:spriteClass=RatKingSprite.class;}if(!immortal())properties.add(Property.MINIBOSS);}
    private void giveShield(){shieldGiven=true;Buff.affect(this,WandmakerShield.class).setShield(80);}
    public boolean immortal(){return role==Role.GHOST||role==Role.SKELETON;}
    private static Role role(Mob m){if(m instanceof ChainedSkeleton)return Role.SKELETON;if(m instanceof Ghost)return Role.GHOST;if(m instanceof Shopkeeper)return ((Shopkeeper)m).hostileForHuntress()?Role.MERCHANT:null;if(m instanceof Wandmaker)return Role.WANDMAKER;if(m instanceof Blacksmith)return Role.SMITH;if(m instanceof Imp)return Role.IMP;if(m instanceof RatKing||m instanceof FrozenRatKing)return Role.RAT_KING;return null;}
    public static void convert(Level l){ArrayList<HostileNPC> shops=new ArrayList<>();for(Mob m:new ArrayList<>(l.mobs)){Role r=role(m);if(r==null)continue;HostileNPC n=new HostileNPC(r,m);l.mobs.remove(m);if(Actor.chars().contains(m)){Actor.remove(m);if(m.sprite!=null)m.sprite.killAndErase();GameScene.add(n);}else l.mobs.add(n);if(r==Role.WANDMAKER)n.giveShield();if(r==Role.MERCHANT)shops.add(n);if(r==Role.WANDMAKER)for(Class<?> type:Generator.Category.WAND.classes){if(Wand.class.isAssignableFrom(type)){Item wand=(Item)com.watabou.utils.Reflection.newInstance(type);if(wand!=null){wand.level(Random.IntRange(2,3));n.stock.add(wand);}}}}
        if(!shops.isEmpty())for(Heap heap:new ArrayList<>(l.heaps.valueList()))if(heap.type==Heap.Type.FOR_SALE){HostileNPC nearest=shops.get(0);for(HostileNPC n:shops)if(l.distance(n.pos,heap.pos)<l.distance(nearest.pos,heap.pos))nearest=n;boolean peacefulOwner=false;for(Mob m:l.mobs)if(m instanceof Shopkeeper&&l.distance(m.pos,heap.pos)<l.distance(nearest.pos,heap.pos)){peacefulOwner=true;break;}if(!peacefulOwner){nearest.stock.addAll(heap.items);heap.destroy();}}
    }
    @Override public String name(){return Messages.get(HostileNPC.class,role.name().toLowerCase(java.util.Locale.ROOT));}
    @Override public String description(){return Messages.get(HostileNPC.class,role.name().toLowerCase(java.util.Locale.ROOT)+"_desc");}
    @Override public boolean isInvulnerable(Class effect){return immortal()||super.isInvulnerable(effect);}
    @Override public boolean isImmune(Class effect){return immortal()||super.isImmune(effect);}
    @Override public void damage(int amount,Object src){if(!immortal())super.damage(amount,src);}
    @Override public void die(Object cause){if(immortal()){HP=HT=1;return;}if(role==Role.MERCHANT&&!revived){revived=true;stock.clear();HP=HT;for(Buff b:new ArrayList<>(buffs()))if(b.type==Buff.buffType.NEGATIVE&&!(b instanceof Spores))b.detach();if(sprite!=null)CellEmitter.get(pos).burst(Speck.factory(Speck.LIGHT),12);return;}super.die(cause);}
    @Override public int attackSkill(Char target){return role==Role.RAT_KING?30:20;}
    @Override public int damageRoll(){if(role==Role.RAT_KING)return Random.IntRange(40,80);if(role==Role.SMITH)return Random.IntRange(12,24);if(role==Role.MERCHANT){for(Item i:stock)if(i instanceof MeleeWeapon)return ((MeleeWeapon)i).damageRoll(this);}return Random.IntRange(3,8);}
    @Override public int drRoll(){int dr=super.drRoll();for(Item i:stock)if(i instanceof Armor){Armor a=(Armor)i;return dr+Random.IntRange(a.DRMin(),a.DRMax());}return dr;}
    @Override public float speed(){for(Item i:stock)if(i instanceof RingOfHaste)return 1.3f*super.speed();return super.speed();}
    private boolean line(Char c){return new Ballistica(pos,c.pos,Ballistica.PROJECTILE).collisionPos.intValue()==c.pos;}
    private Mob closestFungus(){Mob best=null;int dist=Integer.MAX_VALUE;for(Mob m:Dungeon.level.mobs)if(m instanceof FungalMob&&m.isAlive()){int d=Dungeon.level.distance(pos,m.pos);if(d<dist){best=m;dist=d;}}return best;}
    private boolean moveToward(int cell){int old=pos;if(getCloser(cell)){spend(1f/speed());return moveSprite(old,pos);}spend(TICK);return true;}
    private boolean hit(Char c){if(sprite!=null)sprite.turnTo(pos,c.pos);attack(c);spend(TICK);return true;}
    private boolean canReach(Char c){int range=1;for(Item i:stock)if(i instanceof MeleeWeapon)range=Math.max(range,((MeleeWeapon)i).reachFactor(this));return Dungeon.level.distance(pos,c.pos)<=range&&line(c);}
    @Override protected boolean act(){if(fieldOfView==null||fieldOfView.length!=Dungeon.level.length())fieldOfView=new boolean[Dungeon.level.length()];Dungeon.level.updateFieldOfView(this,fieldOfView);turns++;if(role==Role.WANDMAKER&&!shieldGiven)giveShield();if(paralysed>0){spend(TICK);return true;}
        Mob fungus=closestFungus();Char hero=Dungeon.hero;
        if(immortal()){if(fungus==null){int dest=Dungeon.level.randomDestination(this);return moveToward(dest);}int d=Dungeon.level.distance(pos,fungus.pos);if(d<=1){fungus.damage(role==Role.GHOST?Random.IntRange(1,2):100000,this);spend(TICK);return true;}if(role==Role.SKELETON&&d<=6){int old=pos;Ballistica chainRay=new Ballistica(pos,fungus.pos,Ballistica.PROJECTILE);int step=chainRay.path.size()>1?chainRay.path.get(1):old;if(step!=old&&Actor.findChar(step)==null&&Dungeon.level.passable[step]){int far=step;Ballistica ray=new Ballistica(pos,fungus.pos,Ballistica.PROJECTILE);for(int p:ray.path){if(p==pos)continue;if(p==fungus.pos||!Dungeon.level.passable[p]||Actor.findChar(p)!=null||Dungeon.level.distance(pos,p)>5)break;far=p;}move(far,false);if(sprite!=null){sprite.place(pos);sprite.parent.add(new com.shatteredpixel.shatteredpixeldungeon.effects.Chains(old,pos,com.shatteredpixel.shatteredpixeldungeon.effects.Effects.Type.ETHEREAL_CHAIN,null));com.watabou.noosa.audio.Sample.INSTANCE.play(com.shatteredpixel.shatteredpixeldungeon.Assets.Sounds.CHAINS);}spend(TICK);return true;}}return moveToward(fungus.pos);}
        if(role==Role.IMP){if(Dungeon.level.distance(pos,hero.pos)<=3){if(turns%3==0){int p=Dungeon.level.randomDestination(this);if(p>=0&&Actor.findChar(p)==null)ScrollOfTeleportation.appear(this,p);}else {int old=pos;if(getFurther(hero.pos))moveSprite(old,pos);}spend(TICK);return true;}Char victim=fungus==null?hero:fungus;if(Dungeon.level.distance(pos,victim.pos)<=7&&line(victim)){fire(victim.pos,2);spend(2f);return true;}return moveToward(fungus==null?Dungeon.level.randomDestination(this):victim.pos);}
        if(role==Role.SMITH&&turns%4==0){for(int p=0;p<Dungeon.level.length();p++)if(Dungeon.level.distance(pos,p)<=2&&Actor.findChar(p)==null)MetalFloor.plate(Dungeon.level,p);spend(TICK);return true;}
        Char victim=fungus!=null&&Dungeon.level.distance(pos,fungus.pos)<=6?fungus:hero;
        if(role==Role.MERCHANT&&HP<HT/2){for(Item item:new ArrayList<>(stock))if(item instanceof PotionOfHealing){stock.remove(item);HP=Math.min(HT,HP+40);spend(TICK);return true;}}
        if(line(victim)&&Dungeon.level.distance(pos,victim.pos)<=7&&!stock.isEmpty()){
            ArrayList<Item> ranged=new ArrayList<>();for(Item i:stock)if(i instanceof Wand||i instanceof MissileWeapon||i instanceof PotionOfLiquidFlame||i instanceof PotionOfToxicGas||i instanceof PotionOfParalyticGas)ranged.add(i);
            if(!ranged.isEmpty()&&(role==Role.WANDMAKER||!canReach(victim)||turns%2==0)){Item i=Random.element(ranged);if(i instanceof Wand)cast((Wand)i,victim);else if(i instanceof MissileWeapon)victim.damage(((MissileWeapon)i).damageRoll(this),i);else if(i instanceof PotionOfLiquidFlame)fire(victim.pos,1);else if(i instanceof PotionOfToxicGas)GameScene.add(Blob.seed(victim.pos,12,ToxicGas.class));else GameScene.add(Blob.seed(victim.pos,10,ParalyticGas.class));if(sprite!=null)sprite.turnTo(pos,victim.pos);spend(2f);return true;}
        }
        if(canReach(victim))return hit(victim);return moveToward(victim.pos);
    }
    private void fire(int cell,int radius){for(int p=0;p<Dungeon.level.length();p++)if(Dungeon.level.distance(cell,p)<=radius&&!Dungeon.level.solid[p]){Char c=Actor.findChar(p);if(c!=null&&c!=this){c.damage(Random.IntRange(8,15),this);if(c.isAlive())Buff.affect(c,Burning.class).reignite(c);}GameScene.add(Blob.seed(p,4,Fire.class));}}
    private void cast(Wand w,Char target){int lvl=w.level(),p=target.pos;int dmg=w instanceof DamageWand?Random.NormalIntRange(((DamageWand)w).min(lvl),((DamageWand)w).max(lvl)):5+2*lvl;
        // NPC-safe equivalents: never call Wand.onZap, which assumes a Hero caster.
        if(w instanceof WandOfFireblast){fire(p,1);return;}
        if(w instanceof WandOfCorrosion){GameScene.add(Blob.seed(p,12,CorrosiveGas.class).setStrength(2+lvl));return;}
        if(w instanceof WandOfFrost){target.damage(dmg,w);if(target.isAlive())Buff.prolong(target,Chill.class,5+lvl);return;}
        if(w instanceof WandOfCorruption){Buff.prolong(target,Weakness.class,6+lvl);Buff.prolong(target,Hex.class,6+lvl);return;}
        if(w instanceof WandOfRegrowth){Buff.prolong(target,Roots.class,3+lvl);return;}
        if(w instanceof WandOfTransfusion){target.damage(dmg,w);HP=Math.min(HT,HP+5+lvl);return;}
        if(w instanceof WandOfBlastWave){target.damage(dmg,w);if(target.isAlive())Buff.prolong(target,Vertigo.class,3+lvl);return;}
        if(w instanceof WandOfPrismaticLight){target.damage(dmg,w);if(target.isAlive())Buff.prolong(target,Blindness.class,3+lvl);return;}
        if(w instanceof WandOfLivingEarth){Buff.affect(this,WandmakerShield.class).incShield(3+lvl);target.damage(dmg,w);return;}
        if(w instanceof WandOfWarding){target.damage(dmg,w);Buff.affect(this,WandmakerShield.class).incShield(2);return;}
        if(w instanceof WandOfLightning||w instanceof NuclearWand){for(Char c:new ArrayList<>(Actor.chars()))if(c!=this&&c.alignment!=Alignment.ENEMY&&Dungeon.level.distance(p,c.pos)<=1)c.damage(dmg,w);return;}
        target.damage(dmg,w);
    }
    public static class WandmakerShield extends ShieldBuff {{type=buffType.POSITIVE;}@Override public int icon(){return com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator.ARMOR;}@Override public String iconTextDisplay(){return Integer.toString(shielding());}@Override public boolean act(){spend(TICK);return true;}}
    @Override public boolean reset(){return true;}
    @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("role",role);b.put("revived",revived);b.put("shieldGiven",shieldGiven);b.put("turns",turns);b.put("stock",stock);}
    @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);role=b.getEnum("role",Role.class);revived=b.getBoolean("revived");shieldGiven=b.getBoolean("shieldGiven");turns=b.getInt("turns");stock.clear();for(com.watabou.utils.Bundlable v:b.getCollection("stock"))if(v instanceof Item)stock.add((Item)v);setup();}
}
