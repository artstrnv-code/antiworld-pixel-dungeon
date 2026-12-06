#!/bin/sh
set -eu
cd "$(dirname "$0")/../.."
out=$(mktemp -d); trap 'rm -rf "$out"' EXIT
src=core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/jpm
javac --release 11 -d "$out" "$src/"*.java "$src/game/JpmAddressBook.java" "$src/game/BytecodeLogs.java" tests/alpha35/BytecodeLogsTest.java
java -cp "$out" com.shatteredpixel.shatteredpixeldungeon.jpm.game.BytecodeLogsTest
