#!/bin/sh
set -eu
cd "$(dirname "$0")/../.."
out=$(mktemp -d)
trap 'rm -rf "$out"' EXIT
javac --release 11 -d "$out" core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/levels/ForgeRules.java core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/levels/ForgeSafety.java core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/levels/GnomeOpticsRules.java tests/alpha141/Alpha141Test.java
java -cp "$out" Alpha141Test
