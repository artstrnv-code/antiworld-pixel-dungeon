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

package com.shatteredpixel.shatteredpixeldungeon.windows;

import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.ItemSlot;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;

public class WndInfoItem extends Window {
	
	private static final float GAP	= 2;

	private static final int WIDTH_MIN = 120;
	private static final int WIDTH_MAX = 220;

	// Only one unpinned item inspection window; pinned overlays are independent.
	private static WndInfoItem INSTANCE;

	public WndInfoItem( Heap heap ) {

		super();

		if (INSTANCE != null && !INSTANCE.isPinned()){
			INSTANCE.hide();
		}
		INSTANCE = this;

		if (heap.type == Heap.Type.HEAP) {
			fillFields( heap.peek() );

		} else {
			fillFields( heap );

		}
	}
	
	public WndInfoItem( Item item ) {
		super();

		if (INSTANCE != null && !INSTANCE.isPinned()){
			INSTANCE.hide();
		}
		INSTANCE = this;
		
		fillFields( item );
	}

    @Override protected void onPinnedChanged(boolean pinned){
        if (pinned && INSTANCE == this) INSTANCE = null;
        else if (!pinned) INSTANCE = this;
    }

    protected final void refreshItemContent(Item item){
        clearFloatingContent();
        fillFields(item);
    }

	@Override
	public void destroy() {
		super.destroy();
		if (INSTANCE == this){
			INSTANCE = null;
		}
	}

	private void fillFields(Heap heap ) {
		
		IconTitle titlebar = new IconTitle( heap );
		titlebar.color( TITLE_COLOR );
		
		RenderedTextBlock txtInfo = PixelScene.renderTextBlock( heap.info(), 6 );

		layoutFields(titlebar, txtInfo);
	}
	
	private void fillFields( Item item ) {
		
		int color = TITLE_COLOR;
		if (!com.shatteredpixel.shatteredpixeldungeon.items.ItemAppearanceAPI.hidden(item) && item.levelKnown && item.level() > 0) {
			color = ItemSlot.UPGRADED;
		} else if (!com.shatteredpixel.shatteredpixeldungeon.items.ItemAppearanceAPI.hidden(item) && item.levelKnown && item.level() < 0) {
			color = ItemSlot.DEGRADED;
		}

		IconTitle titlebar = new IconTitle( item );
		titlebar.color( color );
		
		RenderedTextBlock txtInfo = PixelScene.renderTextBlock(itemDescription(item), 6);
		
		layoutFields(titlebar, txtInfo);
	}

    protected static String itemDescription(Item item){
        if(com.shatteredpixel.shatteredpixeldungeon.items.ItemAppearanceAPI.hidden(item))return com.shatteredpixel.shatteredpixeldungeon.items.ItemAppearanceAPI.info(item);
        return item.info()+com.shatteredpixel.shatteredpixeldungeon.actors.hero.HereticAPI.effectInfo(item)
            +(item instanceof com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Artifact
                ? com.shatteredpixel.shatteredpixeldungeon.items.artifacts.ArtifactAPI.description((com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Artifact)item) : "");
    }

	private void layoutFields(IconTitle title, RenderedTextBlock info){
		int width = WIDTH_MIN;

		info.maxWidth(width);

		//window can go out of the screen on landscape, so widen it as appropriate
		while (PixelScene.landscape()
				&& info.height() > 100
				&& width < WIDTH_MAX){
			width += 20;
			info.maxWidth(width);
		}

		//leaves some space to add the journal button in WndUseItem. This is messy I know.
		if (this instanceof WndUseItem){
			title.setRect( 0, 0, width-16, 0 );
		} else {
			title.setRect( 0, 0, width, 0 );
		}
		add( title );

		info.setPos(title.left(), title.bottom() + GAP);
		add( info );

		resize( width, (int)(info.bottom() + 2) );
        enableFloating(title.width(), Math.min(16, title.height()));
	}
}
