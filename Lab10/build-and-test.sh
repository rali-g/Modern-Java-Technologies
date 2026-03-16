#!/bin/bash

# Music Streaming Platform - Compile and Test Script

echo "🎵 Music Streaming Platform - Build Script"
echo "=========================================="
echo ""

# Set variables
PROJECT_DIR="/Users/I762061/Documents/Lab10"
JUNIT_JAR="junit-platform-console-standalone-1.10.1.jar"

cd "$PROJECT_DIR" || exit 1

# Step 1: Clean
echo "🧹 Cleaning output directory..."
rm -rf out
mkdir -p out
echo "✅ Clean complete"
echo ""

# Step 2: Compile source files
echo "🔨 Compiling source files..."
if find src -name "*.java" -type f | xargs javac -d out 2>&1; then
    echo "✅ Source files compiled successfully"
else
    echo "❌ Source compilation failed"
    exit 1
fi
echo ""

# Step 3: Compile test files
echo "🧪 Compiling test files..."
if find test -name "*.java" -type f | xargs javac -d out -cp "out:$JUNIT_JAR" 2>&1; then
    echo "✅ Test files compiled successfully"
else
    echo "❌ Test compilation failed"
    exit 1
fi
echo ""

# Step 4: Run tests
echo "🚀 Running tests..."
echo ""
java -jar "$JUNIT_JAR" --class-path out --scan-class-path

echo ""
echo "=========================================="
echo "✅ Build and test complete!"

