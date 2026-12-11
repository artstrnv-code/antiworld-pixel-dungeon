package com.shatteredpixel.shatteredpixeldungeon.actors.mobs;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.BonusBuffs;
import com.shatteredpixel.shatteredpixeldungeon.content.*;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHealing;
import com.shatteredpixel.shatteredpixeldungeon.levels.*;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.AncientSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.BossHealthBar;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.routes.RouteGame;
import com.watabou.utils.*;
import java.util.ArrayList;
/** Region enemies. Stats below are first-pass balance for a post-Tengu hero. */
public final class AncientMobs {
    private AncientMobs(){}
    public static class FloorRat extends HardMobs.Base {{spriteClass=AncientSprite.FloorRat.class;stats(65,12,24,19,12,4,6,17);}}
    public static class CeilingRat extends FloorRat {{spriteClass=AncientSprite.CeilingRat.class;}}
    public static class FloorSlime extends HardMobs.Base {
        {spriteClass=AncientSprite.FloorSlime.class;stats(54,8,16,18,10,4,7,17);}
        @Override public void die(Object cause){int at=pos;super.die(cause);Level l=Dungeon.level;ArrayList<Integer> list=CeilingAPI.cells(l,at,2);Random.shuffle(list);for(int i=0;i<Math.min(2,list.size());i++)CeilingAPI.summon(l,new Slime(),list.get(i));}
    }
    public static class CeilingSlime extends FloorSlime {{spriteClass=AncientSprite.CeilingSlime.class;}}
    public static class InvertedFly extends Swarm {
        {spriteClass=AncientSprite.InvertedFly.class;HP=HT=60;maxLvl=17;}
        @Override public int damageRoll(){return Random.NormalIntRange(2,6);}
        @Override public int attackSkill(Char ch){return 13;}
        @Override protected Swarm newClone(){return new InvertedFly();}
        @Override public float lootChance(){return 0;}
        @Override public void rollToDropLoot(){super.rollToDropLoot();ReverseGravityAPI.lift(new PotionOfHealing());}
    }
    public static class SleepingVampire extends HardMobs.Base {
        private int phase,clock; private int[] pending=new int[0];
        {spriteClass=AncientSprite.Vampire.class;stats(300,13,23,23,15,5,25,20);state=PASSIVE;flying=true;properties.add(Property.BOSS);properties.add(Property.UNDEAD);}
        public int phase(){return phase;}
        private void wake(){if(phase==0){phase=1;state=HUNTING;Dungeon.level.seal();BossHealthBar.assignBoss(this);}}
        @Override public int attackProc(Char ch,int damage){int hit=super.attackProc(ch,damage);HP=Math.min(HT,HP+Math.max(0,hit)/2);return hit;}
        @Override public void damage(int damage,Object src){if(phase==0)wake();if(src instanceof BonusBuffs.CausticSlime)damage*=4;if(phase==1&&HP-damage<=HT/2){damage=Math.max(0,HP-HT/2);}super.damage(damage,src);if(isAlive()&&phase==1&&HP<=HT/2){phase=2;flying=false;}}
        @Override protected boolean act(){
            Level l=Dungeon.level;
            if(phase==0){if(l.distance(pos,Dungeon.hero.pos)<=8)wake();spend(TICK);return true;}
            if(l.map[pos]==Terrain.ANCIENT_SLUDGE){damage(2,new BonusBuffs.CausticSlime());if(!isAlive())return true;}
            if(paralysed>0)return super.act();
            if(pending.length>0){HP=Math.min(HT,HP+TelegraphedAttackAPI.hit(pending,this,Random.NormalIntRange(17,27))/2);pending=new int[0];spend(TICK);return true;}
            if(seesHero()){
                clock++;
                if(phase==2&&clock%4==0){pending=TelegraphedAttackAPI.slash(l,pos,Dungeon.hero.pos,8);if(pending.length>0){TelegraphedAttackAPI.warn(pending);spend(TICK);return true;}}
                if(clock%6==0){ArrayList<Integer> cells=CeilingAPI.cells(l,pos,3);Random.shuffle(cells);for(int i=0;i<Math.min(2,cells.size());i++){Bat bat=new Bat();bat.EXP=0;bat.maxLvl=0;CeilingAPI.summon(l,bat,cells.get(i));}spend(TICK);return true;}
                if(clock%3==0&&!rooted&&l.distance(pos,Dungeon.hero.pos)>2){Ballistica ray=new Ballistica(pos,Dungeon.hero.pos,Ballistica.PROJECTILE);int dest=pos;for(int c:ray.path){if(c==pos)continue;if(l.distance(pos,c)>5||!CeilingAPI.free(l,c))break;dest=c;}if(dest!=pos){move(dest,false);sprite.place(pos);if(l.distance(pos,Dungeon.hero.pos)==1)attack(Dungeon.hero);spend(TICK);return true;}}
            }
            return super.act();
        }
        @Override public void die(Object cause){super.die(cause);Dungeon.level.unseal();RouteGame.bossDefeated(AncientContent.BOSS);GameScene.bossSlain();}
        @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("ancient_phase",phase);b.put("ancient_clock",clock);b.put("ancient_slash",pending);}
        @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);phase=b.getInt("ancient_phase");clock=b.getInt("ancient_clock");pending=b.contains("ancient_slash")?b.getIntArray("ancient_slash"):new int[0];flying=phase<2;if(phase>0)BossHealthBar.assignBoss(this);}
    }
}
