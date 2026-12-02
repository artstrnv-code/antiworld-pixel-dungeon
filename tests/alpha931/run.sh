#!/bin/sh
set -eu
cd "$(dirname "$0")/../.."
out=$(mktemp -d)
trap 'rm -rf "$out"' EXIT
base=core/src/main/java/com/shatteredpixel/shatteredpixeldungeon
javac --release 11 -d "$out" "$base/items/AlchemistGunRules.java" "$base/actors/hero/TaintedRogueRules.java" tests/alpha931/Alpha931Test.java
java -cp "$out" Alpha931Test
