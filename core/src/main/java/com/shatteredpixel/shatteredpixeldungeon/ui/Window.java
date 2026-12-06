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

import com.shatteredpixel.shatteredpixeldungeon.Chrome;
import com.shatteredpixel.shatteredpixeldungeon.SPDAction;
import com.shatteredpixel.shatteredpixeldungeon.effects.ShadowBox;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.watabou.input.KeyBindings;
import com.watabou.input.KeyEvent;
import com.watabou.input.PointerEvent;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.NinePatch;
import com.watabou.noosa.PointerArea;
import com.watabou.utils.PlatformSupport;
import com.watabou.utils.Point;
import com.watabou.utils.RectF;
import com.watabou.utils.Signal;

public class Window extends Group implements Signal.Listener<KeyEvent> {

	protected int width;
	protected int height;

	protected int xOffset;
	protected int yOffset;
	
	protected PointerArea blocker;
	protected ShadowBox shadow;
	protected NinePatch chrome;

    private boolean pinned;
    private PointerArea dragHeader;
    private float dragStartX, dragStartY, holdTime;
    private int dragOffsetX, dragOffsetY;
    private boolean dragged;

    /** Opt-in only for informational windows; modal dialogs stay modal. */
    public final boolean isPinned(){ return pinned; }
    protected void onPinnedChanged(boolean pinned) { }

    public final void setPinned(boolean value){
        if (dragHeader == null || pinned == value) return;
        pinned = value;
        // A pinned window consumes clicks only inside its own frame.
        blocker.target = pinned ? chrome : blocker;
        if (!pinned && parent != null){
            parent.bringToFront(this);
            prioritizePointerTree();
            KeyEvent.removeKeyListener(this);
            KeyEvent.addKeyListener(this);
        }
        onPinnedChanged(pinned);
    }

    protected final void enableFloating(float headerWidth, float headerHeight){
        if (dragHeader != null) return;
        dragHeader = new PointerArea(0, 0, headerWidth, headerHeight){
            @Override protected void onPointerDown(PointerEvent e){
                dragStartX = e.current.x; dragStartY = e.current.y;
                dragOffsetX = xOffset; dragOffsetY = yOffset;
                dragged = false; holdTime = 0;
            }
            @Override protected void onDrag(PointerEvent e){
                if (e.button == PointerEvent.RIGHT || e.button == PointerEvent.MIDDLE) return;
                float dx = e.current.x-dragStartX, dy = e.current.y-dragStartY;
                if (!dragged && Math.abs(dx)+Math.abs(dy) < 2*Window.this.camera.zoom) return;
                dragged = true;
                offset(dragOffsetX + Math.round(dx/Window.this.camera.zoom),
                       dragOffsetY + Math.round(dy/Window.this.camera.zoom));
                clampFloatingOffset();
            }
            @Override protected void onClick(PointerEvent e){
                if (!dragged && (e.button == PointerEvent.RIGHT ||
                    (!com.watabou.utils.DeviceCompat.isDesktop() && holdTime >= 0.5f))) {
                    setPinned(!pinned);
                }
            }
            @Override public void update(){
                if (curEvent != null) holdTime += Game.elapsed;
            }
            @Override public boolean onSignal(PointerEvent e){
                // Retain the pointer until release even outside the moving header.
                boolean captured = curEvent != null && (e == null || e == curEvent);
                if (e == null && captured){ onDrag(curEvent); return true; }
                return super.onSignal(e) || captured;
            }
        };
        dragHeader.camera = camera;
        add(dragHeader);
        // Put the header catcher below actual controls (journal button, buff icons, etc.).
        members.remove(dragHeader);
        members.add(members.indexOf(chrome)+1, dragHeader);
        prioritizePointerTree();
    }

    /** Rebuild content without recreating the window camera or changing the pin state. */
    protected final void clearFloatingContent(){
        for (com.watabou.noosa.Gizmo g : new java.util.ArrayList<>(members)){
            if (g != null && g != blocker && g != shadow && g != chrome){
                remove(g);
                g.destroy();
            }
        }
        dragHeader = null;
    }

    protected final void finishFloatingRefresh(){
        clampFloatingOffset();
        if (parent instanceof com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene)
            com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene.refreshWindowPointerOrder();
    }

    private void clampFloatingOffset(){
        RectF insets = Game.platform.getSafeInsets(PlatformSupport.INSET_BLK);
        float zoom = camera.zoom;
        // Keep the header reachable even if a long description exceeds screen height.
        int left = (int)insets.left, top = (int)insets.top;
        int right = Math.max(left, (int)(Game.width-insets.right-camera.screenWidth()));
        int bottom = Math.max(top, (int)(Game.height-insets.bottom-Math.min(camera.screenHeight(),24*zoom)));
        int nx = Math.max(left, Math.min(right,camera.x));
        int ny = Math.max(top, Math.min(bottom,camera.y));
        offset(xOffset+Math.round((nx-camera.x)/zoom), yOffset+Math.round((ny-camera.y)/zoom));
    }


	public static final int WHITE = 0xFFFFFF;
	public static final int TITLE_COLOR = 0xFFFF44;
	public static final int SHPX_COLOR = 0x33BB33;
	
	public Window() {
		this( 0, 0, Chrome.get( Chrome.Type.WINDOW ) );
	}
	
