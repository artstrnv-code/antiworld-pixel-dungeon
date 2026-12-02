// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.desktop;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.PixmapIO;
import com.badlogic.gdx.files.FileHandle;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.watabou.utils.PlatformSupport;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** Capture the real rendered framebuffer without a focus change or game action. */
public class DesktopForkGame extends ShatteredPixelDungeon {
    public DesktopForkGame(PlatformSupport platform) { super(platform); }
    @Override public void render() {
        boolean capture=Gdx.input.isKeyJustPressed(Input.Keys.F12);
        super.render();
        if (!capture) return;
        Pixmap pixels=null;
        try {
            pixels=Pixmap.createFromFrameBuffer(0,0,Gdx.graphics.getBackBufferWidth(),Gdx.graphics.getBackBufferHeight());
            FileHandle dir=Gdx.files.local("screenshots"); dir.mkdirs();
            String name="SPD_"+LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss_SSS"))+".png";
            FileHandle out=dir.child(name);
            PixmapIO.writePNG(out,pixels,6,true);
            System.out.println("[SCREENSHOT] "+out.file().getAbsolutePath());
        } catch(Exception ex) { ShatteredPixelDungeon.reportException(ex); }
        finally { if(pixels!=null)pixels.dispose(); }
    }
}
