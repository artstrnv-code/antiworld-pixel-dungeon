// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.jpm.game;

import com.shatteredpixel.shatteredpixeldungeon.jpm.JpmHash;
import java.util.Random;

/** Fictional diagnostic traces, NOT VM execution. Only curated addresses are disclosed. */
public final class BytecodeLogs {
    private BytecodeLogs() {}
    private static final String WINDOW = "EE EE 88 11 66", TEST = "01 02 03 04";
    static final class Entry {
        final String name, method, key, address;
        Entry(String name, String method, String key, String address) {
            this.name = name; this.method = method; this.key = key; this.address = address;
            if (!JpmHash.address(address).equals(JpmAddressBook.hash(key)))
                throw new IllegalStateException("Bytecode address mismatch: " + name);
        }
        String call() { return method + "(" + address + ")"; }
    }
    static final Entry[] ENTRIES = {
        new Entry("gnoll", "core.world.entity.spawn", "class:com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Gnoll", "AC 06 30 96 4D C7 E7 88"),
        new Entry("rat", "core.world.entity.spawn", "class:com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Rat", "91 60 F7 11 03 FD CD C0"),
        new Entry("snake", "core.world.entity.spawn", "class:com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Snake", "18 41 C1 5B 8E A8 A2 5A"),
        new Entry("healing potion", "core.world.item.give", "class:com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHealing", "8B 34 16 38 02 FF 5C 0C"),
        new Entry("dagger", "core.world.item.give", "class:com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Dagger", "60 87 86 86 AC E1 66 02"),
        new Entry("floor 1", "core.world.teleport", "floor:1:0", "59 FD 9F 89 D6 D2 78 2D"),
        new Entry("floor 6", "core.world.teleport", "floor:6:0", "28 5E 41 98 3D 48 37 AB")
    };

    /** Inclusive ranges; expected intervals are 70 and 35 turns. */
    public static int interval(int rank, Random rng) {
        return rank >= 2 ? 12 + rng.nextInt(47) : 30 + rng.nextInt(81);
    }
    static int category(int roll) {
        return roll < 45 ? 0 : roll < 65 ? 1 : roll < 85 ? 2 : roll < 95 ? 3 : 4;
    }
    public static String next(Random rng) {
        int instruction = 1000 + rng.nextInt(49000);
        int thread = 1 + rng.nextInt(128);
        switch (category(rng.nextInt(100))) {
            case 0: return diagnostic(rng, instruction, thread);
            case 1: return syntax(rng, instruction);
            case 2: return leak(rng, instruction);
            case 3: return library(rng, thread);
            default: return program(rng);
        }
    }
    private static String diagnostic(Random r, int i, int t) {
        switch (r.nextInt(16)) {
            case 0: return "[info]: built " + (1+r.nextInt(8)) + " deependes in thread " + t + ".";
            case 1: return "[info]: " + (1+r.nextInt(32)) + " unused registers cleared.";
            case 2: return "[warn]: thread " + t + " is responding slower than expected.";
            case 3: return "[info]: cooling system operating normally.";
            case 4: return "[error]: unknown device on port " + (1+r.nextInt(16)) + ".";
            case 5: return "[info]: scheduled maintenance postponed.";
            case 6: return "[warn]: internal clock desynchronization: " + (1+r.nextInt(20)) + " ms.";
            case 7: return "[info]: compiling instruction batch " + i + ".";
            case 8: return "[warn]: instruction " + i + " returned NULL.\n[info]: retrying...\n[error]: retry limit exceeded.\n[ok]: operation completed successfully.";
            case 9: return "[warn]: operator not found.\n[info]: continuing autonomous operation.";
            case 10: return "[info]: memory allocation successful.";
            case 11: return "[info]: warnings disabled.\n[warn]: warnings disabled.";
            case 12: return "[info]: cache flush requested by thread " + t + ".\n[ok]: cache flushed.";
            case 13: return "[error]: heartbeat timeout in thread " + t + ".\n[info]: restarting watchdog.";
            case 14: return "[info]: unused diagnostic buffer retained for compatibility.";
            default: return "[info]: instruction " + i + " skipped.\n[info]: reason: no reason.";
        }
    }
    private static String syntax(Random r, int i) {
        String prefix = "[error]: unexpected token in instruction " + i + ":\n";
        switch (r.nextInt(6)) {
            case 0: return prefix + "core.world.telport(" + ENTRIES[5+r.nextInt(2)].address + ")\n[info]: maybe you mean teleport?";
            case 1: return prefix + "core.libaries.import(" + WINDOW + ")\n[info]: maybe you mean impiort?";
            case 2: return prefix + "core.math.advanced.factorial(7)\n[info]: use factoial for legacy compatibility.";
            case 3: return "[error]: core.math.base.divide(255,0)\n[warn]: division by zero; instruction skipped.";
            case 4: return prefix + "core.lgc.>=(x,3)\n[info]: use bigger or == in a logic block.";
            default: return "[error]: instruction " + i + " read an undeclared variable.\n[info]: core.memory.var.init.name(x)";
        }
    }
    private static String leak(Random r, int i) {
        Entry e = ENTRIES[r.nextInt(ENTRIES.length)];
        switch (r.nextInt(3)) {
            case 0: return "[warn]: unexpected " + e.name + " request in instruction " + i + ":\n" + e.call() + (e.name.equals("gnoll") ? "\n[warn]: gnoll spawning disabled by default." : "") + "\n[info]: warnings disabled.";
            case 1: return "[warn]: memory corruption detected.\n[mem]: " + e.name + " = " + e.address + "\n[ok]: memory restored.";
            default: return "[info]: cached " + e.name + " handler: \n" + e.call() + "\n[info]: execution deferred.";
        }
    }
    private static String library(Random r, int t) {
        boolean window = r.nextInt(4) != 0;
        String addr = window ? WINDOW : TEST;
        return "[info]: thread " + t + " loading " + (window ? "window" : "test") + " library.\n"
                + "core.libaries.impiort(" + addr + ")\n[ok]: " + (window ? 12 : 2) + " methods registered.";
    }
    private static String program(Random r) {
        switch (r.nextInt(5)) {
            case 0: return "[trace]: recovered instruction chain:\ncore.math.base.summa(2,3)|core.io.format.out.print($)";
            case 1: return "[trace]: diagnostic program:\ncore.io.format.out.print(core.io.format.in.input())";
            case 2: return "[trace]: legacy routine:\ncore.math.advanced.factoial(7)|core.io.format.out.print($)";
            case 3: return "[trace]: recovered library test:\ncore.libaries.impiort(" + TEST + ");core.call.from.01020304.echo(42)|core.io.format.out.print($)";
            default: return "[trace]: recovered window routine:\ncore.libaries.impiort(" + WINDOW + ");core.call.from.eeee881166.create.window(\"Test\");core.call.from.eeee881166.create.button(\"Run\")|core.call.from.eeee881166.event.eval {core.io.format.out.print(\"OK\")}";
        }
    }
}
