#!/bin/bash
# Build script for SubVault — builds frontend + backend into a single JAR.
# Prerequisites: Node.js 18+, JDK 17+

set -e

SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
FRONTEND_DIR="$SCRIPT_DIR/../subtitle-finder"
STATIC_DIR="$SCRIPT_DIR/src/main/resources/static"

echo "=== Building frontend ==="
cd "$FRONTEND_DIR"
npm install --silent
npx vite build --outDir dist

echo "=== Copying frontend to backend static ==="
rm -rf "$STATIC_DIR"
mkdir -p "$STATIC_DIR"
cp -r dist/* "$STATIC_DIR/"

echo "=== Building backend ==="
cd "$SCRIPT_DIR"
./mvnw package -DskipTests

echo "=== Done ==="
echo "Run with: java -jar target/subtitle-finder-backend-1.0.0.jar"
echo "Frontend + API available at http://localhost:8080"
