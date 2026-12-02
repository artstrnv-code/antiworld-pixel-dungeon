// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.windows;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.*;
import com.shatteredpixel.shatteredpixeldungeon.sprites.*;
import com.watabou.noosa.ui.Component;
/** Permanent APD recipe reference, independent of the native alchemy guide. */
public class WndGreatAlchemyNotes extends Window {
    public WndGreatAlchemyNotes(){
        int width=PixelScene.landscape()?204:120,height=PixelScene.landscape()?115:164;
        resize(width,height);
        IconTitle title=new IconTitle(new ItemSprite(ItemSpriteSheet.GREAT_CAULDRON),Messages.get(WndJournal.class,"great_notes"));
        title.setRect(0,0,width,0);add(title);
        ScrollPane pane=new ScrollPane(new Component());add(pane);
        RenderedTextBlock text=PixelScene.renderTextBlock(6);text.text(Messages.get(WndJournal.class,"great_recipes")+com.shatteredpixel.shatteredpixeldungeon.content.AlchemyGuideAPI.notes(),width-4);
        text.setPos(1,1);pane.content().add(text);pane.content().setSize(width,(int)text.bottom()+3);
        pane.setRect(0,title.bottom()+3,width,height-title.bottom()-3);
    }
}
