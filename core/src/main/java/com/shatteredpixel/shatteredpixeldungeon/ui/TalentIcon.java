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
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.watabou.noosa.Image;
import com.watabou.noosa.TextureFilm;

public class TalentIcon extends Image {

	private static TextureFilm film;
	private static final int SIZE = 16;

	public TalentIcon(Talent talent){
		this(talent.icon());
        int archaeology=java.util.Arrays.asList(Talent.SEALED_MAGIC,Talent.BEWITCHMENT,Talent.DEMONISM,
                Talent.PUSH_MY_SCROLL,Talent.INFERNAL_K,Talent.ARCHAEOLOGY_CURSE,Talent.MAGIC_POOL,
                Talent.ROCK_STABILITY,Talent.LAZY_COMPUTATION,Talent.INFERNAL_SLEEP,
                Talent.ART_OF_MAGIC,Talent.AUTOLAMP,Talent.CHIAROSCURO).indexOf(talent);
        if(archaeology>=0){texture("interfaces/archaeologist_talents.png");frame(new TextureFilm(texture,16,16).get(archaeology));return;}
        int apd = com.shatteredpixel.shatteredpixeldungeon.actors.hero.Alpha30Talents.icon(talent);
        if(apd>=0){texture("interfaces/alpha30_talents.png");frame(new TextureFilm(texture,16,16).get(apd));return;}
        int i=java.util.Arrays.asList(Talent.CURSED_CHARMS,Talent.BLIGHT,Talent.BLOOD_FOR_BLOOD,Talent.BLOODY_LIGHT,Talent.CURSED_PAIN,Talent.EXSANGUINATION,Talent.LIBERATION,Talent.PERMANENT_CHARMS,Talent.ENCHANTED,Talent.FOREVER_BIG,Talent.BEGGAR_DEVOUR,Talent.MEAT_PAIN).indexOf(talent);
        if(i>=0){texture("interfaces/heretic_talents.png");frame(new TextureFilm(texture,16,16).get(i));}
	}

	public TalentIcon(int icon){
		super( Assets.Interfaces.TALENT_ICONS );

		if (film == null) film = new TextureFilm(texture, SIZE, SIZE);

		frame(film.get(icon));
	}

}
