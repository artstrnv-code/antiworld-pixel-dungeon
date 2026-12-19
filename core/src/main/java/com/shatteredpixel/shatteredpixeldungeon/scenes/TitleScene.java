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

package com.shatteredpixel.shatteredpixeldungeon.scenes;

import com.shatteredpixel.shatteredpixeldungeon.windows.WndMetaProgress;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Chrome;
import com.shatteredpixel.shatteredpixeldungeon.content.InterestingAccess;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.effects.BannerSprites;
import com.shatteredpixel.shatteredpixeldungeon.effects.Fireball;
import com.shatteredpixel.shatteredpixeldungeon.messages.Languages;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.services.news.News;
import com.shatteredpixel.shatteredpixeldungeon.services.updates.AvailableUpdateData;
import com.shatteredpixel.shatteredpixeldungeon.services.updates.Updates;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.ExitButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.IconButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.StyledButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.TitleBackground;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndSettings;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndVictoryCongrats;
import com.watabou.glwrap.Blending;
import com.watabou.input.PointerEvent;
import com.watabou.noosa.BitmapText;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.PointerArea;
import com.watabou.noosa.audio.Music;
import com.watabou.noosa.tweeners.Tweener;
import com.watabou.utils.ColorMath;
import com.watabou.utils.DeviceCompat;
import com.watabou.utils.GameMath;
import com.watabou.utils.RectF;

import java.util.Date;

public class TitleScene extends PixelScene {

	private Image title;
	private Fireball leftFB;
	private Fireball rightFB;
	private Image signs;

	private StyledButton btnPlay;
    private StyledButton btnInteresting;
	private StyledButton btnSupport;
	private StyledButton btnRankings;
	private StyledButton btnJournal;
	private StyledButton btnProgress;
	private StyledButton btnNews;
	private StyledButton btnChanges;
	private StyledButton btnSettings;
	private StyledButton btnAbout;
    private StyledButton btnStudio;

	private BitmapText version;
	private IconButton btnFade;
	private ExitButton btnExit;

