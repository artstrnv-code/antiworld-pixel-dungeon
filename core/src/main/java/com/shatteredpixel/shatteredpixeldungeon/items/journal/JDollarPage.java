// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.items.journal;
import com.shatteredpixel.shatteredpixeldungeon.journal.Document;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
/** A numbered chapter of the official J$ standard. */
public class JDollarPage extends DocumentPage {
    { image=ItemSpriteSheet.CITY_PAGE; }
    @Override public Document document(){return Document.JDOLLAR_STANDARD;}
}
