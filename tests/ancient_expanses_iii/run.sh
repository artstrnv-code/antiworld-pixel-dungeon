#!/bin/sh
set -eu
cd "$(dirname "$0")/../.."
out=$(mktemp -d)
trap 'rm -rf "$out"' EXIT
j=core/src/main/java/com/shatteredpixel/shatteredpixeldungeon
javac --release 11 -encoding UTF-8 -d "$out" "$j/levels/SkyIslandGraphAPI.java" "$j/levels/ModularWeaponAPI.java" "$j/levels/AncientEncounterRules.java" "$j/routes/RouteRegistry.java" tests/ancient_expanses_iii/ExpansionIII.java
java -Xmx256m -cp "$out" ExpansionIII
