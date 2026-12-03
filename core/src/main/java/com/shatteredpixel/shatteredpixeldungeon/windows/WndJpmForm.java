// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.windows;

import com.shatteredpixel.shatteredpixeldungeon.jpm.JpmWindowLibrary;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.*;
import com.watabou.noosa.ui.Component;
import java.util.function.Consumer;

/** Native scrollable window built from a J+- form. No user-defined Java code. */
public final class WndJpmForm extends Window {
    public WndJpmForm(JpmWindowLibrary.Form form,Consumer<JpmWindowLibrary.Control> select,String closeLabel){
        int width=Math.min(170,Math.max(100,PixelScene.uiCamera.width-24));
        RenderedTextBlock title=PixelScene.renderTextBlock(form.title(),9);
        title.maxWidth(width-4);title.hardlight(TITLE_COLOR);title.setPos(2,2);add(title);
        int top=(int)Math.ceil(title.bottom())+3;
        Component content=new Component();ScrollPane pane=new ScrollPane(content);add(pane);
        float y=0;
        for(JpmWindowLibrary.Control c:form.controls()){
            if(c.kind==JpmWindowLibrary.Kind.LABEL){
                RenderedTextBlock label=PixelScene.renderTextBlock(c.caption(),7);label.maxWidth(width-6);label.setPos(2,y+1);content.add(label);y=label.bottom()+3;
            }else{
                String value=c.value();if(value.length()>48)value=value.substring(0,48)+"…";
                String caption=c.kind==JpmWindowLibrary.Kind.INPUT?c.caption()+": "+value:c.caption();
                RedButton button=new RedButton(caption){@Override protected void onClick(){hide();select.accept(c);}};
                button.multiline=true;button.enable(c.kind==JpmWindowLibrary.Kind.INPUT||c.hasAction());
                content.add(button);button.setRect(0,y,width-4,20);y=button.bottom()+2;
            }
        }
        content.setSize(width-4,Math.max(1,y));
        int body=Math.min(Math.max(1,(int)Math.ceil(y)),Math.max(32,PixelScene.uiCamera.height-top-42));
        RedButton close=new RedButton(closeLabel){@Override protected void onClick(){hide();}};add(close);
        resize(width,top+body+21);pane.setRect(0,top,width,body);close.setRect(0,top+body+2,width,18);
    }
}
