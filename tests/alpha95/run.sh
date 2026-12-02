#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/../.."
out=$(mktemp -d); trap 'rm -rf "$out"' EXIT
src=core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/actors/hero
javac --release 11 -d "$out" "$src/MechanicalRules.java" "$src/MyceliumRules.java" tests/alpha95/Alpha95Test.java
java -cp "$out" Alpha95Test
