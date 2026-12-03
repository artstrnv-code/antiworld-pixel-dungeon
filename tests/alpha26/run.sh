#!/bin/sh
set -eu
cd "$(dirname "$0")/../.."
out=$(mktemp -d); trap 'rm -rf "$out"' EXIT
src=core/src/main/java/com/shatteredpixel/shatteredpixeldungeon
mkdir -p "$out/stubs/com/watabou/utils"
printf 'package com.watabou.utils; public class Random { public static long Long(long max){throw new UnsupportedOperationException();} }\n' > "$out/stubs/com/watabou/utils/Random.java"
javac --release 11 -d "$out" "$out/stubs/com/watabou/utils/Random.java" "$src/jpm/"*.java "$src/utils/ExtendedSeed.java" "$src/utils/DungeonSeed.java" "$src/content/ContentRegistry.java" "$src/content/ContentRun.java" tests/alpha26/Alpha26Test.java
java -cp "$out" Alpha26Test
