#!/bin/sh
# Runs both stages on your own machine, in the order GitLab uses.
# Usage: sh ci/run-gate.sh [-Dfault=price]
# "clean" removes old copies of feature files that were moved or renamed.
mvn -q -B clean test "-Dcucumber.filter.tags=@sanity-stage1 and not @quarantine" "$@" && sh ci/check-ran.sh 3 \
  || { echo "GATE: FAIL in stage 1, stage 2 not started"; exit 1; }
mvn -q -B test "-Dcucumber.filter.tags=@sanity-stage2 and not @quarantine" "$@" && sh ci/check-ran.sh 2 \
  || { echo "GATE: FAIL in stage 2"; exit 1; }
echo "GATE: PASS, regression can start"
