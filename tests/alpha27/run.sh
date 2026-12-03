#!/bin/sh
set -eu
cd "$(dirname "$0")/../.."
out=$(mktemp -d); trap 'rm -rf "$out"' EXIT
src=core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/jpm
javac --release 11 -d "$out" "$src/"*.java "$src/game/JpmAddressBook.java" tests/alpha27/Alpha27Test.java
java -cp "$out" com.shatteredpixel.shatteredpixeldungeon.jpm.game.Alpha27Test "$@"
