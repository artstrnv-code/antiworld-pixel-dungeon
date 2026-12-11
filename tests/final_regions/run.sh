#!/bin/sh
set -eu
cd "$(dirname "$0")/../.."
out=$(mktemp -d)
trap 'rm -rf "$out"' EXIT
j=core/src/main/java/com/shatteredpixel/shatteredpixeldungeon
javac --release 11 -encoding UTF-8 -d "$out" "$j/levels/FinalRegionLayout.java" "$j/levels/FinalHazardRules.java" "$j/content/ProphecyCoverageAPI.java" tests/final_regions/FinalRegionsTest.java
java -Xmx256m -cp "$out" FinalRegionsTest
