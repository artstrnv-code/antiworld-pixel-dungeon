// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.actors.mobs;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.difficulty.DifficultyAPI;
import com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.levels.ShadowRules;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ShadowSprites;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Random;

/** Shadow variants extend native classes to retain loot, bestiary and spawn rules. */
public final class ShadowMobs {
    private ShadowMobs() {}
    public static Mob variant(Mob mob) {
        if (mob.getClass() == Succubus.class) return new Incubus();
        if (mob instanceof Scorpio) return new ShadowScorpio();
        if (mob.getClass() == RipperDemon.class) return new Ripper();
        return mob;
    }

    public static class Incubus extends Succubus {
        {
            spriteClass = ShadowSprites.Incubus.class;
            HP = HT = ShadowRules.INCUBUS_HP;
            defenseSkill = 15;
            HUNTING = new SupportHunting();
            WANDERING = new SupportWandering();
        }
        @Override public int damageRoll() { return 0; }
        @Override protected boolean canAttack(Char target) { return false; }
        @Override public boolean attack(Char target, float dmgMulti, float dmgBonus, float accMulti) { return false; }
        @Override protected boolean doAttack(Char target) { spend(TICK); return true; }

        // The normal Mob turn updates FOV, handles fear/paralysis, and selects an AI state.
        // Only then do we choose another living, wounded unit of the same faction.
        private boolean healAlly() {
            Mob best = null;
            int bestDistance = Integer.MAX_VALUE;
            for (Mob ally : Dungeon.level.mobs) {
                if (ally == this || !ally.isAlive() || ally.alignment != alignment
                        || ally.HP <= 0 || ally.HP >= ally.HT) continue;
                int distance = Dungeon.level.distance(pos, ally.pos);
                if (distance > ShadowRules.HEAL_RANGE) continue;
                boolean visible = fieldOfView != null && ally.pos >= 0 && ally.pos < fieldOfView.length && fieldOfView[ally.pos]
                        && new Ballistica(pos, ally.pos, Ballistica.MAGIC_BOLT).collisionPos == ally.pos;
                if (!ShadowRules.canHeal(ally == this, ally.isAlive(), alignment == ally.alignment,
                        visible, distance, ally.HP, ally.HT)) continue;
                if (distance < bestDistance || (distance == bestDistance && best != null && ally.id() < best.id())) {
                    best = ally;
                    bestDistance = distance;
                }
            }
            if (best == null) return false;
            int restored = ShadowRules.healAmount(best.HP, best.HT);
            best.HP += restored;
            if (sprite instanceof ShadowSprites.Incubus && sprite.visible)
                ((ShadowSprites.Incubus) sprite).castAt(best.pos);
            if (best.sprite != null && best.sprite.visible) {
                best.sprite.showStatusWithIcon(CharSprite.POSITIVE, Integer.toString(restored), FloatingText.HEALING);
                best.sprite.centerEmitter().burst(Speck.factory(Speck.HEALING), 4);
            }
            spend(TICK);
            return true;
        }
        private class SupportHunting extends Hunting {
            @Override public boolean act(boolean enemyInFOV, boolean justAlerted) {
                return healAlly() || super.act(enemyInFOV, justAlerted);
            }
        }
        private class SupportWandering extends Wandering {
            @Override public boolean act(boolean enemyInFOV, boolean justAlerted) {
                return healAlly() || super.act(enemyInFOV, justAlerted);
            }
        }
    }

    public static class ShadowScorpio extends Scorpio {
        { spriteClass = ShadowSprites.Scorpio.class; }
        @Override public int damageRoll() { return Random.NormalIntRange(ShadowRules.BOLT_MIN, ShadowRules.BOLT_MAX); }
        @Override protected boolean canAttack(Char target) {
            return !Dungeon.level.adjacent(pos, target.pos)
                    && new Ballistica(pos, target.pos, Ballistica.MAGIC_BOLT).collisionPos == target.pos;
        }
        @Override protected boolean doAttack(Char target) {
            if (sprite != null && target.sprite != null && (sprite.visible || target.sprite.visible)) {
                sprite.attack(target.pos);
                return false;
            }
            fire(target);
            return true;
        }
        @Override public void onAttackComplete() { fire(enemy); next(); }
        private void fire(Char target) {
            spend(attackDelay());
            Invisibility.dispel(this);
            attack(target);
        }
        // Route forced/direct attacks through the same magic path as animated shots.
        // No inherited Scorpio.attackProc, and thus no Cripple on any shot.
        @Override public boolean attack(Char target, float dmgMulti, float dmgBonus, float accMulti) {
            if (target == null || !target.isAlive()) return false;
            if (hit(this, target, accMulti, true)) {
                if (target == Dungeon.hero && Random.Int(2) == 0) {
                    // Exactly the native warlock's degrading curse, not Cripple.
                    Buff.prolong(target, Degrade.class, Degrade.DURATION);
                    Sample.INSTANCE.play(Assets.Sounds.DEGRADE);
                }
                int damage = Math.max(0, Math.round((damageRoll() * dmgMulti + dmgBonus) * AscensionChallenge.statModifier(this)));
                target.damage(Math.round(damage * DifficultyAPI.factor(this)), new Warlock.DarkBolt());
                if (target == Dungeon.hero && !target.isAlive()) {
                    Badges.validateDeathFromEnemyMagic();
                    Dungeon.fail(this);
                    GLog.n(Messages.get(this, "bolt_kill"));
                }
                return true;
            } else if (target.sprite != null) {
                target.sprite.showStatus(CharSprite.NEUTRAL, target.defenseVerb());
            }
            return false;
        }
    }

    public static class Ripper extends RipperDemon {
        { spriteClass = ShadowSprites.Ripper.class; }
        @Override protected void afterLeap() {
            if (isAlive()) {
                Buff.prolong(this, Invisibility.class, ShadowRules.LEAP_STEALTH);
                // Native leap finishes without spending a landing turn. Give the
                // shadow one turn before its next action so stealth is observable.
                spend(TICK);
            }
        }
    }
    public static class Spawner extends DemonSpawner {
        { spriteClass = ShadowSprites.Spawner.class; }
        @Override protected RipperDemon createSpawn() { return new Ripper(); }
    }
}
