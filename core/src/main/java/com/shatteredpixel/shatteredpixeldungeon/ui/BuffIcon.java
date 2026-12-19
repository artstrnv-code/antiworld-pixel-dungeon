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

package com.shatteredpixel.shatteredpixeldungeon.ui;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.watabou.noosa.Image;
import com.watabou.noosa.TextureFilm;

public class BuffIcon extends Image {

	private static TextureFilm smallFilm;
	private static final int SML_SIZE = 7;

	private static TextureFilm largeFilm;
	private static final int LRG_SIZE = 16;

	private final boolean large;
    private String customPath;

	public BuffIcon(Buff buff, boolean large){
		super( large ? Assets.Interfaces.BUFFS_LARGE : Assets.Interfaces.BUFFS_SMALL );
		this.large = large;
		refresh(buff);
	}

	public BuffIcon(int icon, boolean large){
		super( large ? Assets.Interfaces.BUFFS_LARGE : Assets.Interfaces.BUFFS_SMALL );
		this.large = large;
		refresh(icon);
	}

	public void refresh(Buff buff){
		String id=null;
        if(buff instanceof com.shatteredpixel.shatteredpixeldungeon.actors.hero.ArchaeologistAPI.Afterglow){
            String path="interfaces/archaeology_afterglow"+(large?"_large":"")+".png";
            if(!path.equals(customPath)){texture(path);scale.set(1f);customPath=path;}return;
        }
        if(buff instanceof com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Cosmolite){String path="interfaces/cosmolite_icon"+(large?"_large":"")+".png";if(!path.equals(customPath)){texture(path);scale.set(1f);customPath=path;}return;}
        if(buff instanceof com.shatteredpixel.shatteredpixeldungeon.actors.buffs.TearsOxygen)id="oxygen";
        if(buff instanceof com.shatteredpixel.shatteredpixeldungeon.actors.buffs.BonusBuffs.Marked)id="marked";
        else if(buff instanceof com.shatteredpixel.shatteredpixeldungeon.actors.buffs.BonusBuffs.CausticSlime)id="caustic_slime";
        else if(buff instanceof com.shatteredpixel.shatteredpixeldungeon.actors.buffs.BonusBuffs.EmotionalDamage)id="emotional_damage";
        if(id!=null){String path="interfaces/"+id+"_icon"+(large?"_large":"")+".png";if(!path.equals(customPath)){texture(path);scale.set(large?1f:7f/8f);customPath=path;}return;}
        refresh(buff.icon());
        buff.tintIcon(this);
	}

	public void refresh(int icon){
        if(customPath!=null){texture(large?Assets.Interfaces.BUFFS_LARGE:Assets.Interfaces.BUFFS_SMALL);scale.set(1f);customPath=null;}
		if (large){
			if (largeFilm == null) largeFilm = new TextureFilm(texture, LRG_SIZE, LRG_SIZE);
			frame(largeFilm.get(icon));
		} else {
			if (smallFilm == null ) smallFilm = new TextureFilm(texture, SML_SIZE, SML_SIZE);
			frame(smallFilm.get(icon));
		}
	}

}
