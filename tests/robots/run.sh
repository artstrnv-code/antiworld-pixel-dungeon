#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/../.." && pwd)"
D="$ROOT/core/src/main/java/com/shatteredpixel/shatteredpixeldungeon"
UTILS="$ROOT/SPD-classes/src/main/java/com/watabou/utils"
OUT="$(mktemp -d)"
trap 'rm -rf "$OUT"' EXIT
javac --release 11 -encoding UTF-8 -d "$OUT" \
    "$D/jpm/"{JpmArguments,JpmLibraryRegistry,JpmHash,JpmInterpreter}.java \
    "$D/jdollar/"{JDollarCompiler,JDollarEnvironment,JDollarMemory,JDollarRuntime}.java \
    "$D/robots/"{RobotRules,RobotPrograms,RobotNavigation}.java \
    "$D/levels/Terrain.java" "$UTILS/"{BArray,PathFinder}.java \
    "$ROOT/tests/robots/"{RobotLanguageTest,RobotNavigationTest}.java
java -cp "$OUT" RobotLanguageTest
java -cp "$OUT" com.shatteredpixel.shatteredpixeldungeon.robots.RobotNavigationTest
