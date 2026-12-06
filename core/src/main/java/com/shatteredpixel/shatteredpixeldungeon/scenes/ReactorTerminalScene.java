// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.scenes;
import com.watabou.noosa.*;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
/** Fictional root shell; nothing here executes or deletes anything. */
public class ReactorTerminalScene extends PixelScene {
    private static final String[] MESSAGES={"Привет","похоже, что-то пошло не так","мир ускорился настолько, что все сбросилось","ваши сохранения потеряны, сорян(("};
    private RenderedTextBlock terminal;private String script;private float time;private int last=-1;private boolean lastCursor;
    @Override public void create(){super.create();ColorBlock black=new ColorBlock(uiCamera.width,uiCamera.height,0xFF080B08);black.camera=uiCamera;add(black);
        StringBuilder b=new StringBuilder();for(String line:MESSAGES)b.append("root@andro:~# echo \"").append(line).append("\"\n").append(line).append("\n");script=b.append("root@andro:~# ").toString();
        terminal=renderTextBlock(8);terminal.camera=uiCamera;terminal.hardlight(0x91D591);terminal.maxWidth(uiCamera.width-12);terminal.setPos(6,8);add(terminal);
    }
    @Override public void update(){super.update();time+=Game.elapsed;int end=Math.min(script.length(),(int)(time*40));boolean cursor=time%1f<.5f;if(end!=last||cursor!=lastCursor){last=end;lastCursor=cursor;terminal.text(script.substring(0,end)+(cursor?"_":""),uiCamera.width-12);}}
    @Override protected void onBackPressed(){Game.instance.finish();}
}
