#!/bin/sh
# Registers the runner once, then waits for jobs. The token is short-lived and used only here.
set -eu
cd /runner
if [ ! -f .runner ]; then
  read -r token
  ./config.sh --unattended --url "$REPO_URL" --token "$token" \
    --name "$RUNNER_NAME" --labels regression-pack --replace
  exit 0
fi
exec ./run.sh
