#!/usr/bin/env bash
set -euo pipefail

JAR="target/Plateful-0.0.1-SNAPSHOT.jar"

if [ ! -f "$JAR" ]; then
  echo "Jar not found at $JAR. Build it first: ./mvnw -DskipTests package"
  exit 1
fi

exec java --add-opens java.base/java.time.chrono=ALL-UNNAMED -jar "$JAR"


