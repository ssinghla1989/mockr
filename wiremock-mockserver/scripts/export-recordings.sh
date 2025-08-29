#!/usr/bin/env bash
set -euo pipefail
ROOT_DIR="/Users/ssinghl/projects"
cd ""
OUT_DIR="./exported-recordings"
mkdir -p ""
if [ -d src/main/resources/mappings ]; then
  rsync -a src/main/resources/mappings/ "/mappings/"
fi
if [ -d src/main/resources/__files ]; then
  rsync -a src/main/resources/__files/ "/__files/"
fi
printf "Exported to %s\n" ""