	@Override
	public void create() {
		
		super.create();

		Music.INSTANCE.playTracks(
				new String[]{Assets.Music.THEME_1, Assets.Music.THEME_2},
				new float[]{1, 1},
				false);

		uiCamera.visible = false;
		
		int w = Camera.main.width;
		int h = Camera.main.height;

		RectF insets = getCommonInsets();

		TitleBackground BG = new TitleBackground( w, h );
		add( BG );

		w -= insets.left + insets.right;
		h -= insets.top + insets.bottom;

		title = BannerSprites.get( landscape() ? BannerSprites.Type.TITLE_LAND : BannerSprites.Type.TITLE_PORT);
		add( title );

		float topRegion = Math.max(title.height - 6, h*0.45f - 20);

		title.x = insets.left + (w - title.width()) / 2f;
		title.y = insets.top + 2 + (topRegion - title.height()) / 2f;

		align(title);

		if (landscape()){
			leftFB = placeTorch(title.x + 30, title.y + 35);
			rightFB = placeTorch(title.x + title.width - 30, title.y + 35);
		} else {
			leftFB = placeTorch(title.x + 16, title.y + 70);
			rightFB = placeTorch(title.x + title.width - 16, title.y + 70);
		}

		signs = new Image(BannerSprites.get( landscape() ? BannerSprites.Type.TITLE_GLOW_LAND : BannerSprites.Type.TITLE_GLOW_PORT)){
			private float time = 0;
			@Override
			public void update() {
				super.update();
				am = Math.max(0f, (float)Math.sin( time += Game.elapsed ));
				am = Math.min(am, title.am);
				if (time >= 1.5f*Math.PI) time = 0;
			}
			@Override
			public void draw() {
				Blending.setLightMode();
				super.draw();
				Blending.setNormalMode();
			}
		};
		signs.x = title.x + (title.width() - signs.width())/2f;
		signs.y = title.y;
		add( signs );

		final Chrome.Type GREY_TR = Chrome.Type.GREY_BUTTON_TR;
		
		btnPlay = new StyledButton(GREY_TR, Messages.get(this, "enter"), 10){
			@Override
			protected void onClick() {
				if (GamesInProgress.checkAll().size() == 0){
					GamesInProgress.selectedClass = null;
					GamesInProgress.curSlot = 1;
					ShatteredPixelDungeon.switchScene(HeroSelectScene.class);
				} else {
					ShatteredPixelDungeon.switchNoFade( StartScene.class );
				}
			}
			
		};
		btnPlay.icon(Icons.get(Icons.ENTER));
		add(btnPlay);
        btnInteresting = new StyledButton(GREY_TR, interestingLabel(), 7) {
            @Override protected void onClick() {
                InterestingAccess.toggle();
                refreshInterestingButton();
            }
        };
        add(btnInteresting);
        refreshInterestingButton();

		btnSupport = new StyledButton(GREY_TR, Messages.get(this,"content_editor"),6){@Override protected void onClick(){com.shatteredpixel.shatteredpixeldungeon.windows.WndContentEditor.open();}};
        btnSupport.visible=com.shatteredpixel.shatteredpixeldungeon.meta.MetaGame.isUnlocked(com.shatteredpixel.shatteredpixeldungeon.content.ParadiseContent.EDITOR);
		add(btnSupport);
		btnProgress = new StyledButton(GREY_TR, Messages.get(WndMetaProgress.class, "title"), 10){
            @Override protected void onClick() { WndMetaProgress.open(); }
        };
        btnProgress.icon(Icons.get(Icons.BADGES));
        add(btnProgress);

		btnRankings = new StyledButton(GREY_TR,Messages.get(this, "rankings")){
			@Override
			protected void onClick() {
				ShatteredPixelDungeon.switchNoFade( RankingsScene.class );
			}
		};
		btnRankings.icon(Icons.get(Icons.RANKINGS));
		add(btnRankings);
		Dungeon.daily = Dungeon.dailyReplay = false;

		btnJournal = new StyledButton(GREY_TR, Messages.get(this, "journal")){
			@Override
			protected void onClick() {
				ShatteredPixelDungeon.switchNoFade( JournalScene.class );
			}
		};
		btnJournal.icon(Icons.get(Icons.JOURNAL));
		add(btnJournal);

		btnNews = new StyledButton(GREY_TR, Messages.get(this, "apd_info")) {
            @Override protected void onClick() { ShatteredPixelDungeon.scene().addToFront(new com.shatteredpixel.shatteredpixeldungeon.windows.WndTitledMessage(Icons.INFO.get(), Messages.get(TitleScene.class, "apd_name"), Messages.get(TitleScene.class, "apd_description"))); }
        };
		btnNews.icon(Icons.get(Icons.INFO));
		add(btnNews);

		btnChanges = new StyledButton(GREY_TR,Messages.get(this,"changes")){@Override protected void onClick(){ChangesScene.changesSelected = 0; ShatteredPixelDungeon.switchNoFade(ChangesScene.class);}};
		btnChanges.icon(Icons.get(Icons.CHANGES));
		add(btnChanges);

		btnSettings = new SettingsButton(GREY_TR, Messages.get(this, "settings"));
		add(btnSettings);

		btnAbout = new StyledButton(GREY_TR, Messages.get(this, "about")){
			@Override
			protected void onClick() {
				ShatteredPixelDungeon.switchScene( AboutScene.class );
			}
		};
		btnAbout.icon(Icons.get(Icons.INFO));
		add(btnAbout);
		
		if(com.shatteredpixel.shatteredpixeldungeon.content.MusicStudio.available()){
            btnStudio=new StyledButton(GREY_TR,Messages.get(this,"studio"),6){@Override protected void onClick(){ShatteredPixelDungeon.scene().add(new com.shatteredpixel.shatteredpixeldungeon.windows.WndMusicStudio());}};
            btnStudio.icon(new Image("sprites/music_studio_icon.png"));add(btnStudio);
            topRegion=Math.max(title.height-6,topRegion-22);
        }
		// The two primary actions get their own visual weight.  Secondary
		// actions stay compact so the menu remains usable on small screens.
		final int PRIMARY_HEIGHT = 24;
		final int SECONDARY_HEIGHT = 18;
		final int BTN_HEIGHT = SECONDARY_HEIGHT;
		int reserved = SECONDARY_HEIGHT + (landscape() ? PRIMARY_HEIGHT : PRIMARY_HEIGHT * 2);
		reserved += landscape() ? SECONDARY_HEIGHT * 2
				: SECONDARY_HEIGHT * (btnSupport.visible ? 4 : 3);
		if (btnStudio != null) reserved += SECONDARY_HEIGHT;
		int gapCount = landscape() ? (btnStudio != null ? 5 : 4)
				: (btnStudio != null ? (btnSupport.visible ? 9 : 8) : (btnSupport.visible ? 8 : 7));
		int GAP = Math.max(2, (int)((h - topRegion - reserved) / (float)(gapCount + 1)));

		float buttonAreaWidth = landscape() ? PixelScene.MIN_WIDTH_L-6 : PixelScene.MIN_WIDTH_P-2;
		float btnAreaLeft = insets.left + (w - buttonAreaWidth) / 2f;
		if (landscape()) {
            // A hidden editor must not reserve a column in the main menu.
            float rowY = insets.top + topRegion + GAP + BTN_HEIGHT + GAP;
            float playWidth = (float) Math.floor(btnSupport.visible ? (buttonAreaWidth - 4) / 2f
                    : (buttonAreaWidth - 2) / 2f);
            btnPlay.setRect(btnAreaLeft, rowY, playWidth, PRIMARY_HEIGHT);
            if (btnSupport.visible) {
                float editorWidth = (buttonAreaWidth - playWidth - 4) / 2f;
                btnSupport.setRect(btnPlay.right() + 2, rowY, editorWidth, PRIMARY_HEIGHT);
            }
            float progressLeft = (btnSupport.visible ? btnSupport.right() : btnPlay.right()) + 2;
            btnProgress.setRect(progressLeft, rowY, btnAreaLeft + buttonAreaWidth - progressLeft, PRIMARY_HEIGHT);
            btnRankings.setRect(btnPlay.left(), btnPlay.bottom()+ GAP, (float) Math.floor((buttonAreaWidth - 4) / 3f), BTN_HEIGHT);
			btnJournal.setRect(btnRankings.right()+2, btnRankings.top(), btnRankings.width(), BTN_HEIGHT);
			btnNews.setRect(btnJournal.right()+2, btnJournal.top(), btnAreaLeft + buttonAreaWidth - btnJournal.right() - 2, BTN_HEIGHT);
			btnSettings.setRect(btnRankings.left(), btnRankings.bottom() + GAP, btnRankings.width(), BTN_HEIGHT);
			btnChanges.setRect(btnSettings.right()+2, btnSettings.top(), btnRankings.width(), BTN_HEIGHT);
			btnAbout.setRect(btnChanges.right()+2, btnSettings.top(), btnAreaLeft + buttonAreaWidth - btnChanges.right() - 2, BTN_HEIGHT);
		} else {
			btnPlay.setRect(btnAreaLeft, insets.top + topRegion+GAP+BTN_HEIGHT+GAP, buttonAreaWidth, PRIMARY_HEIGHT);
			align(btnPlay);
            float rowY = btnPlay.bottom() + GAP;
			btnProgress.setRect(btnPlay.left(), rowY, btnPlay.width(), PRIMARY_HEIGHT);
			rowY = btnProgress.bottom() + GAP;
			if (btnSupport.visible) {
				btnSupport.setRect(btnPlay.left(), rowY, btnPlay.width(), BTN_HEIGHT);
				rowY = btnSupport.bottom() + GAP;
			}
			btnRankings.setRect(btnPlay.left(), rowY, (btnPlay.width()/2)-1, BTN_HEIGHT);
			btnJournal.setRect(btnRankings.right()+2, btnRankings.top(), btnRankings.width(), BTN_HEIGHT);
			btnNews.setRect(btnRankings.left(), btnRankings.bottom()+ GAP, btnRankings.width(), BTN_HEIGHT);
			btnChanges.setRect(btnNews.right()+2, btnNews.top(), btnNews.width(), BTN_HEIGHT);
			btnSettings.setRect(btnNews.left(), btnNews.bottom()+GAP, btnRankings.width(), BTN_HEIGHT);
			btnAbout.setRect(btnSettings.right()+2, btnSettings.top(), btnSettings.width(), BTN_HEIGHT);
		}

		btnInteresting.setRect(btnAreaLeft, insets.top+topRegion+GAP, buttonAreaWidth, BTN_HEIGHT);
		if(btnStudio!=null)btnStudio.setRect(btnAreaLeft,btnAbout.bottom()+2,buttonAreaWidth, BTN_HEIGHT);
		version = new BitmapText( "v" + Game.version, pixelFont);
		version.measure();
		version.hardlight( 0x888888 );
		version.x = insets.left + w - version.width() - (DeviceCompat.isDesktop() ? 4 : 8);
		version.y = insets.top + h - version.height() - (DeviceCompat.isDesktop() ? 2 : 4);
		add( version );

		btnFade = new IconButton(Icons.CHEVRON.get()){
			@Override
			protected void onClick() {
				enable(false);
				parent.add(new Tweener(parent, 0.5f) {
					@Override
					protected void updateValues(float progress) {
						if (!btnFade.active) {
							uiAlpha = 1 - progress;
							updateFade();
						}
					}
				});
			}
		};
		btnFade.icon().originToCenter();
		btnFade.icon().angle = 180f;
		btnFade.setRect(btnStudio==null?btnAreaLeft + (buttonAreaWidth-16)/2:insets.left, camera.main.height - 16 - insets.bottom, 16, 16);
		add(btnFade);

		PointerArea fadeResetter = new PointerArea(0, 0, Camera.main.width, Camera.main.height){
			@Override
			public boolean onSignal(PointerEvent event) {
				if (event != null && event.type == PointerEvent.Type.UP && !btnPlay.active){
					parent.add(new Tweener(parent, 0.5f) {
						@Override
						protected void updateValues(float progress) {
							uiAlpha = progress;
							updateFade();
							if (progress >= 1){
								btnFade.enable(true);
							}
						}
					});
				}
				return false;
			}
		};
		add(fadeResetter);

		if (DeviceCompat.isDesktop()) {
			btnExit = new ExitButton();
			btnExit.setPos( w - btnExit.width(), 0 );
			add( btnExit );
		}

		Badges.loadGlobal();
		if (Badges.isUnlocked(Badges.Badge.VICTORY) && !SPDSettings.victoryNagged()) {
			SPDSettings.victoryNagged(true);
			// APD: no upstream support prompt.
		}

        fadeIn();
        if (SPDSettings.apdPlayerName().isEmpty()) promptAPDName();
    }
    private void promptAPDName(){
        add(new com.shatteredpixel.shatteredpixeldungeon.windows.WndTextInput("Имя героя / Hero name",null,"",32,false,"OK",null){
            @Override public void onSelect(boolean positive,String value){
                if(positive&&!value.trim().isEmpty())SPDSettings.apdPlayerName(value.trim());else promptAPDName();
            }
        });
    }

