#!/bin/bash
set -e
DIR="$(cd "$(dirname "$0")" && pwd)"
JAVA="${JAVA_HOME:-/home/user/.jdks/openjdk-26.0.1}/bin/java"
JAVAC="${JAVA_HOME:-/home/user/.jdks/openjdk-26.0.1}/bin/javac"
OUT="$DIR/out"
mkdir -p "$OUT" "$DIR/src/web"
find "$DIR/src" -name "*.java" > "$OUT/sources.txt"
cp "$DIR/web/"* "$DIR/src/web/" 2>/dev/null || true
"$JAVAC" -d "$OUT" @"$OUT/sources.txt"
echo "Build OK."
cd "$DIR/.."
"$JAVA" -cp "$OUT" com.lms.Main --open
