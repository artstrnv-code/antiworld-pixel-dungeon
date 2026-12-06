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

import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.noosa.Game;
import com.watabou.noosa.tweeners.AlphaTweener;
import com.watabou.noosa.tweeners.ScaleTweener;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;

public class MobSprite extends CharSprite {

	private static final float FADE_TIME	= 3f;
	private static final float FALL_TIME	= 1f;
	
	@Override
	public void update() {
		sleeping = ch != null && ch.isAlive() && ((Mob)ch).state == ((Mob)ch).SLEEPING;
		super.update();
	}
	
    private com.watabou.noosa.Image crownGhostMarker, crownThornMarker, joeMarker;
    @Override public void draw(){
        float oldAlpha=am;
        if(ch!=null&&ch.isAlive()&&com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.tainted.Crown32.spectral(ch))am*=.55f;
        super.draw();am=oldAlpha;
        if(ch==null||!ch.isAlive()||!visible)return;
        if(com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.world.WorldPopulation.isJoe(ch)){if(joeMarker==null)joeMarker=new com.watabou.noosa.Image("effects/joe_marker.png");joeMarker.camera=camera();joeMarker.x=x+(width-16)/2;joeMarker.y=y-8;joeMarker.draw();}
        if(ch.buff(com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.tainted.Crown32.SpectralEnemy.class)!=null){
            if(crownGhostMarker==null)crownGhostMarker=new com.watabou.noosa.Image("effects/apd32_ghost_marker.png");
            crownGhostMarker.camera=camera();crownGhostMarker.x=x+(width-16)/2;crownGhostMarker.y=y-10;crownGhostMarker.draw();
        }
        if(ch instanceof com.shatteredpixel.shatteredpixeldungeon.actors.mobs.FungalMob && ((com.shatteredpixel.shatteredpixeldungeon.actors.mobs.FungalMob)ch).crownThorns){
            if(crownThornMarker==null)crownThornMarker=new com.watabou.noosa.Image("effects/apd32_thorn_overlay.png");
            crownThornMarker.frame(((int)(Game.timeTotal*3)%2)*16,0,16,16);crownThornMarker.camera=camera();crownThornMarker.x=x+(width-16)/2;crownThornMarker.y=y+height-16;crownThornMarker.draw();
        }
    }
    @Override public void destroy(){if(joeMarker!=null)joeMarker.destroy();if(crownGhostMarker!=null)crownGhostMarker.destroy();if(crownThornMarker!=null)crownThornMarker.destroy();super.destroy();}

	@Override
	public void onComplete( Animation anim ) {
		
		super.onComplete( anim );
		
		if (anim == die && parent != null) {
			parent.add( new AlphaTweener( this, 0, FADE_TIME ) {
				@Override
				protected void onComplete() {
					MobSprite.this.killAndErase();
				}
			} );
		}
	}
	
	public void fall() {
		
		origin.set( width / 2, height - DungeonTilemap.SIZE / 2 );
		angularSpeed = Random.Int( 2 ) == 0 ? -720 : 720;
		am = 1;

		hideEmo();

		if (health != null){
			health.killAndErase();
		}
		
		if (parent != null) parent.add( new ScaleTweener( this, new PointF( 0, 0 ), FALL_TIME ) {
			@Override
			protected void onComplete() {
				MobSprite.this.killAndErase();
				parent.erase( this );
			}
			@Override
			protected void updateValues( float progress ) {
				super.updateValues( progress );
				y += 12 * Game.elapsed;
				am = 1 - progress;
			}
		} );
	}
}
