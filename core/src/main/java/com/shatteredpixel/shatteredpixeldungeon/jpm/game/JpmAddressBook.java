// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.jpm.game;

import com.shatteredpixel.shatteredpixeldungeon.jpm.JpmFragmentBook;
import com.watabou.utils.Random;
import java.util.ArrayList;
import java.util.Set;

/** Game bridge facade. Full address hashes are never recovered for command validation. */
public final class JpmAddressBook {
    private JpmAddressBook() {}
    static String hash(String key) { return JpmFragmentBook.hash(key); }
    static Set<String> keys() { return JpmFragmentBook.keys(); }

    /** Returns a stored full hash; plaintext JPM keys never leave the address book. */
    public static String randomHash() {
        ArrayList<String> pool = new ArrayList<>(JpmFragmentBook.keys());
        return pool.isEmpty() ? null : JpmFragmentBook.hash(Random.element(pool));
    }
}
