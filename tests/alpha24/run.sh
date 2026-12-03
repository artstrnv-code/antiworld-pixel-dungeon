#!/bin/sh
set -eu
cd "$(dirname "$0")/../.."
out=$(mktemp -d)
trap 'rm -rf "$out"' EXIT
j=core/src/main/java/com/shatteredpixel/shatteredpixeldungeon
# DungeonSeed.randomSeed needs the engine RNG; tests exercise only seed validation/encoding.
mkdir -p "$out/stubs/com/watabou/utils"
printf 'package com.watabou.utils; public class Random { public static long Long(long max){throw new UnsupportedOperationException();} }\n' > "$out/stubs/com/watabou/utils/Random.java"
javac --release 11 -d "$out" "$out/stubs/com/watabou/utils/Random.java" "$j/utils/DungeonSeed.java" "$j/utils/ExtendedSeed.java" "$j/levels/TearsLayout.java" "$j/levels/GardenPacking.java" tests/alpha24/Alpha24Test.java
java -cp "$out" Alpha24Test
