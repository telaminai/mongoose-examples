#!/usr/bin/env bash
set -euo pipefail
SCRIPT_DIR="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
REPO_DIR="$(cd -- "$SCRIPT_DIR/../../.." && pwd)"
JAR="$SCRIPT_DIR/../target/five-minute-yaml-tutorial-1.0-SNAPSHOT-jar-with-dependencies.jar"
if [ ! -f "$JAR" ]; then
    mvn -f "$REPO_DIR/pom.xml" -pl getting-started/five-minute-yaml-tutorial -am package
fi
cd -- "$SCRIPT_DIR"
mkdir -p data-out
exec java --add-opens java.base/jdk.internal.misc=ALL-UNNAMED -DmongooseServer.config.file=appConfig.yml -Djava.util.logging.config.file=logging.properties -jar "$JAR"
