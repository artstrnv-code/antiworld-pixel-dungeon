#!/bin/sh
set -eu
cd "$(dirname "$0")/../.."
out=$(mktemp -d)
trap 'rm -rf "$out"' EXIT
javac --release 11 -d "$out" core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/levels/GnomeOpticsRules.java core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/content/MusicStudioRules.java tests/alpha131/Alpha131Test.java
# Each file is represented once in the exact catalog used in the game.
set -- $(find core/src/main/assets/music -name '*.ogg' | sed 's@.*/@@;s/\.ogg$//' | sort)
java -cp "$out" Alpha131Test "$@"
