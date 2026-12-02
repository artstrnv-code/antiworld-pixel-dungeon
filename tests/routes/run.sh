#!/bin/sh
set -eu
cd "$(dirname "$0")/../.."
out=$(mktemp -d)
trap 'rm -rf "$out"' EXIT
src=core/src/main/java/com/shatteredpixel/shatteredpixeldungeon
javac --release 11 -Xlint:all -d "$out" "$src/routes/RouteRegistry.java" "$src/routes/RouteRun.java" "$src/meta/MetaProgress.java" tests/routes/RouteRegistryTest.java
java -cp "$out" RouteRegistryTest
javac --release 11 -Xlint:all -d "$out" "$src/content/MirrorRules.java" tests/routes/MirrorRulesTest.java
java -cp "$out" MirrorRulesTest
