#!/bin/sh
set -eu
cd "$(dirname "$0")/../.."
out=$(mktemp -d)
trap 'rm -rf "$out"' EXIT
j=core/src/main/java/com/shatteredpixel/shatteredpixeldungeon
javac --release 11 -d "$out" "$j/levels/BonusLayout.java" "$j/content/BonusRegionRules.java" tests/alpha21/Alpha21Test.java
java -cp "$out" Alpha21Test
