#!/bin/sh
set -eu
cd "$(dirname "$0")/../.."
out=$(mktemp -d)
trap 'rm -rf "$out"' EXIT
javac --release 11 -d "$out" core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/levels/CatacombLayout.java core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/content/BarberRules.java tests/alpha15/Alpha15Test.java
java -cp "$out" Alpha15Test
