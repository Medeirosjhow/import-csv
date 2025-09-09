#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
./mvnw -q -DskipTests package
echo "Artefato gerado em: target/"
