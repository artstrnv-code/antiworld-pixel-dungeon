// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.jpm.game;

import com.shatteredpixel.shatteredpixeldungeon.jpm.AddressReconstructor;
import com.shatteredpixel.shatteredpixeldungeon.jpm.JpmFragmentBook;
import java.util.*;
import java.util.concurrent.*;

/** Fictional diagnostic traces. Every registered key is eligible for a real address leak. */
public final class BytecodeLogs {
    private BytecodeLogs() {}
    private static final List<String> KEYS = Collections.unmodifiableList(new ArrayList<>(JpmFragmentBook.keys()));
    private static final List<String> FLOORS = new ArrayList<>();
    static { for (String key : KEYS) if (key.startsWith("floor:")) FLOORS.add(key); }
    // Only a bounded worker is used; game state and GLog stay on the caller thread.
    private static final ThreadPoolExecutor WORKER = new ThreadPoolExecutor(1, 1, 0L, TimeUnit.MILLISECONDS,
            new ArrayBlockingQueue<>(1), task -> { Thread t = new Thread(task, "JPM2-recovery"); t.setDaemon(true); return t; });
    public static Future<String> submit(long seed) {
        return WORKER.submit(() -> next(new Random(seed)));
    }
    public static Future<String> submitAddress(long seed){return WORKER.submit(()->leak(new Random(seed),1000));}
    public static void cancel(Future<String> pending) {
        if (pending != null) { pending.cancel(true); WORKER.purge(); }
    }
    private static String address(String key) { return AddressReconstructor.recover(key).formatted(); }
    static String randomKey(Random r) { return KEYS.get(r.nextInt(KEYS.size())); }

    /** Inclusive ranges; expected intervals are 70 and 35 turns. */
    public static int interval(int rank, Random rng) {
        return rank >= 2 ? 12 + rng.nextInt(47) : 30 + rng.nextInt(81);
    }
    static int category(int roll) {
        return roll < 20 ? 0 : roll < 35 ? 1 : roll < 85 ? 2 : roll < 95 ? 3 : 4;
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
            case 0: return prefix + "core.world.telport(" + address(FLOORS.get(r.nextInt(FLOORS.size()))) + ")\n[info]: maybe you mean teleport?";
            case 1: return prefix + "core.libaries.import(" + address("library:window") + ")\n[info]: maybe you mean impiort?";
            case 2: return prefix + "core.math.advanced.factorial(7)\n[info]: use factoial for legacy compatibility.";
            case 3: return "[error]: core.math.base.divide(255,0)\n[warn]: division by zero; instruction skipped.";
            case 4: return prefix + "core.lgc.>=(x,3)\n[info]: use bigger or == in a logic block.";
            default: return "[error]: instruction " + i + " read an undeclared variable.\n[info]: core.memory.var.init.name(x)";
        }
    }
    private static String leak(Random r, int i) {
        String key = randomKey(r);
        return leakKey(key, r.nextInt(3), i);
    }
    // A registered key need not be an instantiable class. Expose its address, not an invalid command.
    static String leakKey(String key, int style, int i) {
        String addr = address(key);
        String entry = key + " = " + addr;
        // Preserve executable hints for the original diagnostic examples and known destinations.
        String command = hint(key, addr);
        if (command != null) entry += "\n" + command;
        switch (style) {
            case 0: return "[warn]: unexpected memory reference in instruction " + i + ":\n[mem]: " + entry;
            case 1: return "[warn]: memory corruption detected.\n[mem]: " + entry + "\n[ok]: memory restored.";
            default: return "[info]: cached handler:\n[mem]: " + entry + "\n[info]: execution deferred.";
        }
    }
    private static String hint(String key, String addr) {
        if (key.startsWith("floor:") || key.startsWith("variant:")) return "core.world.teleport(" + addr + ")";
        if (key.startsWith("robotpart:")) return "core.world.item.give(" + addr + ",1)";
        if (key.startsWith("library:")) return "core.libaries.impiort(" + addr + ")";
        switch (key) {
            case "class:com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Gnoll":
            case "class:com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Rat":
            case "class:com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Snake":
                return "core.world.entity.spawn(" + addr + ")";
            case "class:com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHealing":
            case "class:com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Dagger":
            case "class:com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfMindVision":
            case "class:com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfMagicMapping":
                return "core.world.item.give(" + addr + ",1)";
            default: return null;
        }
    }
    private static String library(Random r, int t) {
        boolean window = r.nextInt(4) != 0;
        String addr = address(window ? "library:window" : "library:test");
        return "[info]: thread " + t + " loading " + (window ? "window" : "test") + " library.\n"
                + "core.libaries.impiort(" + addr + ")\n[ok]: " + (window ? 12 : 2) + " methods registered.";
    }
    private static String program(Random r) {
        switch (r.nextInt(5)) {
            case 0: return "[trace]: recovered instruction chain:\ncore.math.base.summa(2,3)|core.io.format.out.print($)";
            case 1: return "[trace]: diagnostic program:\ncore.io.format.out.print(core.io.format.in.input())";
            case 2: return "[trace]: legacy routine:\ncore.math.advanced.factoial(7)|core.io.format.out.print($)";
            case 3: {
                AddressReconstructor.Result test = AddressReconstructor.recover("library:test");
                return "[trace]: recovered library test:\ncore.libaries.impiort(" + test.formatted()
                        + ");core.call.from." + test.address + ".echo(42)|core.io.format.out.print($)";
            }
            default: {
                AddressReconstructor.Result window = AddressReconstructor.recover("library:window");
                String path = "core.call.from." + window.address + ".";
                return "[trace]: recovered window routine:\ncore.libaries.impiort(" + window.formatted() + ");"
                        + path + "create.window(\"Test\");" + path + "create.button(\"Run\")|"
                        + path + "event.eval {core.io.format.out.print(\"OK\")}";
            }
        }
    }
}
