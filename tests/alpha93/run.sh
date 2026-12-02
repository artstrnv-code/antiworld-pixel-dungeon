#!/bin/sh
set -eu
cd "$(dirname "$0")/../.."
out=$(mktemp -d)
trap 'rm -rf "$out"' EXIT
javac --release 11 -d "$out" core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/actors/hero/TaintedRogueRules.java tests/alpha93/Alpha93Test.java
java -cp "$out" Alpha93Test
