#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
if [ "$#" -ne 2 ]; then echo "usage: $0 v1|v2 NEW_RUN_DIRECTORY" >&2; exit 2; fi
case "$1" in v1|v2) ;; *) echo "choose v1 or v2" >&2; exit 2;; esac
JAR="$ROOT/$1/target/gym-$1-1.0-SNAPSHOT-jar-with-dependencies.jar"
[ -f "$JAR" ] || { echo "Build first: mvn -f gym-audit-story/pom.xml package from the repository root" >&2; exit 1; }
exec java --add-opens java.base/jdk.internal.misc=ALL-UNNAMED --add-opens java.base/java.lang.reflect=ALL-UNNAMED --add-opens java.base/java.io=ALL-UNNAMED --add-opens java.base/java.nio=ALL-UNNAMED --add-opens java.base/sun.nio.ch=ALL-UNNAMED --add-opens java.base/jdk.internal.ref=ALL-UNNAMED --add-opens java.base/jdk.internal.util=ALL-UNNAMED -jar "$JAR" export "$2"
