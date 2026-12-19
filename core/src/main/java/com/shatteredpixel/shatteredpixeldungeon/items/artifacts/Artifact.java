/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>
 */

package com.shatteredpixel.shatteredpixeldungeon.items.artifacts;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.difficulty.DifficultyAPI;
import com.shatteredpixel.shatteredpixeldungeon.difficulty.RagnarokUpgradeRules;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blindness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MagicImmune;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.spells.GuidingLight;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.KindofMisc;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfEnergy;
import com.shatteredpixel.shatteredpixeldungeon.levels.VaultLevel;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

public class Artifact extends KindofMisc {

	protected Buff passiveBuff;
	protected Buff activeBuff;

	//level is used internally to track upgrades to artifacts, size/logic varies per artifact.
	//already inherited from item superclass
	//exp is used to count progress towards levels for some artifacts
	protected int exp = 0;
	//levelCap is the artifact's maximum level
	protected int levelCap = 0;

	//the current artifact charge
	protected int charge = 0;
	//the build towards next charge, usually rolls over at 1.
	//better to keep charge as an int and use a separate float than casting.
	protected float partialCharge = 0;
	//the maximum charge, varies per artifact, not all artifacts use this.
	protected int chargeCap = 0;

	//used by some artifacts to keep track of duration of effects or cooldowns to use.
	protected int cooldown = 0;

    /** Virtual upgrade never changes the serialized item level or upgrade cap. */
    public int effectiveLevel(){
        long value = (long)level()+com.shatteredpixel.shatteredpixeldungeon.actors.hero.TaintedMageAPI.virtualLevel(this)+com.shatteredpixel.shatteredpixeldungeon.actors.hero.HereticAPI.levelBonus(this);
        return (int)Math.max(Integer.MIN_VALUE, Math.min(Integer.MAX_VALUE, value));
    }
    protected void gainNativeCharge(){charge++;ArtifactAPI.crossCharge(this);}
    public boolean apdFullyCharged(){return chargeCap>0&&charge>=chargeCap;}
    public boolean curseDisablesEffect(){return cursed && !com.shatteredpixel.shatteredpixeldungeon.actors.hero.HereticAPI.isHeretic(Dungeon.hero);}
    public boolean canReceiveJewelerCharge(){return !curseDisablesEffect()&&(this instanceof AlchemistsToolkit || chargeCap>0&&charge<chargeCap);}
    public void receiveJewelerCharge(float amount){
        if(!canReceiveJewelerCharge())return;
        partialCharge+=amount;
        while(partialCharge>=1&&(chargeCap==0||charge<chargeCap)){partialCharge-=1;charge++;}
        if(chargeCap>0&&charge>=chargeCap)partialCharge=0;
        updateQuickslot();
    }

	@Override
	public boolean doEquip( final Hero hero ) {
        if(com.shatteredpixel.shatteredpixeldungeon.actors.hero.MechanicalHunterAPI.robot(hero))return false;

        if(com.shatteredpixel.shatteredpixeldungeon.actors.hero.TaintedMageAPI.isMage(hero)){
            for(Artifact a:com.shatteredpixel.shatteredpixeldungeon.actors.hero.TaintedMageAPI.artifacts(hero))if(a!=this&&a.getClass()==getClass()){
                GLog.w(Messages.get(Artifact.class,"cannot_wear_two"));return false;
            }
        }
		if ((hero.belongings.artifact != null && hero.belongings.artifact.getClass() == this.getClass())
				|| (hero.belongings.misc != null && hero.belongings.misc.getClass() == this.getClass())){

			GLog.w( Messages.get(Artifact.class, "cannot_wear_two") );
			return false;

		} else {

			//standard artifacts cannot be used inside the vault, mainly to prevent exploits with temp vault inventory
			if (Dungeon.level instanceof VaultLevel && !unique){
				GLog.w( Messages.get(Artifact.class, "cannot_wear_vault") );
				return false;
			}

			if (super.doEquip( hero )){

				identify();
				return true;

			} else {

				return false;

			}

		}

	}

	public void activate( Char ch ) {
		if (passiveBuff != null){
			if (passiveBuff.target != null) passiveBuff.detach();
			passiveBuff = null;
		}
		passiveBuff = passiveBuff();
		passiveBuff.attachTo(ch);
	}

