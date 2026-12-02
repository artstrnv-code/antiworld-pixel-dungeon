#!/bin/sh
set -eu
cd "$(dirname "$0")/../.."
out=$(mktemp -d)
trap 'rm -rf "$out"' EXIT
javac --release 11 -d "$out" core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/levels/ServerRules.java tests/alpha11/Alpha11Test.java
java -cp "$out" Alpha11Test
