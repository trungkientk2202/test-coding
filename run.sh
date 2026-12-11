#!/bin/sh
# Compiles the application with plain javac and starts it. Arguments are passed on to the program.
# Usage: sh run.sh
set -e
cd "$(dirname "$0")"

MAIN_CLASS=com.payment.Main
MAIN_OUT=build/classes/main

rm -rf "$MAIN_OUT"
mkdir -p "$MAIN_OUT"

find src/main/java -name '*.java' > build/main-sources.txt
javac --release 17 -encoding UTF-8 -d "$MAIN_OUT" @build/main-sources.txt

exec java -cp "$MAIN_OUT" "$MAIN_CLASS" "$@"
