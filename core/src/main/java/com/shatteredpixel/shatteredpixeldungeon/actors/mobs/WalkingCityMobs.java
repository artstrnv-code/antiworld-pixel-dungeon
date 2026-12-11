package com.shatteredpixel.shatteredpixeldungeon.actors.mobs;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.WalkingCitySprite;
import java.util.ArrayList;

/** Reuses native inhabitant combat AI; only death behavior and appearance differ. */
public final class WalkingCityMobs {
    private WalkingCityMobs(){}
    private static void release(Mob mob,int cell){
        // The house releases exactly one inhabitant, not an automatically paired ghoul.
        if(mob instanceof Ghoul)((Ghoul)mob).partnerID=-2;
        if(Dungeon.level.passable[cell]&&Actor.findChar(cell)==null){mob.pos=cell;GameScene.add(mob,1);}
        else for(int p:com.watabou.utils.PathFinder.NEIGHBOURS8){int n=cell+p;if(Dungeon.level.insideMap(n)&&Dungeon.level.passable[n]&&Actor.findChar(n)==null){mob.pos=n;GameScene.add(mob,1);return;}}
    }
    // Provisional test balance: adjacent cells, 8 direct damage or 3 turns of chill.
    // Snapshot victims so chain deaths do not invalidate iteration.
    private static void burst(int cell,int kind,Object cause){
        for(Char ch:new ArrayList<>(Actor.chars())){
            if(!ch.isAlive()||!Dungeon.level.adjacent(cell,ch.pos))continue;
            if(ch.sprite!=null&&ch.sprite.visible){
                if(kind==0)ch.sprite.centerEmitter().burst(com.shatteredpixel.shatteredpixeldungeon.effects.particles.ShadowParticle.CURSE,6);
                else if(kind==3)ch.sprite.centerEmitter().burst(com.shatteredpixel.shatteredpixeldungeon.effects.particles.SparkParticle.FACTORY,6);
            }
            if(kind==1)Buff.affect(ch,Burning.class).reignite(ch);
            else if(kind==2)Buff.prolong(ch,Chill.class,3f);
            else ch.damage(8,cause);
        }
    }
    public static class Gnome extends Ghoul {
        {spriteClass=WalkingCitySprite.Gnome.class;}
        private boolean released;
        @Override protected boolean canLifeLink(){return false;}
        @Override public void die(Object cause){if(released)return;released=true;int p=pos;super.die(cause);release(new Ghoul(),p);}
    }
    public static class Mage extends Warlock {
        {spriteClass=WalkingCitySprite.Mage.class;}
        private boolean released;
        @Override public void die(Object cause){if(released)return;released=true;int p=pos;super.die(cause);burst(p,0,new Warlock.DarkBolt());}
    }
    public static class Fire extends Elemental.FireElemental {
        {spriteClass=WalkingCitySprite.Fire.class;}
        private boolean released;
        @Override public void die(Object cause){if(released)return;released=true;int p=pos;super.die(cause);burst(p,1,this);}
    }
    public static class Frost extends Elemental.FrostElemental {
        {spriteClass=WalkingCitySprite.Frost.class;}
        private boolean released;
        @Override public void die(Object cause){if(released)return;released=true;int p=pos;super.die(cause);burst(p,2,this);}
    }
    public static class Shock extends Elemental.ShockElemental {
        {spriteClass=WalkingCitySprite.Shock.class;}
        private boolean released;
        @Override public void die(Object cause){if(released)return;released=true;int p=pos;super.die(cause);burst(p,3,new com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Shocking());}
    }
    public static class MonkHouse extends Monk {
        {spriteClass=WalkingCitySprite.Monk.class;}
        private boolean released;
        @Override public void die(Object cause){if(released)return;released=true;int p=pos;super.die(cause);release(new Monk(),p);}
    }
}
