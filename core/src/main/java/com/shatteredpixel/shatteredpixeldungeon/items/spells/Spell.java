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

package com.shatteredpixel.shatteredpixeldungeon.items.spells;


import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MagicImmune;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

import java.util.ArrayList;

public abstract class Spell extends Item {
	
	public static final String AC_CAST = "CAST";
    private boolean artifactCast;
    private boolean repeatedCast;
    /** Only effects with a synchronous, resource-free replay adapter are registered. */
    public boolean archaeologySupported(){return false;}
    public void archaeologyReplay(Hero h,int cell){}
    public final Item consumeCast(Hero hero){
        if(archaeologySupported())com.shatteredpixel.shatteredpixeldungeon.actors.hero.ArchaeologistAPI.record(hero,this,com.shatteredpixel.shatteredpixeldungeon.actors.hero.ArchaeologistAPI.Kind.SPELL);
        if(com.shatteredpixel.shatteredpixeldungeon.actors.hero.ArchaeologistAPI.replaying(hero))return this;
        if(isArtifactCast())return this;
        if(!(this instanceof EnchantedFlute)&&!(this instanceof DefiledShard)&&com.shatteredpixel.shatteredpixeldungeon.actors.hero.TaintedMageAPI.isMage(hero)&&hero.hasTalent(com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent.MIRACLE_SPELLS)){
            if(!repeatedCast){repeatedCast=true;return this;}
            repeatedCast=false;
        }
        return detach(hero.belongings.backpack);
    }
    @Override public void storeInBundle(com.watabou.utils.Bundle b){super.storeInBundle(b);b.put("repeatedCast",repeatedCast);}
    @Override public void restoreFromBundle(com.watabou.utils.Bundle b){super.restoreFromBundle(b);repeatedCast=b.getBoolean("repeatedCast");}

    @Override public boolean isSimilar(Item other){return super.isSimilar(other)&&(!(other instanceof Spell)||((Spell)other).repeatedCast==repeatedCast);}

    public final boolean isArtifactCast() { return artifactCast; }
    public final void castFromArtifact(Hero hero) {
        artifactCast = true;
        talentChance = 0;
        execute(hero, AC_CAST);
    }


	//affects how strongly on-scroll talents trigger from this scroll
	protected float talentFactor = 1;
	//the chance (0-1) of whether on-scroll talents trigger from this potion
	protected float talentChance = 1;
	
	{
		stackable = true;
		defaultAction = AC_CAST;
	}
	
	@Override
	public ArrayList<String> actions(Hero hero ) {
		ArrayList<String> actions = super.actions( hero );
		actions.add( AC_CAST );
		return actions;
	}
	
	@Override
	public void execute( final Hero hero, String action ) {
		
		super.execute( hero, action );
		
		if (action.equals( AC_CAST )) {
			
			if (curUser.buff(MagicImmune.class) != null){
				GLog.w( Messages.get(this, "no_magic") );
				return;
			}
			
			onCast( hero );
			
		}
	}
	
	@Override
	public boolean isIdentified() {
		return true;
	}
	
	@Override
	public boolean isUpgradable() {
		return false;
	}
	
	protected abstract void onCast(Hero hero );
	
}
