#!/usr/bin/env bash
# Sewing Bee Pattern Swap — project-level install only.
# POSIX-safe: runs under `sh install.sh` as well as bash.
# Installs nothing system-wide, never starts the server, and exits when the
# dependency tree is warm and the runnable jar exists.
set -eu
cd "$(dirname "$0")"

echo "==> Sewing Bee Pattern Swap: install"

# Use the committed Maven wrapper (invoked via sh so a lost exec bit is harmless),
# falling back to the system Maven if the wrapper cannot bootstrap.
if sh mvnw -v >/dev/null 2>&1; then
  run_maven() { sh mvnw "$@"; }
else
  echo "==> Maven wrapper unavailable, falling back to the system mvn"
  run_maven() { mvn "$@"; }
fi

echo "==> Compiling and packaging (tests run separately with 'sh mvnw test')"
run_maven -B -q -DskipTests package

echo "==> Ensuring the embedded H2 directory exists"
mkdir -p data

echo "==> Install complete."
echo "    Start the app with:  sh start.sh      (http://localhost:8080)"
echo "    Demo login:          cenius@cenius.ai / cenius"
echo "    Run the tests with:  sh mvnw test"
