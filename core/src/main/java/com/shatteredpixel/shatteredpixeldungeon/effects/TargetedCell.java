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

package com.shatteredpixel.shatteredpixeldungeon.effects;

import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.utils.Bundlable;
import com.watabou.utils.Bundle;
import com.watabou.utils.SparseArray;

public class TargetedCell extends Image implements Bundlable {

	public int pos;
	public float time;

	private float alpha;
    public int markerColor=0xFF0000;
    private String hazardTexture; private float hazardAngle;

	public static SparseArray<TargetedCell> cells = new SparseArray<>();

	public void reset( int pos, float time ){
		if(hazardTexture==null||hazardTexture.isEmpty()){copy(Icons.get(Icons.TARGET));angle=0;}else{texture("effects/"+hazardTexture+".png");frame(0,0,16,16);angle=hazardAngle;}
		origin.set( width/2f );
		camera = null;

		this.pos = pos;
		point( DungeonTilemap.tileToWorld( pos ) );

		hardlight(markerColor);

		alpha = 1f;
		this.time = time;

		alpha(1f);
		scale.set(1f);

		synchronized (cells) {
			cells.put(pos, this);
		}
	}

	public void clearHazard(){hazardTexture=null;hazardAngle=0;}
    public void hazard(String texture,int dx,int dy){hazardTexture=texture;hazardAngle=texture==null?0:(float)Math.toDegrees(Math.atan2(dy,dx));reset(pos,time);}
    @Override
    public void update() {
        if(hazardTexture!=null&&!hazardTexture.isEmpty())frame((int)(Game.timeTotal*4)%2*16,0,16,16);
		alpha -= Game.elapsed;
		if (time >= Actor.now()){
			alpha = Math.max(alpha, 0.6f);
		}
		if (alpha > 0) {
			alpha( alpha );
			scale.set( (float)Math.pow(alpha, 0.33f) );
		} else {
			time = 0;
			synchronized (cells) {
				cells.remove(pos);
			}
			killAndErase();
		}
	}

	public static void fixTime(float min){
		synchronized (cells){
			for (TargetedCell c : cells.valueList()){
				c.time -= min;
			}
		}
	}

	private static final String POS = "pos";
	private static final String COLOR = "color";
	private static final String TIME = "time";

	@Override
	public void storeInBundle(Bundle bundle) {
		bundle.put(POS, pos);bundle.put(COLOR,markerColor);
		bundle.put(TIME, time);if(hazardTexture!=null){bundle.put("hazard_texture",hazardTexture);bundle.put("hazard_angle",hazardAngle);}
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		pos = bundle.getInt(POS);markerColor=bundle.contains(COLOR)?bundle.getInt(COLOR):0xFF0000;
		time = bundle.getFloat(TIME);hazardTexture=bundle.contains("hazard_texture")?bundle.getString("hazard_texture"):null;hazardAngle=bundle.getFloat("hazard_angle");
	}

}
