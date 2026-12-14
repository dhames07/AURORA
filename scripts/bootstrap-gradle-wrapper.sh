#!/usr/bin/env bash
set -euo pipefail

if ! command -v gradle >/dev/null 2>&1; then
  echo "Gradle is not installed. Install Gradle 9.6.0, then rerun this script." >&2
  exit 1
fi

gradle wrapper --gradle-version 9.6.0 --distribution-type bin
printf '\nWrapper generated. Next run: ./gradlew --version\n'
