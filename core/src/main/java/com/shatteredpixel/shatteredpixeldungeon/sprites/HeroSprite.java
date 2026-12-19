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
import com.shatteredpixel.shatteredpixeldungeon.effects.EmoIcon;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.HeroDisguise;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.gltextures.SmartTexture;
import com.watabou.gltextures.TextureCache;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.TextureFilm;
import com.watabou.utils.Callback;
import com.watabou.utils.PointF;
import com.watabou.utils.RectF;

public class HeroSprite extends CharSprite {
	
	private static final int FRAME_WIDTH	= 12;
	private static final int FRAME_HEIGHT	= 15;
	
	private static final int RUN_FRAMERATE	= 20;
	
	private static TextureFilm tiers;
	
	private Animation fly;
	private Animation read;
	/** Last visual strip. Used to refresh level-based costume rows. */
	private int visualTier = -1;

	public HeroSprite() {
		super();
		
		texture( rogueTexture() );
		updateArmor();
		
		link( Dungeon.hero );
        if(Dungeon.hero.ghostForm)refreshRogueForm();

		if (ch.isAlive())
			idle();
		else
			die();
	}

	private static String rogueTexture(){if(com.shatteredpixel.shatteredpixeldungeon.items.trinkets.MinerTrinkets.skeleton())return "sprites/miner_skeleton_hero.png";return Dungeon.hero.heroClass==HeroClass.TAINTED_ROGUE&&Dungeon.hero.ghostForm?"sprites/tainted_rogue_ghost.png":Dungeon.hero.heroClass.spritesheet();}
    public void refreshMinerForm(){texture(rogueTexture());updateArmor();}
    public void refreshRogueForm(){
        if(Dungeon.hero.heroClass==HeroClass.TAINTED_ROGUE)refreshMinerForm();
        // The approved ghost atlas already contains translucent pixels; avoid double dimming.
        if(Dungeon.hero.ghostForm && Dungeon.hero.heroClass!=HeroClass.TAINTED_ROGUE)alpha(.4f);
        else if(Dungeon.hero.ghostForm || Dungeon.hero.invisible==0)alpha(1f);
    }

    public void disguise(HeroClass cls){
		texture( com.shatteredpixel.shatteredpixeldungeon.items.trinkets.MinerTrinkets.skeleton()?"sprites/miner_skeleton_hero.png":cls.spritesheet() );
		updateArmor();
	}
	
	public void updateArmor() {

		int row = com.shatteredpixel.shatteredpixeldungeon.actors.hero.TaintedHeroSpriteAPI.row(Dungeon.hero);
		visualTier = row;
		TextureFilm film = new TextureFilm( tiers(), row, FRAME_WIDTH, FRAME_HEIGHT );
		
		idle = new Animation( 1, true );
		idle.frames( film, 0, 0, 0, 1, 0, 0, 1, 1 );
		
		run = new Animation( RUN_FRAMERATE, true );
		run.frames( film, 2, 3, 4, 5, 6, 7 );
		
		die = new Animation( 20, false );
		die.frames( film, 8, 9, 10, 11, 12, 11 );
		
		attack = new Animation( 15, false );
		attack.frames( film, 13, 14, 15, 0 );
		
		zap = attack.clone();
		
		operate = new Animation( 8, false );
		operate.frames( film, 16, 17, 16, 17 );
		
		fly = new Animation( 1, true );
		fly.frames( film, 18 );

		read = new Animation( 20, false );
		read.frames( film, 19, 20, 20, 20, 20, 20, 20, 20, 20, 19 );
		
		if (Dungeon.hero.isAlive())
			idle();
		else
			die();
	}
	
	@Override
	public void place( int p ) {
        // Scale before calculating the sprite position for the giant footprint.
        if (Dungeon.level != null && ch instanceof Hero) {
            int n = com.shatteredpixel.shatteredpixeldungeon.content.GiantHeroAPI.size((Hero) ch, Dungeon.level);
            scale.set(n, n);
        }
		super.place( p );
		if (Game.scene() instanceof GameScene) Camera.main.panFollow(this, 5f);
	}

	@Override
	public void move( int from, int to ) {
		super.move( from, to );
		if (ch != null && ch.flying) {
			play( fly );
		}
		Camera.main.panFollow(this, 20f);
	}

	@Override
	public void idle() {
		super.idle();
		if (ch != null && ch.flying) {
			play( fly );
		}
	}

	@Override
	public void jump( int from, int to, float height, float duration,  Callback callback ) {
		super.jump( from, to, height, duration, callback );
		play( fly );
		Camera.main.panFollow(this, 20f);
	}

	public synchronized void read() {
		animCallback = new Callback() {
			@Override
			public void call() {
				idle();
				ch.onOperateComplete();
			}
		};
		play( read );
	}

