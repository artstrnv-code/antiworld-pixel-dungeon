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

package com.shatteredpixel.shatteredpixeldungeon.sprites;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Warlock;
import com.shatteredpixel.shatteredpixeldungeon.effects.MagicMissile;
import com.watabou.noosa.TextureFilm;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Callback;

public class WarlockSprite extends MobSprite {
	
	public WarlockSprite() {
        this(false);
    }

    protected WarlockSprite(boolean server) {
		super();
		
		texture(server ? "sprites/dwarf_sysadmin.png" : Assets.Sprites.WARLOCK );
		
		TextureFilm frames = new TextureFilm(texture, server ? 16 : 12, server ? 16 : 15);
		
		idle = new Animation( 2, true );
		if(server) idle.frames(frames,0,1); else idle.frames(frames,0, 0, 0, 1, 0, 0, 1, 1);
		
		run = new Animation( 15, true );
		if(server) run.frames(frames,2,3,4,5); else run.frames(frames,0, 2, 3, 4);
		
		attack = new Animation( 12, false );
		if(server) attack.frames(frames,6,7); else attack.frames(frames,0, 5, 6);
		
		zap = attack.clone();
		
		die = new Animation( 15, false );
		if(server) die.frames(frames,8,9,10,11); else die.frames(frames,0, 7, 8, 8, 9, 10);
		
		play( idle );
	}
	
	public void zap( int cell ) {

		super.zap( cell );
        if(ch instanceof com.shatteredpixel.shatteredpixeldungeon.actors.mobs.ServerMobs.Sysadmin){
            parent.add(new com.shatteredpixel.shatteredpixeldungeon.effects.Lightning(ch.pos,cell,()->((Warlock)ch).onZapComplete()));
            Sample.INSTANCE.play(Assets.Sounds.LIGHTNING);
            return;
        }

		MagicMissile.boltFromChar( parent,
				MagicMissile.SHADOW,
				this,
				cell,
				new Callback() {
					@Override
					public void call() {
						((Warlock)ch).onZapComplete();
					}
				} );
		Sample.INSTANCE.play( Assets.Sounds.ZAP );
	}
	
	@Override
	public void onComplete( Animation anim ) {
		if (anim == zap) {
			idle();
		}
		super.onComplete( anim );
	}
}
