#!/bin/sh
set -eu
cd "$(dirname "$0")/../.."
out=$(mktemp -d)
trap 'rm -rf "$out"' EXIT
j=core/src/main/java/com/shatteredpixel/shatteredpixeldungeon
javac --release 11 -encoding UTF-8 -d "$out" "$j/levels/WalkingCityLayout.java" "$j/levels/WalkingCityRules.java" "$j/routes/RouteRegistry.java" tests/walking_city/WalkingCityRulesTest.java
java -cp "$out" WalkingCityRulesTest
