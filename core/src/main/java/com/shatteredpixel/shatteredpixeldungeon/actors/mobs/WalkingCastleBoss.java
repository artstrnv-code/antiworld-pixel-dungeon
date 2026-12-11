package com.shatteredpixel.shatteredpixeldungeon.actors.mobs;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.SkeletonKey;
import com.shatteredpixel.shatteredpixeldungeon.items.spells.WallSpell;
import com.shatteredpixel.shatteredpixeldungeon.levels.*;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CityExpansionSprite;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;
import java.util.*;
/** Ordinary damage cannot modify the reflection counter. Weapon positions and cooldowns are persistent. */
public class WalkingCastleBoss extends AncientExpansionMobs.LargeBoss {
    private int reflected, rotation, tick, bomb=-1, warning;
    private int[] cooldown=new int[ModularWeaponAPI.COUNT], fired=new int[ModularWeaponAPI.COUNT];
    private boolean defeated;
    public int bombCell(){return bomb;}
    public int bombWarning(){return warning;}
    {spriteClass=CityExpansionSprite.Castle.class;stats(429981696,12,22,45,0,0,60,30);properties.add(Property.INORGANIC);}
    @Override protected int size(){return 13;}
    @Override protected String bossId(){return "walking_castle";}
    public int slot(int m){return ModularWeaponAPI.slot(m,rotation);}
    public boolean firing(int m){return fired[m]>0;}
    @Override public boolean isInvulnerable(Class effect){return true;}
    @Override public void damage(int n,Object source){if(n>0)start();}
    @Override public void die(Object source){if(defeated)return;if(reflected<12){HP=35831808*ModularWeaponAPI.remaining(reflected);return;}defeated=true;super.die(source);}
    @Override protected boolean fits(int at){Level l=Dungeon.level;int[] body=AncientEncounterRules.footprint(l.width(),l.height(),at,13);if(body.length!=169)return false;
        for(int p:body){Char c=Actor.findChar(p);if(l.getTransition(p)!=null||l.isRegionalSpecial(p)||l.pit[p]||(c!=null&&c!=this)||p==bomb)return false;
            if(l.solid[p]&&l.map[p]!=Terrain.WALL&&l.map[p]!=Terrain.WALL_DECO)return false;}
        return true;
    }
    private void advance(){if(rooted)return;Level l=Dungeon.level;int best=pos;for(int c:AncientGeometry.neighbors8(l.width(),l.height(),pos))if(fits(c)&&l.distance(c,Dungeon.hero.pos)<l.distance(best,Dungeon.hero.pos))best=c;
        if(best==pos)return;for(int p:AncientEncounterRules.footprint(l.width(),l.height(),best,13))if(l.map[p]==Terrain.WALL||l.map[p]==Terrain.WALL_DECO)TemporalStasisAPI.change(l,p,Terrain.CITY_STREET);
        move(best,true);if(sprite!=null)sprite.place(pos);Dungeon.observe();
    }
    private void impact(){Level l=Dungeon.level;int p=bomb;bomb=-1;fired[0]=3;com.shatteredpixel.shatteredpixeldungeon.effects.CastleBombFlight.show(ModularWeaponAPI.cell(l.width(),pos,slot(0)),p);
        if(l.map[p]==Terrain.WALL||l.map[p]==Terrain.WALL_DECO||Blob.volumeAt(p,SkeletonKey.KeyWall.class)>0||Blob.volumeAt(p,com.shatteredpixel.shatteredpixeldungeon.actors.hero.spells.WallOfLight.LightWall.class)>0){com.shatteredpixel.shatteredpixeldungeon.effects.CastleBombFlight.show(p,pos);reflected=ModularWeaponAPI.reflect(reflected,true);HP=35831808*ModularWeaponAPI.remaining(reflected);if(ModularWeaponAPI.victorious(reflected))die(this);}
        else {if(l.heroFOV[p])com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter.get(p).burst(com.shatteredpixel.shatteredpixeldungeon.effects.particles.BlastParticle.FACTORY,12);for(Char c:new ArrayList<>(Actor.chars()))if(c!=this&&l.distance(c.pos,p)<=2)c.damage(30,this);}
    }
    @Override protected boolean act(){if(!started&&range()<=11)start();if(!ready()){spend(TICK);return true;}Level l=Dungeon.level;tick++;
        if(bomb>=0){if(--warning<=0){impact();if(defeated)return true;}else GameScene.targetedCell(bomb,0xFFAA44,warning);}
        if(bomb<0&&tick%10==1&&l.getTransition(Dungeon.hero.pos)==null){bomb=Dungeon.hero.pos;warning=ModularWeaponAPI.WARNING;GameScene.targetedCell(bomb,0xFFAA44,warning);Dungeon.hero.interrupt();}
        if(tick%3==0)rotation=(rotation+5)%ModularWeaponAPI.COUNT;
        if(tick%2==0)advance();
        int attacks=0;
        for(int index=1;index<cooldown.length;index++){int i=1+Math.floorMod(index-1+tick/2,cooldown.length-1);
            if(fired[i]>0)fired[i]--;if(cooldown[i]>0){cooldown[i]--;continue;}if(attacks>=1||tick%2!=0)continue;
            int from=ModularWeaponAPI.cell(l.width(),pos,slot(i)),kind=ModularWeaponAPI.kind(i),range=l.distance(from,Dungeon.hero.pos);
            if(kind==ModularWeaponAPI.ARM){if(tick%12!=0||l.mobs.size()>18)continue;for(int p:around(1))if(l.passable[p]&&Actor.findChar(p)==null&&l.getTransition(p)==null){Mob m=((WalkingCastleLevel)l).createMob();m.pos=p;GameScene.add(m,1);break;}}
            else {int reach=kind==ModularWeaponAPI.FLAME?4:kind==ModularWeaponAPI.PISTOL?7:12;if(range>reach||new com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica(from,Dungeon.hero.pos,com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica.PROJECTILE).collisionPos!=Dungeon.hero.pos)continue;
                com.shatteredpixel.shatteredpixeldungeon.effects.FinalHazardEffect.show(kind==ModularWeaponAPI.FLAME?"djinn_wind":"djinn_magic_projectile",from,Dungeon.hero.pos);Dungeon.hero.damage(kind==ModularWeaponAPI.CANNON?22:kind==ModularWeaponAPI.FLAME?14:10,this);if(kind==ModularWeaponAPI.FLAME&&Dungeon.hero.isAlive())Buff.affect(Dungeon.hero,Burning.class).reignite(Dungeon.hero);}
            fired[i]=2;cooldown[i]=kind==ModularWeaponAPI.ARM?20:10;attacks++;
        }if(fired[0]>0)fired[0]--;spend(TICK);return true;
    }
    @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("castle_reflected",reflected);b.put("castle_rotation",rotation);b.put("castle_tick",tick);b.put("castle_bomb",bomb);b.put("castle_warning",warning);b.put("castle_cd",cooldown);b.put("castle_fired",fired);b.put("castle_defeated",defeated);}
    @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);reflected=b.getInt("castle_reflected");rotation=b.getInt("castle_rotation");tick=b.getInt("castle_tick");bomb=b.contains("castle_bomb")?b.getInt("castle_bomb"):-1;warning=b.getInt("castle_warning");if(b.contains("castle_cd"))cooldown=Arrays.copyOf(b.getIntArray("castle_cd"),ModularWeaponAPI.COUNT);if(b.contains("castle_fired"))fired=Arrays.copyOf(b.getIntArray("castle_fired"),ModularWeaponAPI.COUNT);defeated=b.getBoolean("castle_defeated");HT=429981696;HP=35831808*ModularWeaponAPI.remaining(reflected);}
    public static class Dispenser extends HardMobs.Base {
        private int stock=12;
        {spriteClass=CityExpansionSprite.Dispenser.class;stats(1,0,0,0,0,0,0,0);alignment=Alignment.NEUTRAL;state=PASSIVE;properties.add(Property.IMMOVABLE);properties.add(Property.INORGANIC);}
        @Override public boolean isInvulnerable(Class effect){return true;}
        @Override public void damage(int n,Object source){}
        @Override public void die(Object source){}
        @Override protected boolean act(){if(stock>0&&Dungeon.hero.isAlive()&&Dungeon.level.distance(pos,Dungeon.hero.pos)<=2){int n=Math.min(3,stock);int best=-1;Level l=Dungeon.level;for(int p:AncientGeometry.neighbors8(l.width(),l.height(),pos))if(l.passable[p]&&!l.solid[p]&&!l.pit[p]&&(Actor.findChar(p)==null||Actor.findChar(p)==Dungeon.hero)&&(best<0||l.distance(p,Dungeon.hero.pos)<l.distance(best,Dungeon.hero.pos)))best=p;if(best>=0){l.drop(new WallSpell().quantity(n),best).sprite.drop();stock-=n;}}spend(TICK);return true;}
        @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("pain_stock",stock);}
        @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);stock=b.getInt("pain_stock");}
    }
}
