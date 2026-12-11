#!/bin/sh
# Compiles the application and its tests with plain javac, then runs every JUnit test.
# Usage: sh test.sh    (the exit code is not 0 when a test fails)
set -e
cd "$(dirname "$0")"

JUNIT=lib/junit-platform-console-standalone-1.11.4.jar
MAIN_OUT=build/classes/main
TEST_OUT=build/classes/test

# Java on Windows (Git Bash) separates classpath entries with ';', Linux and macOS with ':'.
case "$(uname -s)" in
  MINGW*|MSYS*|CYGWIN*) SEP=';' ;;
  *) SEP=':' ;;
esac

rm -rf build
mkdir -p "$MAIN_OUT" "$TEST_OUT"

find src/main/java -name '*.java' > build/main-sources.txt
javac --release 17 -encoding UTF-8 -d "$MAIN_OUT" @build/main-sources.txt

find src/test/java -name '*.java' > build/test-sources.txt
if [ ! -s build/test-sources.txt ]; then
  echo "No tests yet: add test classes under src/test/java."
  exit 0
fi
javac --release 17 -encoding UTF-8 -d "$TEST_OUT" -cp "$MAIN_OUT$SEP$JUNIT" @build/test-sources.txt

java -jar "$JUNIT" execute --disable-banner --class-path "$MAIN_OUT$SEP$TEST_OUT" --scan-class-path
