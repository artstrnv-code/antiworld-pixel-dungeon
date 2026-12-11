#!/usr/bin/env bash
set -euo pipefail
root=$(cd "$(dirname "$0")/../.." && pwd)
java="$root/core/src/main/java/com/shatteredpixel/shatteredpixeldungeon"
out=$(mktemp -d)
trap 'rm -rf "$out"' EXIT
javac -d "$out" "$java/actors/mobs/npcs/world/PopulationIIIRules.java" "$java/levels/BonusLayout.java" "$root/tests/world_population_iii/PopulationIIITest.java"
java -cp "$out" PopulationIIITest
