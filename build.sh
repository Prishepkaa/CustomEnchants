#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"

export MSYS2_ARG_CONV_EXCL='*'

rm -rf build/classes
mkdir -p build/classes

CP="lib/paper-api-26.3.jar;lib/deps/*"

find src -name "*.java" > build/sources.txt
javac -encoding UTF-8 --release 25 -cp "$CP" -d build/classes @build/sources.txt 2>&1 | head -40

cp src/plugin.yml src/config.yml build/classes/

jar cf build/CustomEnchants-1.0.0.jar -C build/classes .

ls -la build/CustomEnchants-1.0.0.jar