	private float uiAlpha;

	public void updateFade() {
		float alpha = GameMath.gate(0f, uiAlpha, 1f);

		title.am = alpha;
		leftFB.am = alpha;
		rightFB.am = alpha;
		//signs.am = alpha; handles this itself

		btnInteresting.enable(alpha != 0);btnInteresting.alpha(alpha);
        btnPlay.enable(alpha != 0);
		btnSupport.enable(alpha != 0);
		btnProgress.enable(alpha != 0);
		btnRankings.enable(alpha != 0);
		btnJournal.enable(alpha != 0);
		btnNews.enable(alpha != 0);
		btnChanges.enable(alpha != 0);
		btnSettings.enable(alpha != 0);
		btnAbout.enable(alpha != 0);
        if(btnStudio!=null){btnStudio.enable(alpha!=0);btnStudio.alpha(alpha);}

		btnPlay.alpha(alpha);
		btnSupport.alpha(alpha);
		btnProgress.alpha(alpha);
		btnRankings.alpha(alpha);
		btnJournal.alpha(alpha);
		btnNews.alpha(alpha);
		btnChanges.alpha(alpha);
		btnSettings.alpha(alpha);
		btnAbout.alpha(alpha);

		version.alpha(alpha);
		btnFade.icon().alpha(alpha);
		if (btnExit != null){
			btnExit.enable(alpha != 0);
			btnExit.icon().alpha(alpha);
		}

	}

