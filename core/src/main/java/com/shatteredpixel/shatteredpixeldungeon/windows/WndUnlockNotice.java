// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.windows;
import com.shatteredpixel.shatteredpixeldungeon.content.Alpha71;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.*;
import com.shatteredpixel.shatteredpixeldungeon.ui.*;
import com.watabou.noosa.Game;
public class WndUnlockNotice extends Window {
    private float remaining=3f;
    public WndUnlockNotice(String id){
        int width=120;
        String title=Messages.get(WndMetaProgress.class,"unlock_"+id);
        if(Messages.NO_TEXT_FOUND.equals(title))title=id;
        int separator=title.indexOf(" — ");if(separator>=0)title=title.substring(0,separator);
        RenderedTextBlock name=PixelScene.renderTextBlock(title,8);name.maxWidth(width-4);name.setPos((width-name.width())/2,3);add(name);
        com.watabou.noosa.Image icon;
        if(id.equals(com.shatteredpixel.shatteredpixeldungeon.content.BonusRegionAPI.TANKS))icon=new com.watabou.noosa.Image("interfaces/unlock_settling_tanks.png");
        else if(id.equals(com.shatteredpixel.shatteredpixeldungeon.content.BonusRegionAPI.FLESH))icon=new com.watabou.noosa.Image("interfaces/unlock_pulsating_place.png");
        else icon=new ItemSprite(Alpha71.ICONS.getOrDefault(id,ItemSpriteSheet.MISSING_ITEM));icon.x=(width-16)/2f;icon.y=name.bottom()+5;add(icon);
        RenderedTextBlock footer=PixelScene.renderTextBlock(Messages.get(this,"footer"),7);footer.maxWidth(width-4);footer.setPos((width-footer.width())/2,icon.y+21);add(footer);resize(width,(int)footer.bottom()+4);
    }
    @Override public void update(){ super.update();remaining-=Game.elapsed;if(remaining<=0)hide(); }
}
