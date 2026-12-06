#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/../.."
OUT=$(mktemp -d)
trap 'rm -rf "$OUT"' EXIT
P=core/src/main/java/com/shatteredpixel/shatteredpixeldungeon
S=SPD-classes/src/main/java/com/watabou/utils
# HeroAction only stores a Char reference. Stub it for this isolated API test.
printf 'package com.shatteredpixel.shatteredpixeldungeon.actors; public class Char {}\n' > "$OUT/Char.java"
javac -d "$OUT" "$OUT/Char.java" "$S/BArray.java" "$S/PathFinder.java" \
  "$P/actors/hero/HazardEscapePolicy.java" "$P/actors/hero/DangerMask.java" \
  "$P/actors/hero/RouteMemory.java" "$P/actors/hero/HeroAction.java" \
  "$P/scenes/HazardTapTracker.java" tests/hazard_navigation/HazardNavigationTest.java \
  tests/alpha301/DangerMaskTest.java
java -cp "$OUT" HazardNavigationTest
java -cp "$OUT" DangerMaskTest
