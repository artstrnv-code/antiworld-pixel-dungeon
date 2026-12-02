// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.actors.mobs;

import com.shatteredpixel.shatteredpixeldungeon.difficulty.DifficultyAPI;
import com.shatteredpixel.shatteredpixeldungeon.difficulty.HardRules;

import com.shatteredpixel.shatteredpixeldungeon.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.LockedFloor;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.rogue.DeathMark;
import com.shatteredpixel.shatteredpixeldungeon.bosses.BossPhases;
import com.shatteredpixel.shatteredpixeldungeon.bosses.TelegraphedAttack;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.MagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.effects.TargetedCell;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SnowParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.keys.WornKey;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.routes.RouteGame;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.IceGolemSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.BossHealthBar;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;
import java.util.ArrayList;
import java.util.List;

/** Frozen slime boss. Phase transitions are not deaths and never award loot. */
public class IceGolem extends Mob {
    private final BossPhases phases = new BossPhases(75, 25);
    private float shardCooldown = 2, icicleCooldown = 4;
    private int waveCooldown;
    private TelegraphedAttack pending;
    private boolean defeated;
    {
        HP = HT = phases.maxHealth(); EXP = 10; defenseSkill = 8;
        spriteClass = IceGolemSprite.class;
        properties.add(Property.BOSS);
        properties.add(Property.IMMOVABLE);
    }
    public boolean mobilePhase() { return phases.index() == 1; }
    private void applyPhase() {
        baseSpeed = mobilePhase() ? 2f : 1f; // stationary phase blocks movement, not time.
        if (mobilePhase()) properties.remove(Property.IMMOVABLE);
        else properties.add(Property.IMMOVABLE);
        if (sprite instanceof IceGolemSprite) ((IceGolemSprite)sprite).setMobile(mobilePhase());
    }
    @Override protected boolean getCloser(int target) { return mobilePhase() && super.getCloser(target); }
    @Override protected boolean getFurther(int target) { return mobilePhase() && super.getFurther(target); }
    @Override public int damageRoll() { return mobilePhase() ? Random.NormalIntRange(2,5) : Random.NormalIntRange(3,7); }
    @Override public int attackSkill(Char target) { return 12; }
    @Override public int drRoll() { return super.drRoll() + Random.NormalIntRange(2,5); }
    @Override public void notice() { super.notice(); startFight(); }
    private void startFight() {
        if (!BossHealthBar.isAssigned()) {
            BossHealthBar.assignBoss(this);
            BossHealthBar.bleed(mobilePhase());
            Dungeon.level.seal();
            yell(Messages.get(this,"notice"));
        }
    }
    @Override public void damage(int dmg, Object src) {
        if (defeated) return;
        startFight();
        int before = HP;
        boolean wasMobile = mobilePhase();
        super.damage(src instanceof com.shatteredpixel.shatteredpixeldungeon.items.wands.NuclearWand?dmg:com.shatteredpixel.shatteredpixeldungeon.levels.GehennaRules.bossDamage(dmg,DifficultyAPI.hard()&&mobilePhase()?60:30), src);
        // Death Mark may delay the native die() callback; phase 1 still ends immediately.
        if (!mobilePhase() && HP <= 0) changePhase();
        LockedFloor lock = Dungeon.hero.buff(LockedFloor.class);
        if (lock != null && !isImmune(src.getClass()) && !isInvulnerable(src.getClass()))
            lock.addTime(Math.max(0, wasMobile == mobilePhase() ? before-HP : before)*1.5f);
    }
    @Override protected void spend(float time) {
        float before = cooldown();
        super.spend(time);
        advanceCooldowns(Math.max(0, cooldown()-before));
    }
    private void advanceCooldowns(float elapsed) {
        shardCooldown = Math.max(0, shardCooldown-elapsed);
        icicleCooldown = Math.max(0, icicleCooldown-elapsed);
    }
    @Override protected boolean act() {
        if (paralysed > 0) {
            if (pending != null) showWarnings(2f);
            return super.act();
        }
        if (pending != null) {
            resolveAttack(); spend(TICK); return true;
        }
        if (state == HUNTING && Dungeon.hero.isAlive() && Dungeon.hero.invisible <= 0) {
            if(DifficultyAPI.hard()&&mobilePhase()&&--waveCooldown<=0&&Dungeon.level.distance(pos,Dungeon.hero.pos)<=2){
                for(Char ch:new ArrayList<>(Actor.chars()))if(ch!=this&&Dungeon.level.distance(pos,ch.pos)<=2){
                    Ballistica ray=new Ballistica(pos,ch.pos,Ballistica.STOP_SOLID);
                    if(ray.dist>Dungeon.level.distance(pos,ch.pos)){
                        Ballistica push=new Ballistica(ch.pos,ray.collisionPos,Ballistica.STOP_SOLID);
                        com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfBlastWave.throwChar(ch,push,3,false,true,this);
                    }
                }
                sprite.burst(0xA9EFFF,20);waveCooldown=HardRules.CORE_WAVE_INTERVAL;spend(TICK);return true;
            }
            Ballistica line = new Ballistica(pos, Dungeon.hero.pos, Ballistica.STOP_TARGET | Ballistica.STOP_SOLID);
            if (line.collisionPos == Dungeon.hero.pos && pos != Dungeon.hero.pos) {
                if (icicleCooldown <= 0) {
                    warnIcicles(); return true;
                }
                if (!mobilePhase() && shardCooldown <= 0) {
                    List<Integer> path = line.subPath(1, line.dist);
                    if (!path.isEmpty()) {
                        warn(new TelegraphedAttack(TelegraphedAttack.Kind.SHARD, path.stream().mapToInt(i->i).toArray()));
                        shardCooldown = 5; return true;
                    }
                }
            }
        }
        return super.act();
    }
    private void warnIcicles() {
        int target = Dungeon.hero.pos;
        ArrayList<Integer> cells = new ArrayList<>(); cells.add(target);
        ArrayList<Integer> nearby = new ArrayList<>();
        for (int offset : PathFinder.NEIGHBOURS8) {
            int cell = target + offset;
            if (Dungeon.level.insideMap(cell) && !Dungeon.level.solid[cell] && cell != pos) nearby.add(cell);
        }
        int extras = Math.min(mobilePhase() ? 2 : 1, Math.max(0, nearby.size()-1));
        for (int i=0; i<extras; i++) cells.add(nearby.remove(Random.Int(nearby.size())));
        warn(new TelegraphedAttack(TelegraphedAttack.Kind.ICICLES, cells.stream().mapToInt(i->i).toArray()));
        icicleCooldown = mobilePhase() ? (DifficultyAPI.hard()?1:3) : 7;
    }
    private void warn(TelegraphedAttack attack) {
        pending = attack;
        float delay = TelegraphedAttack.warningTime(Dungeon.hero.cooldown());
        showWarnings(delay);
        GLog.w(Messages.get(this,attack.kind == TelegraphedAttack.Kind.SHARD ? "shard_warn" : "icicle_warn"));
        Dungeon.hero.interrupt();
        // Do not shorten warning time with the boss' speed buffs.
        spendConstant(delay); advanceCooldowns(delay);
    }
    private void showWarnings(float delay) {
        if (pending == null) return;
        for (int cell : pending.cells()) if (Dungeon.level.insideMap(cell)) GameScene.targetedCell(cell, delay);
    }
    private void clearWarnings() {
        if (pending != null) synchronized (TargetedCell.cells) {
            for (int cell : pending.cells()) {
                TargetedCell marker = TargetedCell.cells.get(cell);
                if (marker != null) marker.time = Actor.now()-1;
            }
        }
        pending = null;
    }
    private void resolveAttack() {
        TelegraphedAttack attack = pending;
        clearWarnings();
        if (attack.kind == TelegraphedAttack.Kind.SHARD) {
            // Frozen trajectory; newly closed doors and intervening characters stop the shard.
            int impact = pos;
            for (int cell : attack.cells()) {
                if (!Dungeon.level.insideMap(cell) || Dungeon.level.solid[cell]) break;
                impact = cell;
                if (Dungeon.level.heroFOV[cell]) CellEmitter.center(cell).burst(SnowParticle.FACTORY, 3);
                Char ch = Actor.findChar(cell);
                if (ch != null && ch != this) { hitTarget(ch, Random.NormalIntRange(4,8), new IceShard()); break; }
            }
            if (impact != pos && sprite != null && sprite.parent != null && Dungeon.level.heroFOV[pos])
                MagicMissile.boltFromChar(sprite.parent, MagicMissile.FROST, sprite, impact, null);
        } else {
            for (int cell : attack.cells()) {
                if (!Dungeon.level.insideMap(cell) || Dungeon.level.solid[cell]) continue;
                if (Dungeon.level.heroFOV[cell]) CellEmitter.center(cell).burst(SnowParticle.FACTORY, 12);
                Char ch = Actor.findChar(cell);
                if (ch != null && ch != this) hitTarget(ch, Random.NormalIntRange(3,6), new Icicle());
            }
        }
    }
    private void hitTarget(Char ch, int damage, Object source) {
        if (ch == Dungeon.hero) {
            Statistics.qualifiedForBossChallengeBadge = false;
            Statistics.bossScores[0] -= 100;
        }
        ch.damage(damage, source);
        if (ch == Dungeon.hero && !ch.isAlive()) Dungeon.fail(this);
    }
    public static class IceShard {}
    public static class Icicle {}
    private boolean changePhase() {
        if (!phases.advance()) return false;
        clearWarnings(); HP = HT = DifficultyAPI.hard()?HardRules.CORE_HP:phases.maxHealth();
        DeathMark.DeathMarkTracker mark = buff(DeathMark.DeathMarkTracker.class);
        if (mark != null) mark.detachOnDeath();
        applyPhase(); shardCooldown = 0; icicleCooldown = 1;
        BossHealthBar.assignBoss(this, true); BossHealthBar.bleed(true);
        if (sprite != null) sprite.burst(0xA9EFFF, 12);
        yell(Messages.get(this,"phase_two"));
        return true;
    }
    @Override public void die(Object cause) {
        if (defeated || changePhase()) return;
        defeated = true; clearWarnings();
        super.die(cause);
        Dungeon.level.unseal(); GameScene.bossSlain();
        Dungeon.level.drop(new WornKey(Dungeon.depth),pos).sprite.drop();
        Dungeon.level.drop(new com.shatteredpixel.shatteredpixeldungeon.items.quest.IceShards().quantity(3),pos).sprite.drop();
        Badges.validateBossSlain(); RouteGame.bossDefeated("ice_golem");
        if (Statistics.qualifiedForBossChallengeBadge) Badges.validateBossChallengeCompleted();
        Statistics.bossScores[0] += 1000;
        yell(Messages.get(this,"defeated"));
    }
    @Override public void updateSpriteState() { super.updateSpriteState(); applyPhase(); }
    @Override public void storeInBundle(Bundle b) {
        super.storeInBundle(b); b.put("phase", phases.index()); b.put("hard_wave_cd",waveCooldown);
        b.put("shard_cd", shardCooldown); b.put("icicle_cd", icicleCooldown);
        if (pending != null) { b.put("attack_kind", pending.kind.name()); b.put("attack_cells",pending.cells()); }
    }
    @Override public void restoreFromBundle(Bundle b) {
        super.restoreFromBundle(b); phases.restore(b.getInt("phase")); applyPhase(); waveCooldown=b.getInt("hard_wave_cd");
        shardCooldown=b.getFloat("shard_cd"); icicleCooldown=b.getFloat("icicle_cd");
        if (b.contains("attack_kind")) pending = new TelegraphedAttack(TelegraphedAttack.Kind.valueOf(b.getString("attack_kind")),b.getIntArray("attack_cells"));
        if (state != SLEEPING) { BossHealthBar.assignBoss(this); BossHealthBar.bleed(mobilePhase()); }
    }
}
