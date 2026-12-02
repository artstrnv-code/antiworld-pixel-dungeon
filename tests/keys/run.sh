#!/bin/sh
set -eu
cd "$(dirname "$0")/../.."
out=$(mktemp -d)
trap 'rm -rf "$out"' EXIT
src=core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/items/keys
javac --release 11 -Xlint:all -d "$out" "$src/KeyFloor.java" "$src/KeyLockTracker.java" tests/keys/KeyFloorTest.java
java -cp "$out" KeyFloorTest
