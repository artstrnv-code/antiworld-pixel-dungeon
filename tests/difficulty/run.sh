#!/bin/sh
set -eu
cd "$(dirname "$0")/../.."
OUT=$(mktemp -d)
trap 'rm -rf "$OUT"' EXIT
javac -d "$OUT" core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/difficulty/HardRules.java tests/difficulty/HardRulesTest.java
java -cp "$OUT" HardRulesTest
