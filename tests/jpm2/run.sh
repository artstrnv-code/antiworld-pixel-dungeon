#!/bin/sh
set -eu
cd "$(dirname "$0")/../.."
out=$(mktemp -d); trap 'rm -rf "$out"' EXIT
src=core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/jpm
javac --release 11 -d "$out" "$src/"*.java tests/jpm2/AddressRecoveryTest.java
java -Xmx256m -cp "$out" com.shatteredpixel.shatteredpixeldungeon.jpm.AddressRecoveryTest "$@"
