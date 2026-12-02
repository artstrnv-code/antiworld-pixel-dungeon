#!/bin/sh
set -eu
cd "$(dirname "$0")/../.."
out=$(mktemp -d)
trap 'rm -rf "$out"' EXIT
src=core/src/main/java/com/shatteredpixel/shatteredpixeldungeon
javac --release 11 -d "$out" "$src/actors/hero/TaintedMageRules.java" tests/alpha92/Alpha92Test.java tests/alpha92/AlchemyLifecycleTest.java tests/alpha92/InventoryStartTest.java tests/alpha92/UnstableBloodTest.java
java -cp "$out" Alpha92Test
java -cp "$out" AlchemyLifecycleTest
java -cp "$out" InventoryStartTest
java -cp "$out" UnstableBloodTest
