#!/usr/bin/env bash
set -euo pipefail
ROOT_DIR="/Users/ssinghl/projects"
cd ""
UPSTREAM_BASE="http://localhost:9000"
export UPSTREAM_PROXY_BASE=""
./scripts/run-local.sh