	@Override
	public void bloodBurstA(PointF from, int damage) {
		//Does nothing.

		/*
		 * This is both for visual clarity, and also for content ratings regarding violence
		 * towards human characters. The heroes are the only human or human-like characters which
		 * participate in combat, so removing all blood associated with them is a simple way to
		 * reduce the violence rating of the game.
		 */
	}

    // Separate cosmetic icon; it must not change the native sleeping state.
    private EmoIcon jdollarEmo;
    private float jdollarEmoTime;
    public void jdollarEmotion(String name){
        clearJDollarEmotion();
        switch(name){
            case "SLEEP":jdollarEmo=new EmoIcon.Sleep(this);break;
            case "QUESTION":jdollarEmo=new EmoIcon.Lost(this);break;
            case "ALERT":jdollarEmo=new EmoIcon.Alert(this);break;
            case "THINK":jdollarEmo=new EmoIcon.Investigate(this);break;
            default:return;
        }
        jdollarEmoTime=1.5f;jdollarEmo.visible=visible;
    }
    private void clearJDollarEmotion(){if(jdollarEmo!=null){jdollarEmo.killAndErase();jdollarEmo=null;}}
    @Override public void destroy(){clearJDollarEmotion();super.destroy();}
    @Override public void kill(){clearJDollarEmotion();super.kill();}

    @Override public PointF worldToCamera(int cell){PointF p=super.worldToCamera(cell);if(Dungeon.level!=null&&ch instanceof Hero){int w=Dungeon.level.width(),h=Dungeon.level.height(),n=com.shatteredpixel.shatteredpixeldungeon.content.GiantHeroAPI.size((Hero)ch,Dungeon.level);if(n>1){p.x+=(com.shatteredpixel.shatteredpixeldungeon.content.V7Rules.left(w,cell,n)+(n-1)/2f-cell%w)*16;p.y+=(com.shatteredpixel.shatteredpixeldungeon.content.V7Rules.top(w,h,cell,n)+n-1-cell/w)*16;}}return p;}
	@Override
	public void update() {
        if(jdollarEmo!=null){
            jdollarEmoTime-=Game.elapsed;
            if(jdollarEmoTime<=0||!ch.isAlive()||!com.shatteredpixel.shatteredpixeldungeon.jdollar.ProgrammingChallenge.running())clearJDollarEmotion();
            else jdollarEmo.visible=visible;
        }
		if(Dungeon.level!=null&&ch instanceof Hero){int n=com.shatteredpixel.shatteredpixeldungeon.content.GiantHeroAPI.size((Hero)ch,Dungeon.level);if(scale.x!=n||scale.y!=n){scale.set(n,n);if(motion==null)place(ch.pos);}}
		// Costume rows are level-driven for the tainted duelist, so refresh the
		// film once when a new row becomes available instead of every frame.
		if (Dungeon.hero != null && ch == Dungeon.hero) {
			int row = com.shatteredpixel.shatteredpixeldungeon.actors.hero.TaintedHeroSpriteAPI.row(Dungeon.hero);
			if (row != visualTier) updateArmor();
		}
        sleeping = ch.isAlive() && ((Hero)ch).resting;
		
		super.update();
	}
	
	public void sprint( float speed ) {
		run.delay = 1f / speed / RUN_FRAMERATE;
	}
	
	public static TextureFilm tiers() {
		if (tiers == null) {
			SmartTexture texture = TextureCache.get( Assets.Sprites.ROGUE );
			tiers = new TextureFilm( texture, texture.width, FRAME_HEIGHT );
		}
		
		return tiers;
	}

	public static Image avatar( Hero hero ){
        if(hero==Dungeon.hero&&com.shatteredpixel.shatteredpixeldungeon.items.trinkets.MinerTrinkets.skeleton()){
            Image avatar=new Image("sprites/miner_skeleton_hero.png");
            RectF frame=avatar.texture.uvRect(1,0,FRAME_WIDTH,FRAME_HEIGHT);
            RectF patch=tiers().get(com.shatteredpixel.shatteredpixeldungeon.actors.hero.TaintedHeroSpriteAPI.row(hero));frame.shift(patch.left,patch.top);avatar.frame(frame);return avatar;
        }
		if (hero.buff(HeroDisguise.class) != null){
			return avatar(hero.buff(HeroDisguise.class).getDisguise(), com.shatteredpixel.shatteredpixeldungeon.actors.hero.TaintedHeroSpriteAPI.row(hero));
		} else {
			return avatar(hero.heroClass, com.shatteredpixel.shatteredpixeldungeon.actors.hero.TaintedHeroSpriteAPI.row(hero));
		}
	}
	
	public static Image avatar( HeroClass cl, int armorTier ) {
		
		RectF patch = tiers().get( armorTier );
		Image avatar = new Image( cl.spritesheet() );
		RectF frame = avatar.texture.uvRect( 1, 0, FRAME_WIDTH, FRAME_HEIGHT );
		frame.shift( patch.left, patch.top );
		avatar.frame( frame );
		
		return avatar;
	}
}
