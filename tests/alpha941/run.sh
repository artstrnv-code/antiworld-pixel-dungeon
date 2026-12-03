#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/../.."
python3 tests/alpha941/audit_registration.py
out=$(mktemp -d); trap 'rm -rf "$out"' EXIT
src=core/src/main/java/com/shatteredpixel/shatteredpixeldungeon
javac --release 11 -d "$out" "$src/content/ContentRegistry.java" "$src/content/ContentRun.java" "$src/utils/ExtendedSeed.java" "$src/routes/RouteRegistry.java" "$src/routes/RouteRun.java" "$src/content/ContentGame.java" "$src/content/MirrorRules.java" "$src/items/food/Kombucha.java" "$src/items/food/ImmortalityShard.java" $(find tests/content/fixtures -name '*.java' ! -path '*/items/Item.java' ! -path '*/items/food/Food.java' | sort) $(find tests/alpha941/fixtures -name '*.java' | sort) tests/alpha941/Alpha941Test.java
java -cp "$out" Alpha941Test
