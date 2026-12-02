#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/../.."
out=$(mktemp -d)
trap 'rm -rf "$out"' EXIT
javac -d "$out" core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/actors/hero/MyceliumRules.java tests/alpha94/Alpha94Test.java
java -cp "$out" Alpha94Test