	private Fireball placeTorch(float x, float y ) {
		Fireball fb = new Fireball();
		fb.x = x - fb.width()/2f;
		fb.y = y - fb.height();

		align(fb);
		add( fb );
		return fb;
	}

    private String interestingLabel(){
        return Messages.get(TitleScene.class, InterestingAccess.enabled() ? "interesting_on" : "interesting_off");
    }

    /** Refresh from the persisted setting, both on entry and after each toggle. */
    private void refreshInterestingButton() {
        boolean enabled = InterestingAccess.enabled();
        btnInteresting.text(interestingLabel());
        btnInteresting.icon(enabled ? Icons.get(Icons.CHECKED) : null);
        btnInteresting.textColor(enabled ? 0xB6DC91 : 0xFFFFFF);
    }

	private static class NewsButton extends StyledButton {

		public NewsButton(Chrome.Type type, String label ){
			super(type, label);
			if (SPDSettings.news()) News.checkForNews();
		}

		int unreadCount = -1;

		@Override
		public void update() {
			super.update();

			if (unreadCount == -1 && News.articlesAvailable()){
				long lastRead = SPDSettings.newsLastRead();
				if (lastRead == 0){
					if (News.articles().get(0) != null) {
						SPDSettings.newsLastRead(News.articles().get(0).date.getTime());
					}
				} else {
					unreadCount = News.unreadArticles(new Date(SPDSettings.newsLastRead()));
					if (unreadCount > 0) {
						unreadCount = Math.min(unreadCount, 9);
						text(text() + "(" + unreadCount + ")");
					}
				}
			}

			if (unreadCount > 0){
				textColor(ColorMath.interpolate( 0xFFFFFF, Window.SHPX_COLOR, 0.5f + (float)Math.sin(Game.timeTotal*5)/2f));
			}
		}

