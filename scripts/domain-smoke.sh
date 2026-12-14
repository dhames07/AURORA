#!/usr/bin/env bash
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
OUT="$(mktemp -d)"
trap 'rm -rf "$OUT"' EXIT

if ! command -v kotlinc >/dev/null 2>&1 || ! command -v java >/dev/null 2>&1; then
  echo "This check requires kotlinc and java on PATH." >&2
  exit 1
fi

kotlinc \
  "$ROOT/app/src/main/java/com/aurora/calculator/domain/math/MathEngine.kt" \
  "$ROOT/app/src/main/java/com/aurora/calculator/domain/finance/FinancialEngine.kt" \
  "$ROOT/app/src/main/java/com/aurora/calculator/domain/converter/UnitConverter.kt" \
  "$ROOT/app/src/main/java/com/aurora/calculator/domain/programmer/ProgrammerEngine.kt" \
  -d "$OUT/aurora-domain.jar"

kotlinc -classpath "$OUT/aurora-domain.jar" \
  "$ROOT/scripts/AuroraDomainSmoke.kt" \
  -include-runtime -d "$OUT/aurora-smoke.jar"

java -cp "$OUT/aurora-smoke.jar:$OUT/aurora-domain.jar" AuroraDomainSmokeKt
