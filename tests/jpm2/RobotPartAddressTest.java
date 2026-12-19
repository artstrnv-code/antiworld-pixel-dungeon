package com.shatteredpixel.shatteredpixeldungeon.jpm;

import com.shatteredpixel.shatteredpixeldungeon.robots.RobotRules.Part;
import java.util.*;

/** Test real JPM2 reconstruction and J+- command parsing with a game-independent item sink. */
public final class RobotPartAddressTest {
    private static int checks;
    private static void check(boolean ok) { if (!ok) throw new AssertionError("Check " + (checks+1)); checks++; }
    public static void main(String[] args) {
        Map<String, Part> parts = new HashMap<>();
        Map<Part, String> commands = new LinkedHashMap<>();
        for (Part part : Part.values()) {
            String key = part.jpmKey();
            AddressReconstructor.Result result = AddressReconstructor.recover(key);
            String hash = JpmFragmentBook.hash(key);
            check(hash.equals(JpmHash.address(result.formatted())));
            check(parts.put(hash, part) == null);
            commands.put(part, "core.world.item.give(" + result.formatted() + ",10)");
        }
        check(parts.size() == 19);
        check(JpmFragmentBook.keys().stream().filter(k -> k.startsWith("robotpart:")).count() == parts.size());
        Map<Part, Integer> issued = new EnumMap<>(Part.class);
        JpmLibraryRegistry registry = JpmTestLibrary.create();
        registry.registerMethod("core.world.item.give", a -> {
            JpmArguments.arity(a, 2, 2);
            Part part = parts.get(JpmArguments.address(a.get(0)));
            if (part == null) throw new IllegalArgumentException("Unknown magic address");
            int quantity = JpmArguments.integer(a.get(1), 1, 99);
            issued.merge(part, quantity, Integer::sum);
            return (long) quantity;
        });
        JpmInterpreter.Result result = new JpmInterpreter(registry).run(String.join(";", commands.values()), p -> "", l -> {});
        check(result.ok());
        check(issued.size() == parts.size());
        for (Part part : Part.values()) check(issued.get(part) == 10);
        // Explicit export is for the developer, never the distributed source registry.
        if (Arrays.asList(args).contains("--commands")) commands.forEach((p,c) -> System.out.println(p.name()+"\t"+c));
        System.err.println("Robot JPM2: " + checks + " checks passed.");
    }
}
