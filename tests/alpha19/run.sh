#!/bin/sh
set -eu
cd "$(dirname "$0")/../.."
out=$(mktemp -d)
trap 'rm -rf "$out"' EXIT
javac --release 11 -d "$out" core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/content/HardBestiaryRules.java tests/alpha19/Alpha19Test.java
java -cp "$out" Alpha19Test
