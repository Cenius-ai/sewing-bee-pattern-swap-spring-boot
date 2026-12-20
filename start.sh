#!/usr/bin/env bash
# Sewing Bee Pattern Swap — foreground web server on 0.0.0.0:${PORT:-8080}.
# POSIX-safe: runs under `sh start.sh` as well as bash.
set -eu
cd "$(dirname "$0")"

PORT="${PORT:-8080}"

# Build once if the jar is missing (warm container reuse may skip install.sh).
if [ ! -f target/sewingbee-1.0.0.jar ]; then
  if sh mvnw -v >/dev/null 2>&1; then
    sh mvnw -B -q -DskipTests package
  else
    mvn -B -q -DskipTests package
  fi
fi

mkdir -p data
echo "==> Sewing Bee Pattern Swap listening on http://0.0.0.0:${PORT}"
exec java -jar target/sewingbee-1.0.0.jar --server.address=0.0.0.0 --server.port="${PORT}"
