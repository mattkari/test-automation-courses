#!/bin/sh
# Builds, registers and starts the runner. Needs docker, and gh with access to the repository.
#   sh runner/install.sh OWNER/REPOSITORY
set -eu
repo="${1:?give OWNER/REPOSITORY}"
cd "$(dirname "$0")"
if [ "$(gh api "repos/$repo" -q .private)" != true ]; then
  echo "Stop: $repo is public. A stranger's pull request could run code on this machine."
  exit 1
fi
name=regression-pack-runner
docker build -t "$name" .
docker volume create "$name" > /dev/null
# The token goes through standard input, so it is not in a command line or in the container's settings.
gh api -X POST "repos/$repo/actions/runners/registration-token" -q .token |
  docker run --rm -i -v "$name:/runner" -e "REPO_URL=https://github.com/$repo" -e RUNNER_NAME="$name" "$name"
# No folders of this machine, no Docker socket, no extra rights, and limits for memory and CPU.
docker run -d --name "$name" --restart unless-stopped --init -v "$name:/runner" \
  --cap-drop ALL --security-opt no-new-privileges --memory 2500m --cpus 3 --pids-limit 1000 --shm-size 512m "$name"
