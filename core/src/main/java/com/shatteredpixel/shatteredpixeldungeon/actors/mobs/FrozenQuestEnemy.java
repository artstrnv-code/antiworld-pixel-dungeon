// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.actors.mobs;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Ghost;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SnowParticle;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.TargetedCell;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.*;
/** Reusable one-turn telegraph for quest enemies. Saved cells never track a moving hero. */
public abstract class FrozenQuestEnemy extends Mob {
    {properties.add(Property.MINIBOSS);EXP=5;maxLvl=12;defenseSkill=5;state=WANDERING;}
    protected int[] warned=new int[0];protected int cooldown=0;
    public boolean questTarget=false;
    protected boolean seesHero(){return state==HUNTING&&Dungeon.hero.isAlive()&&Dungeon.hero.invisible<=0&&new Ballistica(pos,Dungeon.hero.pos,Ballistica.STOP_TARGET|Ballistica.STOP_SOLID).collisionPos==Dungeon.hero.pos;}
    protected boolean warn(int[] cells){warned=cells;float delay=com.shatteredpixel.shatteredpixeldungeon.bosses.TelegraphedAttack.warningTime(Dungeon.hero.cooldown());if(this instanceof SteelCrab)delay+=2f;for(int p:cells)GameScene.targetedCell(p,delay);Dungeon.hero.interrupt();spendConstant(delay);return true;}
    protected boolean resolve(int min,int max){
        if(warned.length==0)return false;
        for(int p:warned){if(!Dungeon.level.insideMap(p)||Dungeon.level.solid[p])continue;
            if(Dungeon.level.heroFOV[p]){
                CellEmitter.center(p).burst(SnowParticle.FACTORY,8);
                if(this instanceof FrozenRat){
                    com.watabou.noosa.MovieClip fx=new com.watabou.noosa.MovieClip("sprites/icicle_fx.png");
                    com.watabou.noosa.TextureFilm film=new com.watabou.noosa.TextureFilm(fx.texture,16,16);
                    com.watabou.utils.PointF xy=com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap.tileToWorld(p);
                    fx.x=xy.x;fx.y=xy.y;fx.listener=a->fx.killAndErase();
                    fx.play(new com.watabou.noosa.MovieClip.Animation(12,false).frames(film,0,1,2));
                    GameScene.effect(fx);
                }
            }
            Char ch=Actor.findChar(p);if(ch!=null&&ch!=this){ch.damage(Random.NormalIntRange(min,max),this);if(ch==Dungeon.hero&&!ch.isAlive())Dungeon.fail(this);}}
        warned=new int[0];cooldown=4;spend(TICK);return true;
    }
    @Override public int attackSkill(Char enemy){return 14;}
    @Override public void die(Object cause){super.die(cause);if(questTarget)Ghost.Quest.process();}
    @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("warned",warned);b.put("cooldown",cooldown);b.put("quest_target",questTarget);}
    @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);warned=b.contains("warned")?b.getIntArray("warned"):new int[0];cooldown=b.getInt("cooldown");questTarget=b.getBoolean("quest_target");}
}
