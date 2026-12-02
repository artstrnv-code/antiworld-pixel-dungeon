// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.items.shards;
import com.shatteredpixel.shatteredpixeldungeon.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.items.*;
import com.shatteredpixel.shatteredpixeldungeon.sprites.*;
import com.shatteredpixel.shatteredpixeldungeon.content.Alpha71;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.spells.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.*;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.levels.*;
import com.shatteredpixel.shatteredpixeldungeon.plants.Plant;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.utils.Random;
import java.util.ArrayList;
import java.util.Comparator;
/** The six shards share a single consume action and native save-compatible effects. */
public abstract class IndorShard extends Item {
    public static final String AC_USE="USE";
    { stackable=true; defaultAction=AC_USE; }
    @Override public boolean isIdentified(){return true;}
    @Override public boolean isUpgradable(){return false;}
    @Override public ArrayList<String> actions(Hero hero){ ArrayList<String> a=super.actions(hero); a.add(AC_USE); return a; }
    @Override public void execute(Hero hero,String action){ super.execute(hero,action); if(AC_USE.equals(action)&&hero.belongings.contains(this)){ detach(hero.belongings.backpack); apply(hero); hero.sprite.operate(hero.pos); hero.spendAndNext(1f); } }
    protected abstract void apply(Hero hero);
    public static class Freedom extends IndorShard {{image=ItemSpriteSheet.SHARD_FREEDOM;} @Override protected void apply(Hero h){ Buff.affect(h,Berserk.class).forceShardRage(60); }}
    public static class Power extends IndorShard {{image=ItemSpriteSheet.SHARD_POWER;} @Override protected void apply(Hero h){ Buff.prolong(h,Alpha71.Power.class,60); }}
    public static class WeaponShard extends IndorShard {{image=ItemSpriteSheet.SHARD_WEAPON;} @Override protected void apply(Hero h){ Buff.prolong(h,Alpha71.DoubleDamage.class,6); }}
    public static class Mirror extends IndorShard {{image=ItemSpriteSheet.SHARD_MIRROR;}
        @Override protected void apply(Hero h){
            // Nearest free cells, expanding past the eight adjacent cells as needed.
            Level l=Dungeon.level; ArrayList<Integer> cells=new ArrayList<>();
            for(int p=0;p<l.length();p++) if(l.insideMap(p)&&l.passable[p]&&!l.pit[p]&&Actor.findChar(p)==null&&l.heroFOV[p]) cells.add(p);
            cells.sort(Comparator.comparingInt(p->l.distance(h.pos,p)));
            for(int i=0;i<Math.min(12,cells.size());i++){
                int p=cells.get(i);
                if(i<2){PrismaticImage m=new PrismaticImage();m.duplicate(h,PrismaticGuard.maxHP(h));m.pos=p;GameScene.add(m);ScrollOfTeleportation.appear(m,p);}
                else {MirrorImage m=new MirrorImage();m.duplicate(h);m.pos=p;GameScene.add(m);ScrollOfTeleportation.appear(m,p);}
            }
        }
    }
    public static class Earth extends IndorShard {{image=ItemSpriteSheet.SHARD_EARTH;}
        @Override protected void apply(Hero h){
            Buff.affect(h,Hunger.class).satisfy(Hunger.STARVING*2);
            Level l=Dungeon.level;
            for(int p=0;p<l.length();p++) if(l.distance(h.pos,p)<=2 && (l.map[p]==Terrain.EMPTY||l.map[p]==Terrain.GRASS||l.map[p]==Terrain.EMPTY_DECO||l.map[p]==Terrain.HIGH_GRASS)){
                Level.set(p,Terrain.HIGH_GRASS); GameScene.updateMap(p);
                if(p!=h.pos&&Actor.findChar(p)==null&&Random.Int(3)==0) l.plant((Plant.Seed)Generator.random(Generator.Category.SEED),p);
            }
            Dungeon.observe();
        }
    }
    public static class Sky extends IndorShard {{image=ItemSpriteSheet.SHARD_SKY;}
        @Override protected void apply(Hero h){
            Buff.prolong(h,Bless.class,40); Buff.prolong(h,Light.class,40);
            Buff.prolong(h,HolyWeapon.HolyWepBuff.class,40); Buff.prolong(h,HolyWard.HolyArmBuff.class,40);
            Buff.prolong(h,DivineSense.DivineSenseTracker.class,40); Buff.prolong(h,AuraOfProtection.AuraBuff.class,40);
            Buff.affect(h,Barrier.class).setShield(15);
            Buff.prolong(h,Smite.SmiteTracker.class,40);
            Buff.affect(h,ArtifactRecharge.class).set(40);
            Buff.prolong(h,Recharging.class,40);
        }
    }
}
