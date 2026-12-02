// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.actors.mobs;
import com.shatteredpixel.shatteredpixeldungeon.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.*;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MirrorSprites;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.utils.Random;
/** Endgame enemies; native theft/life link retained. */
public final class MirrorMobs {
    private MirrorMobs(){}
    public static Mob random(){switch(Random.Int(5)){case 0:return new Serpent();case 1:return new Robber();case 2:return new Sorcerer();case 3:return new Revenant();default:return new Gaze();}}
    public static class Serpent extends Snake {{spriteClass=MirrorSprites.Snake.class;HP=HT=75;defenseSkill=450;EXP=12;maxLvl=30;}
        @Override public int damageRoll(){return Random.NormalIntRange(20,32);}@Override public int attackSkill(Char c){return 36;}
        @Override public boolean surprisedBy(Char c,boolean attack){return false;}}
    public static class Robber extends Thief {{spriteClass=MirrorSprites.Thief.class;HP=HT=135;defenseSkill=32;EXP=13;maxLvl=30;baseSpeed=1.6f;}
        @Override public int damageRoll(){return Random.NormalIntRange(18,28);}@Override public int attackSkill(Char c){return 34;}}
    public static class Sorcerer extends Warlock {{spriteClass=MirrorSprites.Warlock.class;HP=HT=105;defenseSkill=28;EXP=15;maxLvl=30;}
        @Override protected boolean doAttack(Char e){if(Dungeon.level.adjacent(pos,e.pos))return super.doAttack(e);spend(1f);if(sprite!=null&&sprite.visible){sprite.zap(e.pos,()->{curse(e);next();});return false;}curse(e);return true;}
        private void curse(Char e){if(e==null||!e.isAlive())return;Ballistica b=new Ballistica(pos,e.pos,Ballistica.MAGIC_BOLT);Wand origin=new WandOfMagicMissile();CursedWand.CursedEffect effect;
            switch(Random.Int(7)){case 0:effect=new CursedWand.BurnAndFreeze();break;case 1:effect=new CursedWand.RandomGas();break;case 2:effect=new CursedWand.RandomAreaEffect();break;case 3:effect=new CursedWand.RandomPlant();break;case 4:effect=new CursedWand.Explosion();break;case 5:effect=new CursedWand.LightningBolt();break;default:effect=new CursedWand.CurseEquipment();}
            if(effect.valid(origin,this,b,false))effect.effect(origin,this,b,false);else e.damage(20,new Warlock.DarkBolt());if(e==Dungeon.hero&&!e.isAlive())Dungeon.fail(this);}
    }
    public static class Revenant extends Ghoul {{spriteClass=MirrorSprites.Ghoul.class;HP=HT=150;defenseSkill=27;EXP=14;maxLvl=30;}
        @Override public int damageRoll(){return Random.NormalIntRange(26,42);}@Override public int attackSkill(Char c){return 36;}}
    public static class Gaze extends Mob {{spriteClass=MirrorSprites.Eye.class;HP=HT=120;defenseSkill=29;EXP=16;maxLvl=30;flying=true;properties.add(Property.DEMONIC);}
        private int charge=-1;
        @Override public int damageRoll(){return Random.NormalIntRange(28,42);}@Override public int attackSkill(Char c){return 38;}
        @Override protected boolean canAttack(Char e){Ballistica b=new Ballistica(pos,e.pos,Ballistica.STOP_SOLID);return b.dist>0&&b.subPath(1,b.dist).contains(e.pos);}
        @Override protected boolean doAttack(Char e){if(Dungeon.level.adjacent(pos,e.pos))return super.doAttack(e);charge=e.pos;GameScene.targetedCell(charge,1f);if(sprite instanceof MirrorSprites.Eye)((MirrorSprites.Eye)sprite).chargeArt();spend(1f);return true;}
        @Override protected boolean act(){if(charge>=0){int p=charge;charge=-1;Ballistica b=new Ballistica(pos,p,Ballistica.STOP_SOLID);if(sprite!=null&&sprite.visible&&sprite.parent!=null){sprite.parent.add(new com.shatteredpixel.shatteredpixeldungeon.effects.Beam.DeathRay(sprite.center(),com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap.raisedTileCenterToWorld(b.collisionPos)));sprite.zap(p,()->sprite.idle());}for(int c:b.subPath(1,b.dist)){Char ch=com.shatteredpixel.shatteredpixeldungeon.actors.Actor.findChar(c);if(ch!=null&&ch.alignment!=alignment){ch.damage(Math.round(Random.NormalIntRange(45,65)*com.shatteredpixel.shatteredpixeldungeon.difficulty.DifficultyAPI.factor(this)),new Eye.DeathGaze());if(ch==Dungeon.hero&&!ch.isAlive())Dungeon.fail(this);}}spend(1f);return true;}return super.act();}
        @Override public void storeInBundle(com.watabou.utils.Bundle b){super.storeInBundle(b);b.put("charge",charge);}
        @Override public void restoreFromBundle(com.watabou.utils.Bundle b){super.restoreFromBundle(b);charge=b.contains("charge")?b.getInt("charge"):-1;}
    }
    public static class Ghost extends Mob {{spriteClass=MirrorSprites.Ghost.class;HP=HT=110;defenseSkill=25;EXP=0;maxLvl=30;properties.add(Property.BOSS_MINION);}
        @Override public int damageRoll(){return Random.NormalIntRange(27,43);}@Override public int attackSkill(Char c){return 35;}}
    public static class Bee extends Mob {{spriteClass=MirrorSprites.Bee.class;HP=HT=42;defenseSkill=28;EXP=0;maxLvl=30;flying=true;baseSpeed=1.5f;properties.add(Property.BOSS_MINION);}
        @Override public int damageRoll(){return Random.NormalIntRange(18,28);}@Override public int attackSkill(Char c){return 34;}
        @Override public int attackProc(Char c,int dmg){Buff.affect(c,Poison.class).set(6f);return super.attackProc(c,dmg);}}
}
