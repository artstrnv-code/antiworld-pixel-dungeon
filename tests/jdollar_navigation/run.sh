#!/usr/bin/env bash
# Standalone J$ VM/AI contract tests. No Gradle or game dependencies required.
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/../.." && pwd)"
D="$ROOT/core/src/main/java/com/shatteredpixel/shatteredpixeldungeon"
OUT="$(mktemp -d)"
trap 'rm -rf "$OUT"' EXIT
javac -encoding UTF-8 -d "$OUT" \
  "$D/jpm/"{JpmArguments,JpmLibraryRegistry,JpmHash,JpmInterpreter}.java \
  "$D/jdollar/"{JDollarCompiler,JDollarEnvironment,JDollarMemory,JDollarRuntime,JDollarPath}.java \
  "$ROOT/tests/jdollar_navigation/NavigationTest.java"
java -cp "$OUT" NavigationTest "$ROOT/tools/autoplayer/APD_AutoPlayer_V4.txt"