	@Override
	public boolean doUnequip( Hero hero, boolean collect, boolean single ) {
		if (super.doUnequip( hero, collect, single )) {

			if (passiveBuff != null) {
				if (passiveBuff.target != null) passiveBuff.detach();
				passiveBuff = null;
			}

			return true;

		} else {

			return false;

		}
	}

	@Override
	public boolean isUpgradable() {
        return DifficultyAPI.ragnarok() && levelCap > 0 && canGainLevel();
    }

    /** Keep the original cap for display/appearance tiers, not as a Ragnarok progression limit. */
    public final boolean canGainLevel() {
        return RagnarokUpgradeRules.canAdvance(level(), levelCap, DifficultyAPI.ragnarok());
    }

    protected final int remainingLevels() {
        return RagnarokUpgradeRules.remaining(level(), levelCap, DifficultyAPI.ragnarok());
    }

    /** Rebuild level-dependent state after direct level assignment (Inguz, restore, transmutation). */
    protected void refreshRagnarokLevel() {}

    @Override
    public Item level(int value) {
        super.level(value);
        if (DifficultyAPI.ragnarok()) {
            refreshRagnarokLevel();
            if (chargeCap > 0) charge = Math.min(charge, chargeCap);
        }
        return this;
    }

    @Override
    public Item upgrade() {
        if (trueLevel() == Integer.MAX_VALUE) return this;
        super.upgrade();
        if (DifficultyAPI.ragnarok()) refreshRagnarokLevel();
        return this;
    }

	@Override
	public int visiblyUpgraded() {
		return levelKnown && levelCap > 0 ? (DifficultyAPI.ragnarok() ? level() : Math.round(level()*10f/levelCap)) : 0;
	}

	@Override
	public int buffedVisiblyUpgraded() {
		return levelKnown && levelCap>0 ? (DifficultyAPI.ragnarok() ? effectiveLevel() : Math.round(effectiveLevel()*10f/levelCap)) : 0;
	}

	@Override
	public int buffedLvl() {
		//level isn't affected by buffs/debuffs
		return effectiveLevel();
	}

	//transfers upgrades from another artifact, transfer level will equal the displayed level
	public void transferUpgrade(int transferLvl) {
		if (DifficultyAPI.ragnarok()) level(RagnarokUpgradeRules.nonNegative((long)level() + transferLvl));
        else upgrade(Math.round((transferLvl*levelCap)/10f));
	}

	public void resetForTrinity(int visibleLevel){
		level(DifficultyAPI.ragnarok() ? visibleLevel : Math.round((visibleLevel*levelCap)/10f));
		exp = Integer.MIN_VALUE; //ensures no levelling
		charge = chargeCap;
		cooldown = 0;
	}

	public static void artifactProc(Char target, int artifLevel, int chargesUsed){
		if (Dungeon.hero.subClass == HeroSubClass.PRIEST && target.buff(GuidingLight.Illuminated.class) != null) {
			target.buff(GuidingLight.Illuminated.class).detach();
			target.damage(5+Dungeon.hero.lvl, GuidingLight.INSTANCE);
		}

		if (target.alignment != Char.Alignment.ALLY
				&& Dungeon.hero.heroClass != HeroClass.CLERIC
				&& Dungeon.hero.hasTalent(Talent.SEARING_LIGHT)
				&& Dungeon.hero.buff(Talent.SearingLightCooldown.class) == null){
			Buff.affect(target, GuidingLight.Illuminated.class);
			Buff.affect(Dungeon.hero, Talent.SearingLightCooldown.class, 20f);
		}

		if (target.alignment != Char.Alignment.ALLY
				&& Dungeon.hero.heroClass != HeroClass.CLERIC
				&& Dungeon.hero.hasTalent(Talent.SUNRAY)){
			// 15/25% chance
			if (Random.Int(20) < 1 + 2*Dungeon.hero.pointsInTalent(Talent.SUNRAY)){
				Buff.prolong(target, Blindness.class, 4f);
			}
		}
	}

