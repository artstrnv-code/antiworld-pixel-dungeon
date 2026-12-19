#!/bin/sh
set -eu
cd "$(dirname "$0")/../.."
out=$(mktemp -d); trap 'rm -rf "$out"' EXIT
src=core/src/main/java/com/shatteredpixel/shatteredpixeldungeon
javac --release 11 -d "$out" "$src/jpm/"*.java "$src/robots/RobotRules.java" tests/jpm2/RobotPartAddressTest.java
java -Xmx256m -cp "$out" com.shatteredpixel.shatteredpixeldungeon.jpm.RobotPartAddressTest "$@"
