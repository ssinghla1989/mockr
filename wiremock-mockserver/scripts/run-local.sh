#!/usr/bin/env bash
set -euo pipefail
ROOT_DIR="/Users/ssinghl/projects"
cd ""
export MOCK_PORT="8080"
./mvnw -q -version >/dev/null 2>&1 || true
if [ ! -f mvnw ]; then
  mvn -q -N io.takari:maven:wrapper -Dmaven=3.9.8 >/dev/null 2>&1 || mvn -q -N -Dmaven=3.9.8 io.takari:maven:wrapper
fi
./mvnw -q -DskipTests package
java -jar target/wiremock-mockserver-1.0.0.jar
