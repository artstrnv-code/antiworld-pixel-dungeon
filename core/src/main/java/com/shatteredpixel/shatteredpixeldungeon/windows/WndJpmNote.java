// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.windows;

import com.shatteredpixel.shatteredpixeldungeon.journal.Document;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.*;
import com.watabou.noosa.ui.Component;

/** Longer code notes need vertical scrolling on small mobile screens. */
public final class WndJpmNote extends Window {
    public WndJpmNote(String page) { this(Document.JPM_ENGINEER, page); }
    public WndJpmNote(Document doc, String page) {
        int width = PixelScene.landscape() ? 204 : 120;
        int height = PixelScene.landscape() ? 115 : 164;
        resize(width, height);
        IconTitle title = new IconTitle(doc.pageSprite(page), doc.pageTitle(page));
        title.setRect(0, 0, width, 0);
        add(title);
        ScrollPane pane = new ScrollPane(new Component());
        add(pane);
        RenderedTextBlock text = PixelScene.renderTextBlock(6);
        text.setHightlighting(false);
        text.text(doc.pageBody(page), width - 4);
        text.setPos(1, 1);
        pane.content().add(text);
        // A long method path may be wider than the viewport. Allow horizontal scrolling too.
        pane.content().setSize(Math.max(width, (int) Math.ceil(text.width()) + 4), (int) text.bottom() + 3);
        pane.setRect(0, title.bottom() + 3, width, height - title.bottom() - 3);
    }
}
