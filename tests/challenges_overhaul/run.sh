#!/usr/bin/env bash
set -euo pipefail
root="$(cd "$(dirname "$0")/../.." && pwd)"
src="$root/core/src/main/java/com/shatteredpixel/shatteredpixeldungeon"
tmp="$(mktemp -d)"
trap 'rm -rf "$tmp"' EXIT
javac -encoding UTF-8 -d "$tmp" "$src/challenge/ChallengeRules.java" "$src/levels/ChestDependencyGenerator.java" "$root/tests/challenges_overhaul/ChallengeOverhaulTest.java"
java -cp "$tmp" ChallengeOverhaulTest
