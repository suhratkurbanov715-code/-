#!/usr/bin/env bash
set -euo pipefail
echo "=== Сборка Shadow Arsenal Forge 1.20.1 (.jar) ==="
gradle build --no-daemon
echo "Готово: build/libs/shadowarsenal-forge-1.20.1-1.2.0.jar"
