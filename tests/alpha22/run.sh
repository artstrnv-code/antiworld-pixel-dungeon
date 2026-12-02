#!/bin/sh
set -eu
cd "$(dirname "$0")/../.."
out=$(mktemp -d)
trap 'rm -rf "$out"' EXIT
j=core/src/main/java/com/shatteredpixel/shatteredpixeldungeon
javac --release 11 -d "$out" "$j/levels/TearsLayout.java" "$j/content/TearsRules.java" tests/alpha22/Alpha22Test.java
java -cp "$out" Alpha22Test