	@Override
	public String info() {
		if (cursed && cursedKnown && !isEquipped( Dungeon.hero )) {
			return super.info() + "\n\n" + Messages.get(Artifact.class, "curse_known");
			
		} else if (!isIdentified() && cursedKnown && !isEquipped( Dungeon.hero)) {
			return super.info() + "\n\n" + Messages.get(Artifact.class, "not_cursed");
			
		} else {
			return super.info();
			
		}
	}

	@Override
	public String status() {
		
		//if the artifact isn't IDed, or is cursed, don't display anything
		if (!isIdentified() || curseDisablesEffect()){
			return null;
		}

		//display the current cooldown
		if (cooldown != 0)
			return Messages.format( "%d", cooldown );

		//display as percent
		if (chargeCap == 100)
			return Messages.format( "%d%%", charge );

		//display as #/#
		if (chargeCap > 0)
			return Messages.format( "%d/%d", charge, chargeCap );

		//if there's no cap -
		//- but there is charge anyway, display that charge
		if (charge != 0)
			return Messages.format( "%d", charge );

		//otherwise, if there's no charge, return null.
		return null;
	}

	@Override
	public Item random() {
		//always +0
		
		//30% chance to be cursed
		if (Random.Float() < 0.3f * com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfEpoch.factor(com.shatteredpixel.shatteredpixeldungeon.Dungeon.hero)) {
			setCursed(true);
		}
		return this;
	}

	@Override
	public int value() {
		int price = 100;
		if (level() > 0)
			price = RagnarokUpgradeRules.nonNegative(100L + 20L*visiblyUpgraded());
		if (cursed && cursedKnown) {
			price /= 2;
		}
		if (price < 1) {
			price = 1;
		}
		return price;
	}


	protected ArtifactBuff passiveBuff() {
		return null;
	}

	protected ArtifactBuff activeBuff() {return null; }
	
	public void charge(Hero target, float amount){
		//do nothing by default;
	}

	/** Fully restores an artifact's native charge pool without granting a turn. */
	public void fillCharges(){
		if (chargeCap > 0) charge = chargeCap;
		partialCharge = 0;
		updateQuickslot();
	}

	/** Empties an artifact's native charge pool without unequipping it. */
	public void emptyCharges(){
		charge = 0;
		partialCharge = 0;
		updateQuickslot();
	}

	public static float rechargeSpeedMultiplier(Char target){
		float multiplier = 1f;

		multiplier *= RingOfEnergy.rechargeSpeedMultiplier(target);
        multiplier *= com.shatteredpixel.shatteredpixeldungeon.actors.hero.TaintedMageAPI.rechargeFactor(target);

		if (target instanceof Hero
				&& ((Hero) target).heroClass != HeroClass.ROGUE
				&& ((Hero) target).hasTalent(Talent.LIGHT_CLOAK)){
			multiplier *= 1f + (0.2f * ((Hero) target).pointsInTalent(Talent.LIGHT_CLOAK)/3f);
		}

		return multiplier;
	}

	public class ArtifactBuff extends Buff {

		@Override
		public boolean attachTo( Char target ) {
			if (super.attachTo( target )) {
				//if we're loading in and the hero has partially spent a turn, delay for 1 turn
				if (target instanceof Hero && Dungeon.hero == null && cooldown() == 0 && target.cooldown() > 0) {
					spend(TICK);
				}
				return true;
			}
			return false;
		}

		public int itemLevel() {
			return effectiveLevel();
		}

		public boolean isCursed() {
			return target.buff(MagicImmune.class) == null && curseDisablesEffect();
		}

		public void charge(Hero target, float amount){
			Artifact.this.charge(target, amount);
		}

	}
	
	private static final String EXP = "exp";
	private static final String CHARGE = "charge";
	private static final String PARTIALCHARGE = "partialcharge";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle(bundle);
		bundle.put( EXP , exp );
		bundle.put( CHARGE , charge );
		bundle.put( PARTIALCHARGE , partialCharge );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle(bundle);
		exp = bundle.getInt( EXP );
		if (chargeCap > 0)  charge = Math.min( chargeCap, bundle.getInt( CHARGE ));
		else                charge = bundle.getInt( CHARGE );
		partialCharge = bundle.getFloat( PARTIALCHARGE );
	}
}
