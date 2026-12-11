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

package com.shatteredpixel.shatteredpixeldungeon.tiles;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.levels.MiningLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.watabou.noosa.Image;
import com.watabou.utils.PathFinder;

public class DungeonTerrainTilemap extends DungeonTilemap {

	static DungeonTerrainTilemap instance;
 private float forgeClock; private int forgeFrame;
 @Override public void update(){super.update();if(Dungeon.level instanceof com.shatteredpixel.shatteredpixeldungeon.levels.ForgeBossLevel){forgeClock+=com.watabou.noosa.Game.elapsed;if(forgeClock>=.24f){forgeClock=0;forgeFrame=(forgeFrame+1)%4;for(int t:map)if(t==Terrain.INDOR_METAL||t==Terrain.INDOR_DREAM){updateMap();break;}}}}

	public DungeonTerrainTilemap(){
		super(Dungeon.level.tilesTex());

		map( Dungeon.level.map, Dungeon.level.width() );

		instance = this;
	}

	@Override
	protected int getTileVisual(int pos, int tile, boolean flat) {
        if (tile == Terrain.ALCHEMY && com.shatteredpixel.shatteredpixeldungeon.content.Alpha81.greatCauldron(Dungeon.level,pos)) tile=Terrain.EMPTY;
        if(Dungeon.level instanceof com.shatteredpixel.shatteredpixeldungeon.levels.FinalDesertLevel){
            int v=Math.floorMod(pos*31+pos/7,4);
            if(tile==Terrain.DESERT_SAND||tile==Terrain.EMPTY)return 320+v;
            if(tile==Terrain.FROZEN_DUNE)return 324+v;
            if(tile==Terrain.CRYPT_FLOOR)return 328+v;
            if(tile==Terrain.CRYPT_SAND)return 332+v;
            if(tile==Terrain.WALL||tile==Terrain.WALL_DECO)return 336+v;
            if(tile==Terrain.FROZEN_MIRAGE)return 340+v%3;
            if(tile==Terrain.BURIAL_SHALLOW)return 343+v;
            if(tile==Terrain.BURIAL_DEEP)return 347+v;
            if(tile==Terrain.BURIAL_WALL)return 351+v;
        }
        if (tile == Terrain.DUSTY_FLOOR) return 290;
        if (tile == Terrain.ATTRACTION_RUNE) return 291;
        if (!flat && Dungeon.hero!=null && Dungeon.level.heroFOV!=null && com.shatteredpixel.shatteredpixeldungeon.actors.buffs.GuardianMind.fakeWall(pos))
            return DungeonTileSheet.getRaisedWallTile(Terrain.WALL,pos,Terrain.EMPTY,Terrain.EMPTY,Terrain.EMPTY);
        if(Dungeon.level instanceof com.shatteredpixel.shatteredpixeldungeon.levels.WalkingCityLevel){
            if(tile==Terrain.STASIS_DOOR)return 310;
            if(tile==Terrain.CITY_PLAZA)return 305;
            if(tile==Terrain.CITY_COURT)return 308;
            if(tile==Terrain.CITY_STREET)return 304;
            if(tile==Terrain.EMPTY)return 311;
            if(tile==Terrain.WALL)return 306;
            if(tile==Terrain.WALL_DECO)return 307;
            if(tile==Terrain.OPEN_DOOR)return 312;
            if(tile==Terrain.DOOR)return 318;
        }
        if(Dungeon.level instanceof com.shatteredpixel.shatteredpixeldungeon.levels.ParadiseCityLevel){
            if(tile==Terrain.EMPTY)return 313;
            if(tile==Terrain.SKY_CLOUD)return 314;
            if(tile==Terrain.SKY_AIR)return 315;
            if(tile==Terrain.SKY_LILY)return 316;
            if(tile==Terrain.SKY_SPENT_LILY)return 317;
        }
        if(tile==Terrain.STASIS_GRASS)return 302;
        if(tile==Terrain.STASIS_MAGMA)return 303;
        if(tile>=Terrain.STASIS_WATER&&tile<=Terrain.ANCIENT_WALKWAY)return 292+tile-Terrain.STASIS_WATER;
        if(Dungeon.level instanceof com.shatteredpixel.shatteredpixeldungeon.levels.AncientSewerLevel&&tile==Terrain.EMPTY)return pos%7==0?301:300;
        if (tile == Terrain.ICE) return 256;
        if (tile == Terrain.ICE_BLOCK) return 257;
        if (tile == Terrain.FREEZER) return 258;
        if(tile==Terrain.RED_DOOR) tile=Terrain.LOCKED_DOOR;
        if(tile==Terrain.MAGMA) return 259;
        if(tile==Terrain.INDOR_METAL) return 260+forgeFrame;
        if(tile==Terrain.INDOR_DREAM) return 264+forgeFrame;
        if(tile==Terrain.CATACOMB_CRACKED) return 272;
        if(tile==Terrain.ALIEN_SHELF) return 274;
        if(tile>=Terrain.SAUCER_GLASS && tile<=Terrain.SAUCER_REMAINS) return 280+tile-Terrain.SAUCER_GLASS;
        if(tile>=Terrain.ELECTROMEN && tile<=Terrain.ENERGY_REMAINS) return 285+tile-Terrain.ELECTROMEN;
		int visual = DungeonTileSheet.directVisuals.get(tile, -1);
		if (visual != -1) {
			if (visual == DungeonTileSheet.FLOOR_DECO && Dungeon.level instanceof MiningLevel) {
				for (int i : PathFinder.NEIGHBOURS4) {
					if (map[pos + i] == Terrain.MINE_BOULDER) {
						visual = DungeonTileSheet.MINE_FLOOR_DECO_HEAVY;
						break;
					}
				}
			}
			return DungeonTileSheet.getVisualWithAlts(visual, pos);
		}

		if (tile == Terrain.WATER) {
			return DungeonTileSheet.stitchWaterTile(
					map[pos + PathFinder.CIRCLE4[0]],
					map[pos + PathFinder.CIRCLE4[1]],
					map[pos + PathFinder.CIRCLE4[2]],
					map[pos + PathFinder.CIRCLE4[3]]
			);

		} else if (tile == Terrain.CHASM) {
			return DungeonTileSheet.stitchChasmTile( pos > mapWidth ? map[pos - mapWidth] : -1);
		}

		if (!flat) {
			if ((DungeonTileSheet.doorTile(tile))) {
				return DungeonTileSheet.getRaisedDoorTile(tile, map[pos - mapWidth]);
			} else if (DungeonTileSheet.wallStitcheable(tile)){
				return DungeonTileSheet.getRaisedWallTile(
						tile,
						pos,
						(pos+1) % mapWidth != 0 ?   map[pos + 1] : -1,
						pos + mapWidth < size ?     map[pos + mapWidth] : -1,
						pos % mapWidth != 0 ?       map[pos - 1] : -1
						);
			} else if (tile == Terrain.STATUE) {
				return DungeonTileSheet.RAISED_STATUE;
			} else if (tile == Terrain.STATUE_SP) {
				return DungeonTileSheet.RAISED_STATUE_SP;
			} else if (tile == Terrain.REGION_DECO) {
				return DungeonTileSheet.RAISED_REGION_DECO;
			} else if (tile == Terrain.REGION_DECO_ALT) {
				return DungeonTileSheet.RAISED_REGION_DECO_ALT;
			} else if (tile == Terrain.MINE_CRYSTAL) {
				return DungeonTileSheet.getVisualWithAlts(
						DungeonTileSheet.RAISED_MINE_CRYSTAL_BLUE_1,
						pos);
			} else if (tile == Terrain.MINE_BOULDER) {
				return DungeonTileSheet.getVisualWithAlts(
						DungeonTileSheet.RAISED_MINE_BOULDER,
						pos);
			} else if (tile == Terrain.ALCHEMY) {
				return DungeonTileSheet.RAISED_ALCHEMY_POT;
			} else if (tile == Terrain.BARRICADE) {
				return DungeonTileSheet.RAISED_BARRICADE;
			} else if (tile == Terrain.HIGH_GRASS) {
				return DungeonTileSheet.getVisualWithAlts(
						DungeonTileSheet.RAISED_HIGH_GRASS,
						pos);
			} else if (tile == Terrain.FURROWED_GRASS) {
				return DungeonTileSheet.getVisualWithAlts(
						DungeonTileSheet.RAISED_FURROWED_GRASS,
						pos);
			} else {
				return DungeonTileSheet.NULL_TILE;
			}
		} else {
			return DungeonTileSheet.getVisualWithAlts(
					DungeonTileSheet.directFlatVisuals.get(tile),
					pos);
		}

	}

	public static Image tile(int pos, int tile ) {
		Image img = new Image( instance.texture );
		img.frame( instance.tileset.get( instance.getTileVisual( pos, tile, true ) ) );
		return img;
	}

	@Override
	protected boolean needsRender(int pos) {
		return super.needsRender(pos) && data[pos] != DungeonTileSheet.WATER;
	}
}
