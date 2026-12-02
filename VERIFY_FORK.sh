#!/bin/sh
# Independent tests, then the real desktop compilation and package. Accepts Gradle options.
set -eu
cd "$(dirname "$0")"
for suite in meta routes content bosses keys difficulty alpha91 alpha92 alpha93 alpha931 alpha94 alpha941 alpha95 alpha96 alpha10 alpha11 alpha12 alpha13 alpha131 alpha14 alpha141 alpha15 alpha16; do
    printf '\n=== Independent suite: %s ===\n' "$suite"
    sh "tests/$suite/run.sh"
done
sh gradlew :desktop:compileJava :desktop:release --stacktrace "$@"
printf '\nIndependent tests and desktop build passed. Runtime testing is still required.\n'
