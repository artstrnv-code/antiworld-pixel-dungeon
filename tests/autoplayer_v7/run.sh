#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/../.." && pwd)"
D="$ROOT/core/src/main/java/com/shatteredpixel/shatteredpixeldungeon"
OUT="$(mktemp -d)"
trap 'rm -rf "$OUT"' EXIT
javac -encoding UTF-8 -d "$OUT" \
  "$D/jpm/"{JpmArguments,JpmLibraryRegistry,JpmHash,JpmInterpreter}.java \
  "$D/jdollar/"{JDollarCompiler,JDollarEnvironment,JDollarMemory,JDollarRuntime,JDollarPath,JDollarLootRoutes,JDollarRetreatRoutes}.java \
  "$ROOT/tests/autoplayer_v7/"{V7Test,CombatTest,RouteTest}.java
java -Xmx768m -cp "$OUT" V7Test "$ROOT/tools/autoplayer/APD_AutoPlayer_V7.txt"
java -Xmx768m -cp "$OUT" CombatTest "$ROOT/tools/autoplayer/APD_AutoPlayer_V7.txt"
java -Xmx768m -cp "$OUT" RouteTest
