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

package com.shatteredpixel.shatteredpixeldungeon.items.keys;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.SkeletonKey;
import com.shatteredpixel.shatteredpixeldungeon.journal.Catalog;
import com.shatteredpixel.shatteredpixeldungeon.journal.Notes;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndJournal;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;

public abstract class Key extends Item {

	public static final float TIME_TO_UNLOCK = 1f;
	
	{
		stackable = true;
		unique = true;
	}

	// Keys are tied to a floor address, not merely its displayed depth.
	public int depth;
	public int branch = Dungeon.branch;
    /** Zero is a native floor key. Positive IDs address only the matching challenge chest. */
    public int challengeLockId;

	public boolean belongsTo(int depth, int branch) {
		return KeyFloor.matches(this.depth, this.branch, depth, branch);
	}

	/** Legacy loose keys acquire their branch on pickup; journal keys migrate on load. */
	public void resolveLegacyBranch(int branch) {
		if (this.branch == KeyFloor.LEGACY) this.branch = branch;
	}
	
	@Override
	public boolean isSimilar( Item item ) {
		return super.isSimilar(item) && challengeLockId==((Key)item).challengeLockId && belongsTo(((Key)item).depth, ((Key)item).branch);
	}

    @Override public String title(){return super.title()+(challengeLockId==0?"":" #"+challengeLockId);}

	@Override
	public boolean doPickUp(Hero hero, int pos) {
		resolveLegacyBranch(Dungeon.branch);
		Catalog.setSeen(getClass());
		Statistics.itemTypesDiscovered.add(getClass());
		GameScene.pickUpJournal(this, pos);
		WndJournal.last_index = 0;
		Notes.add(this);
		Sample.INSTANCE.play( Assets.Sounds.ITEM );
		hero.spendAndNext( pickupDelay() );
		GameScene.updateKeyDisplay();

		if (hero.buff(SkeletonKey.KeyReplacementTracker.class) != null){
			hero.buff(SkeletonKey.KeyReplacementTracker.class).processExcessKeys();
		}

		return true;
	}

	private static final String DEPTH = "depth", BRANCH = "branch";
	
	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( DEPTH, depth );
		bundle.put( BRANCH, branch );
        if(challengeLockId!=0)bundle.put("challenge_lock_id",challengeLockId);
	}
	
	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		depth = bundle.getInt( DEPTH );
		branch = bundle.contains(BRANCH) ? bundle.getInt(BRANCH) : KeyFloor.LEGACY;
        challengeLockId=bundle.getInt("challenge_lock_id");
	}
	
	@Override
	public boolean isUpgradable() {
		return false;
	}
	
	@Override
	public boolean isIdentified() {
		return true;
	}

}
