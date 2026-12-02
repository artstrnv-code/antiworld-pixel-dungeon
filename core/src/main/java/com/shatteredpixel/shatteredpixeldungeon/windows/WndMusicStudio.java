package com.shatteredpixel.shatteredpixeldungeon.windows;
import com.shatteredpixel.shatteredpixeldungeon.*;
import com.shatteredpixel.shatteredpixeldungeon.content.MusicStudio;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.*;
import com.watabou.noosa.audio.Music;
/** Paged collection: locked records are visible but cannot be played. */
public class WndMusicStudio extends Window {
 private int page;private boolean paging;
 private static final int PAGE=4;
 public WndMusicStudio(){this(0);}
 private WndMusicStudio(int page){this.page=page;int width=120;float y=2;
  RenderedTextBlock title=PixelScene.renderTextBlock(Messages.get(this,"title")+" "+MusicStudio.count()+"/"+MusicStudio.TRACKS.length,8);title.maxWidth(width-4);title.setPos(2,y);add(title);y=title.bottom()+3;
  for(int i=page*PAGE;i<Math.min(MusicStudio.TRACKS.length,(page+1)*PAGE);i++){final int track=i;boolean unlocked=MusicStudio.unlocked(i);RedButton button=new RedButton(MusicStudio.title(i),6){@Override protected void onClick(){Music.INSTANCE.play(MusicStudio.path(track),true);}};button.multiline=true;button.icon(new ItemSprite(MusicStudio.icon(i)));button.enable(unlocked);button.setRect(1,y,width-2,26);add(button);y+=27;}
  RedButton prev=new RedButton("<"){@Override protected void onClick(){turn(-1);}};prev.setRect(1,y,26,16);prev.enable(page>0);add(prev);
  RedButton stop=new RedButton(Messages.get(this,"stop"),6){@Override protected void onClick(){Music.INSTANCE.stop();}};stop.setRect(29,y,width-58,16);add(stop);
  RedButton next=new RedButton(">"){@Override protected void onClick(){turn(1);}};next.setRect(width-27,y,26,16);next.enable((page+1)*PAGE<MusicStudio.TRACKS.length);add(next);resize(width,(int)y+18);
 }
 private void turn(int delta){paging=true;hide();ShatteredPixelDungeon.scene().add(new WndMusicStudio(page+delta));}
 @Override public void hide(){super.hide();if(!paging)Music.INSTANCE.playTracks(new String[]{Assets.Music.THEME_1,Assets.Music.THEME_2},new float[]{1,1},false);}
}
