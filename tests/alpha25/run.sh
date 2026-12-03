#!/bin/sh
set -eu
cd "$(dirname "$0")/../.."
out=$(mktemp -d)
trap 'rm -rf "$out"' EXIT
j=core/src/main/java/com/shatteredpixel/shatteredpixeldungeon
javac --release 11 -d "$out" "$j/content/Alpha25Rules.java" "$j/content/FloodLayout.java" tests/alpha25/Alpha25Test.java
java -cp "$out" Alpha25Test
