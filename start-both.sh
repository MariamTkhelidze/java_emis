#!/bin/bash
# Start both SMS (browser) and LMS (Swing desktop) together
set -e

JAVA="${JAVA_HOME:-/home/user/.jdks/openjdk-26.0.1}/bin/java"
JAVAC="${JAVA_HOME:-/home/user/.jdks/openjdk-26.0.1}/bin/javac"
ROOT="$(cd "$(dirname "$0")" && pwd)"
OUT="$ROOT/out/production/Desktop"
CP="$OUT"

mkdir -p "$OUT" "$OUT/web"
echo "Compiling..."
find "$ROOT/student-management-system/src" "$ROOT/lms/src" -name "*.java" > "$OUT/sources.txt"
"$JAVAC" -d "$OUT" @"$OUT/sources.txt"
cp "$ROOT/lms/web/"* "$OUT/web/" 2>/dev/null || mkdir -p "$OUT/web" && cp "$ROOT/lms/web/"* "$OUT/web/"

# Stop previous instances
pkill -f "com.sms.Main" 2>/dev/null || true
pkill -f "com.lms.Main" 2>/dev/null || true
sleep 1

echo ""
echo "Starting SMS (browser UI)..."
cd "$ROOT"
nohup "$JAVA" -cp "$CP" com.sms.Main --web --open > /tmp/sms.log 2>&1 &
SMS_PID=$!
sleep 2

echo "Starting LMS (website — SEU EMIS style)..."
nohup "$JAVA" -cp "$CP" com.lms.Main --open > /tmp/lms.log 2>&1 &
LMS_PID=$!
sleep 2

echo ""
echo "============================================"
echo "  SMS  →  http://localhost:8080"
echo "  LMS  →  http://localhost:9090  (ბრაუზერი)"
echo "============================================"
echo "  SMS log: /tmp/sms.log"
echo "  LMS log: /tmp/lms.log"
echo "  Stop both: pkill -f 'com.sms.Main'; pkill -f 'com.lms.Main'"
echo ""

# Show SMS port from log
grep -E "Browser UI|Web UI" /tmp/sms.log 2>/dev/null || true
