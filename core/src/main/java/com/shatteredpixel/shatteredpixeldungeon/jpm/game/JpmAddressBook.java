// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.jpm.game;

import com.shatteredpixel.shatteredpixeldungeon.jpm.JpmFragmentBook;
import java.util.Set;

/** Game bridge facade. Full address hashes are never recovered for command validation. */
final class JpmAddressBook {
    private JpmAddressBook() {}
    static String hash(String key) { return JpmFragmentBook.hash(key); }
    static Set<String> keys() { return JpmFragmentBook.keys(); }
}
