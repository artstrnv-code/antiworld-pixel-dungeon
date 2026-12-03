#!/bin/sh
set -eu
cd "$(dirname "$0")/../.."
out=$(mktemp -d)
trap 'rm -rf "$out"' EXIT
src=core/src/main/java/com/shatteredpixel/shatteredpixeldungeon
javac --release 11 -Xlint:all -d "$out" "$src/content/ContentRegistry.java" "$src/content/ContentRun.java" "$src/utils/ExtendedSeed.java" "$src/content/AlphaBalance.java" tests/content/ContentCoreTest.java
java -cp "$out" ContentCoreTest
javac --release 11 -Xlint:all -cp "$out" -d "$out" "$src/routes/RouteRegistry.java" "$src/routes/RouteRun.java" "$src/content/ContentGame.java" "$src/content/MirrorRules.java" "$src/content/DefiledShardLoot.java" $(find tests/content/fixtures -name '*.java' | sort) tests/content/ContentAdapterTest.java
java -cp "$out" ContentAdapterTest