		@Override
		protected void onClick() {
			super.onClick();
			ShatteredPixelDungeon.switchNoFade( NewsScene.class );
		}
	}

	private static class ChangesButton extends StyledButton {

		public ChangesButton( Chrome.Type type, String label ){
			super(type, label);
			if (SPDSettings.updates()) Updates.checkForUpdate();
		}

		boolean updateShown = false;

		@Override
		public void update() {
			super.update();

			if (!updateShown && Updates.updateAvailable()){
				updateShown = true;
				text(Messages.get(TitleScene.class, "update"));
			}

			if (updateShown){
				textColor(ColorMath.interpolate( 0xFFFFFF, Window.SHPX_COLOR, 0.5f + (float)Math.sin(Game.timeTotal*5)/2f));
			}
		}

		@Override
		protected void onClick() {
			if (Updates.updateAvailable()){
				AvailableUpdateData update = Updates.updateData();

				ShatteredPixelDungeon.scene().addToFront( new WndOptions(
						Icons.get(Icons.CHANGES),
						update.versionName == null ? Messages.get(this,"title") : Messages.get(this,"versioned_title", update.versionName),
						update.desc == null ? Messages.get(this,"desc") : update.desc,
						Messages.get(this,"update"),
						Messages.get(this,"changes")
				) {
					@Override
					protected void onSelect(int index) {
						if (index == 0) {
							Updates.launchUpdate(Updates.updateData());
						} else if (index == 1){
							ChangesScene.changesSelected = 0;
							ShatteredPixelDungeon.switchNoFade( ChangesScene.class );
						}
					}
				});

			} else {
				ChangesScene.changesSelected = 0;
				ShatteredPixelDungeon.switchNoFade( ChangesScene.class );
			}
		}

	}

	private static class SettingsButton extends StyledButton {

		public SettingsButton( Chrome.Type type, String label ){
			super(type, label);
			if (Messages.lang().status() == Languages.Status.X_UNFINISH){
				icon(Icons.get(Icons.LANGS));
				icon.hardlight(1.5f, 0, 0);
			} else {
				icon(Icons.get(Icons.PREFS));
			}
		}

		@Override
		public void update() {
			super.update();

			if (Messages.lang().status() == Languages.Status.X_UNFINISH){
				textColor(ColorMath.interpolate( 0xFFFFFF, CharSprite.NEGATIVE, 0.5f + (float)Math.sin(Game.timeTotal*5)/2f));
			}
		}

		@Override
		protected void onClick() {
			if (Messages.lang().status() == Languages.Status.X_UNFINISH){
				WndSettings.last_index = 5;
			}
			ShatteredPixelDungeon.scene().add(new WndSettings());
		}
	}

	private static class SupportButton extends StyledButton{

		public SupportButton( Chrome.Type type, String label ){
			super(type, label, 6);
			multiline = true;
			icon(Icons.get(Icons.GOLD));
			textColor(Window.TITLE_COLOR);
		}

		@Override
		protected void onClick() {
			ShatteredPixelDungeon.switchNoFade(SupporterScene.class);
		}
	}
}
