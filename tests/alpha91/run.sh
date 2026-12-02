#!/bin/sh
set -eu
cd "$(dirname "$0")/../.."
out=$(mktemp -d)
trap 'rm -rf "$out"' EXIT
src=core/src/main/java/com/shatteredpixel/shatteredpixeldungeon
javac --release 11 -d "$out" "$src/actors/hero/TaintedRules.java" "$src/content/MirrorRules.java" tests/alpha91/Alpha91Test.java
java -cp "$out" Alpha91Test
