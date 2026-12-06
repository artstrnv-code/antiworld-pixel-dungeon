// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.items.journal;

import com.shatteredpixel.shatteredpixeldungeon.journal.Document;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

/** A physical page; discovery and reading are handled by the existing journal. */
public class JpmNotePage extends DocumentPage {
    { image = ItemSpriteSheet.CAVES_PAGE; }
    @Override public Document document() { return Document.JPM_ENGINEER; }
}
