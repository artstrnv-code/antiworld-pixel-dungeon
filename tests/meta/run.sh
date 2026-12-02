#!/bin/sh
set -eu
cd "$(dirname "$0")/../.."
out=$(mktemp -d)
trap 'rm -rf "$out"' EXIT
javac --release 11 -Xlint:all -d "$out" core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/meta/MetaProgress.java core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/meta/BossMilestones.java core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/meta/HardRewardRules.java core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/content/GreatRecipeMatch.java tests/meta/HardRewardRulesTest.java tests/meta/BossMilestonesTest.java tests/meta/MetaProgressTest.java
java -cp "$out" MetaProgressTest

java -cp "$out" BossMilestonesTest

java -cp "$out" HardRewardRulesTest
