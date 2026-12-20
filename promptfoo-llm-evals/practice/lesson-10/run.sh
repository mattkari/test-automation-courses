#!/bin/sh
# Keeps attack generation and grading on this machine (local Ollama model).
cd "$(dirname "$0")" || exit 1
export PROMPTFOO_DISABLE_REMOTE_GENERATION=true
export PROMPTFOO_DISABLE_REDTEAM_REMOTE_GENERATION=true
export PROMPTFOO_DISABLE_TELEMETRY=1
npx promptfoo@latest redteam run --max-concurrency 1
