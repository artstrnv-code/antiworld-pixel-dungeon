#!/bin/sh
set -eu
cd "$(dirname "$0")/../.."
out=$(mktemp -d)
trap 'rm -rf "$out"' EXIT
src=core/src/main/java/com/shatteredpixel/shatteredpixeldungeon
javac --release 11 -Xlint:all -d "$out" "$src/bosses/BossPhases.java" "$src/bosses/TelegraphedAttack.java" "$src/meta/MetaProgress.java" tests/bosses/BossMechanicsTest.java "$src/bosses/RicochetPath.java" "$src/levels/RatCityLayout.java" "$src/routes/RouteRegistry.java" "$src/routes/RouteRun.java" "$src/routes/RatCityTopology.java" tests/bosses/RatCityMechanicsTest.java "$src/levels/RegionRooms.java" "$src/levels/RatCityRules.java" tests/bosses/RatCityTownRulesTest.java "$src/levels/FrozenRules.java" tests/bosses/FrozenRulesTest.java
java -cp "$out" BossMechanicsTest
java -cp "$out" RatCityMechanicsTest
java -cp "$out" RatCityTownRulesTest
java -cp "$out" FrozenRulesTest
javac --release 11 -cp "$out" -d "$out" "$src/levels/GehennaBalance.java" tests/bosses/GehennaBalanceTest.java
java -cp "$out" GehennaBalanceTest
