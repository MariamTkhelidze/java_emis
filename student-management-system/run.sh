#!/bin/bash
# Build and run the Student Management System
set -e

PROJECT_DIR="$(cd "$(dirname "$0")" && pwd)"
SRC_DIR="$PROJECT_DIR/src"
OUT_DIR="$PROJECT_DIR/out"
DATA_DIR="$PROJECT_DIR/data"
LIB_DIR="$PROJECT_DIR/lib"

mkdir -p "$OUT_DIR" "$DATA_DIR"

echo "Compiling..."
find "$SRC_DIR" -name "*.java" > "$OUT_DIR/sources.txt"

if [ -f "$LIB_DIR/h2.jar" ]; then
    javac -d "$OUT_DIR" -cp "$LIB_DIR/h2.jar" @"$OUT_DIR/sources.txt"
    CLASSPATH="$OUT_DIR:$LIB_DIR/h2.jar"
else
    javac -d "$OUT_DIR" @"$OUT_DIR/sources.txt"
    CLASSPATH="$OUT_DIR"
fi

echo "Build successful."
echo ""
cd "$PROJECT_DIR"

ARGS=""
for arg in "$@"; do ARGS="$ARGS $arg"; done

if echo "$ARGS" | grep -q -- "--h2" && [ -f "$LIB_DIR/h2.jar" ]; then
    echo "Running with H2 database..."
elif echo "$ARGS" | grep -q -- "--h2"; then
    echo "H2 jar not found, using CSV..."
fi

# Default: web-only mode with auto-open browser
if ! echo "$ARGS" | grep -q -- "--console"; then
    ARGS="$ARGS --web --open"
fi

echo "Running: java -cp ... com.sms.Main$ARGS"
java -cp "$CLASSPATH" com.sms.Main $ARGS
