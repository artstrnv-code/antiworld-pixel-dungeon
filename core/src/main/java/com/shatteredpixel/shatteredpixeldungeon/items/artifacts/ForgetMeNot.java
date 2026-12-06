// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.items.artifacts;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Ghost;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.*;
import com.shatteredpixel.shatteredpixeldungeon.sprites.*;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Random;
/** Same equipment and upgrade infrastructure as the rose, but with a tethered stationary ally. */
public class ForgetMeNot extends DriedRose {
    public static final int CHAIN_RANGE=com.shatteredpixel.shatteredpixeldungeon.levels.FrozenRules.CHAIN_RANGE;
    {image=ItemSpriteSheet.FORGET_ME_NOT;}
    public static boolean chainClear(int from,int to){return Dungeon.level!=null&&Dungeon.level.insideMap(to)&&com.shatteredpixel.shatteredpixeldungeon.levels.FrozenRules.chainLengthAllowed(Dungeon.level.distance(from,to))&&new Ballistica(from,to,Ballistica.STOP_TARGET|Ballistica.STOP_SOLID).collisionPos==to;}
    @Override public int image(){return ghostID>0?ItemSpriteSheet.FORGET_ME_NOT_ACTIVE:charge==chargeCap?ItemSpriteSheet.FORGET_ME_NOT_CHARGED:ItemSpriteSheet.FORGET_ME_NOT;}
    @Override public String defaultAction(){return ghostID>0?AC_DIRECT:AC_SUMMON;}
    @Override public void execute(Hero hero,String action){
        if(!AC_SUMMON.equals(action)&&!AC_DIRECT.equals(action)){super.execute(hero,action);return;}
        if(ghost==null&&ghostID!=0)findGhost();
        if(ghost!=null&&ghost.isAlive()){if(ghost instanceof ChainSkeleton)((ChainSkeleton)ghost).recall();else ghost.die(null);ghost=null;ghostID=0;updateQuickslot();hero.spendAndNext(1f);return;}
        if(!Ghost.Quest.completed()||!isEquipped(hero)||charge!=chargeCap||curseDisablesEffect()||hero.buff(MagicImmune.class)!=null){GLog.i(Messages.get(this,"unavailable"));return;}
        GameScene.selectCell(new CellSelector.Listener(){
            @Override public String prompt(){return Messages.get(ForgetMeNot.class,"select");}
            @Override public void onSelect(Integer cell){
                if(cell==null)return;
                if(!chainClear(hero.pos,cell)||!Dungeon.level.heroFOV[cell]||!Dungeon.level.passable[cell]||Dungeon.level.pit[cell]||Actor.findChar(cell)!=null){GLog.w(Messages.get(ForgetMeNot.class,"invalid"));return;}
                ghost=new ChainSkeleton(ForgetMeNot.this);ghost.pos=cell;ghostID=ghost.id();GameScene.add(ghost,1f);Dungeon.level.occupyCell(ghost);
                if(ghost.sprite instanceof ForgetMeNotSkeletonSprite)((ForgetMeNotSkeletonSprite)ghost.sprite).special("summon");
                charge=0;partialCharge=0;hero.spend(1f);hero.busy();hero.sprite.operate(hero.pos);Invisibility.dispel(hero);Talent.onArtifactUsed(hero);updateQuickslot();
            }
        });
    }
    @Override public int ghostStrength(){return super.ghostStrength()+3;}
    public static class Petal extends DriedRose.Petal {{image=ItemSpriteSheet.FORGET_ME_NOT_PETAL;}}
    public static class ChainSkeleton extends GhostHero {
        {spriteClass=ForgetMeNotSkeletonSprite.class;properties.add(Property.IMMOVABLE);flying=false;}
        public ChainSkeleton(){super();}
        public ChainSkeleton(ForgetMeNot rose){super(rose);HP=HT;}
        @Override protected void updateRose(){super.updateRose();if(rose!=null)HT+=20;}
        @Override protected boolean getCloser(int target){return false;}
        @Override protected boolean getFurther(int target){return false;}
        @Override public int damageRoll(){return super.damageRoll()+Random.NormalIntRange(5,10);}
        @Override public int attackSkill(Char target){return super.attackSkill(target)+4;}
        public void recall(){if(sprite instanceof ForgetMeNotSkeletonSprite)((ForgetMeNotSkeletonSprite)sprite).prepareRecall();die(null);}
        @Override protected boolean act(){if(Dungeon.hero==null||!chainClear(Dungeon.hero.pos,pos)||Dungeon.hero.belongings.getItem(ForgetMeNot.class)==null||!Dungeon.hero.belongings.getItem(ForgetMeNot.class).isEquipped(Dungeon.hero)){recall();return true;}return super.act();}
        @Override public boolean interact(Char c){return true;}
        @Override public void sayDefeated(){}
        @Override public void sayAppeared(){}
        @Override public void sayBoss(){}
        @Override public void sayHeroKilled(){}
        @Override public void sayAnhk(){}
    }
}
