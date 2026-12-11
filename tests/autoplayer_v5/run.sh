#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/../.." && pwd)"
D="$ROOT/core/src/main/java/com/shatteredpixel/shatteredpixeldungeon"
OUT="$(mktemp -d)"
trap 'rm -rf "$OUT"' EXIT
javac -encoding UTF-8 -d "$OUT" \
  "$D/jpm/"{JpmArguments,JpmLibraryRegistry,JpmHash,JpmInterpreter}.java \
  "$D/jdollar/"{JDollarCompiler,JDollarEnvironment,JDollarMemory,JDollarRuntime,JDollarPath,JDollarLootRoutes}.java \
  "$ROOT/tests/autoplayer_v5/HoarderTest.java"
java -Xmx768m -cp "$OUT" HoarderTest "$ROOT/tools/autoplayer/APD_AutoPlayer_V5.txt"