	public Window( int width, int height ) {
		this( width, height, Chrome.get( Chrome.Type.WINDOW ) );
	}

	public Window( int width, int height, NinePatch chrome ) {
		super();
		
		blocker = new PointerArea( 0, 0, PixelScene.uiCamera.width, PixelScene.uiCamera.height ) {
			@Override
			protected void onClick( PointerEvent event ) {
				if (!pinned && Window.this.parent != null && !Window.this.chrome.overlapsScreenPoint(
					(int) event.current.x,
					(int) event.current.y )) {
					
					onBackPressed();
				}
			}
		};
		blocker.camera = PixelScene.uiCamera;
		add( blocker );
		
		this.chrome = chrome;

		this.width = width;
		this.height = height;

		shadow = new ShadowBox();
		shadow.am = 0.5f;
		shadow.camera = PixelScene.uiCamera.visible ?
				PixelScene.uiCamera : Camera.main;
		add( shadow );

		chrome.x = -chrome.marginLeft();
		chrome.y = -chrome.marginTop();
		chrome.size(
			width - chrome.x + chrome.marginRight(),
			height - chrome.y + chrome.marginBottom() );
		add( chrome );

		RectF insets = Game.platform.getSafeInsets(PlatformSupport.INSET_BLK);
		int screenW = (int)(Game.width - insets.left - insets.right);
		int screenH = (int)(Game.height - insets.top - insets.bottom);
		
		camera = new Camera( 0, 0,
			(int)chrome.width,
			(int)chrome.height,
			PixelScene.defaultZoom );
		camera.x = (int)(insets.left + (screenW - camera.width * camera.zoom) / 2);
		camera.y = (int)(insets.top + (screenH - camera.height * camera.zoom) / 2);
		camera.y -= yOffset * camera.zoom;
		camera.scroll.set( chrome.x, chrome.y );
		Camera.add( camera );

		shadow.boxRect(
				camera.x / camera.zoom,
				camera.y / camera.zoom,
				chrome.width(), chrome.height );

		KeyEvent.addKeyListener( this );
	}
	
	public void resize( int w, int h ) {
		this.width = w;
		this.height = h;
		
		chrome.size(
			width + chrome.marginHor(),
			height + chrome.marginVer() );
		
		camera.resize( (int)chrome.width, (int)chrome.height );

		RectF insets = Game.platform.getSafeInsets(PlatformSupport.INSET_BLK);
		int screenW = (int)(Game.width - insets.left - insets.right);
		int screenH = (int)(Game.height - insets.top - insets.bottom);

		camera.x = (int)(screenW - camera.screenWidth()) / 2;
		camera.x += insets.left;
		camera.x += xOffset * camera.zoom;

		camera.y = (int)(screenH - camera.screenHeight()) / 2;
		camera.y += insets.top;
		camera.y += yOffset * camera.zoom;

		shadow.boxRect( camera.x / camera.zoom, camera.y / camera.zoom, chrome.width(), chrome.height );
	}

	public Point getOffset(){
		return new Point(xOffset, yOffset);
	}

	public final void offset( Point offset ){
		offset(offset.x, offset.y);
	}

	//windows with scroll panes will likely need to override this and refresh them when offset changes
	public void offset( int xOffset, int yOffset ){
		camera.x -= this.xOffset * camera.zoom;
		this.xOffset = xOffset;
		camera.x += xOffset * camera.zoom;

		camera.y -= this.yOffset * camera.zoom;
		this.yOffset = yOffset;
		camera.y += yOffset * camera.zoom;

		shadow.boxRect( camera.x / camera.zoom, camera.y / camera.zoom, chrome.width(), chrome.height );
	}

	//ensures the window, with offset, does not go beyond a given margin
	public void boundOffsetWithMargin( int margin ){
		float x = camera.x / camera.zoom;
		float y = camera.y / camera.zoom;

		Camera sceneCam = PixelScene.uiCamera.visible ? PixelScene.uiCamera : Camera.main;

		int newXOfs = xOffset;
		if (newXOfs != 0) {
			if (x < margin) {
				newXOfs += margin - x;
			} else if (x + camera.width > sceneCam.width - margin) {
				newXOfs += (sceneCam.width - margin) - (x + camera.width);
			}
		}

		int newYOfs = yOffset;
		if (newYOfs != 0) {
			if (y < margin) {
				newYOfs += margin - y;
			} else if (y + camera.height > sceneCam.height - margin) {
				newYOfs += (sceneCam.height - margin) - (y + camera.height);
			}
		}

		offset(newXOfs, newYOfs);
	}
	
	public void hide() {
		if (parent != null) {
			parent.erase(this);
		}
		destroy();
	}
	
	@Override
	public void destroy() {
		super.destroy();
		
		Camera.remove( camera );
		KeyEvent.removeKeyListener( this );
	}

	@Override
	public boolean onSignal( KeyEvent event ) {
        if (pinned) return false;
		if (event.pressed) {
			if (KeyBindings.getActionForKey( event ) == SPDAction.BACK
				|| KeyBindings.getActionForKey( event ) == SPDAction.WAIT){
				onBackPressed();
			}
		}
		
		return true;
	}
	
	public void onBackPressed() {
		hide();
	}

}
