#!/bin/sh
# Selects, runs and checks one regression run. The pipeline and your own machine use this file.
#
#   sh scripts/run_regression.sh tickets/current.json            a run for one change
#   sh scripts/run_regression.sh whole "before release 5.1"      the whole pack
#
# Everything after the second argument goes to Maven. Settings come from the environment:
#   SHOP          normal (default) or with-bugs
#   BRANCH_NAME   if set, the ticket must belong to this branch
#   WORKERS       browsers at the same time, 1 or 2 (default 2). The shop is shared: never more
#   MVN           the Maven command (default mvn)
#   BROWSER_PATH  an installed Chromium, instead of the one from Playwright
set -eu
cd "$(dirname "$0")/.."
what="${1:?give a ticket file, or: whole \"reason\"}"
shift
shop="${SHOP:-normal}"
workers="${WORKERS:-2}"
case "$workers" in 1 | 2) ;; *) echo "WORKERS must be 1 or 2"; exit 2 ;; esac

if [ "$what" = whole ]; then
  reason="${1:?say why the whole pack runs}"
  shift
  python3 scripts/select_run.py --whole "$reason"
  label=whole
else
  python3 scripts/select_run.py "$what" --branch "${BRANCH_NAME:-}"
  label=selected
fi

if [ -n "${BROWSER_PATH:-}" ]; then set -- "$@" "-Dbrowser.path=$BROWSER_PATH"; fi

# Is it the shop that answers? If not, no scenario can say anything about the product.
shop_check=0
"${MVN:-mvn}" -q -B test-compile exec:java -Dexec.classpathScope=test \
  -Dexec.mainClass=com.example.regression.support.CheckShop "-Dshop=$shop" "$@" > out/check-shop.log 2>&1 || shop_check=$?
grep "^SHOP: " out/check-shop.log || true
if [ "$shop_check" -ne 0 ]; then
  if grep -q "^SHOP: BLOCKED" out/check-shop.log; then
    echo "RED: environment blocked. No scenario ran, so this says nothing about the product"
    exit 3
  fi
  echo "RED: the shop check itself failed. The end of out/check-shop.log:"
  tail -n 20 out/check-shop.log
  exit 1
fi

# Keep Maven's exit code. The gate must speak even when tests are red.
tests=0
"${MVN:-mvn}" -q -B clean test "-Dcucumber.filter.tags=$(cat out/filter.txt)" "-Dshop=$shop" \
  "-Dcucumber.execution.parallel.config.fixed.parallelism=$workers" \
  "-Dcucumber.execution.parallel.config.fixed.max-pool-size=$workers" "$@" > out/maven.log 2>&1 || tests=$?

gate=0
python3 scripts/check_run.py || gate=$?
mkdir -p out/reports
cp target/surefire-reports/TEST-*.xml "out/reports/$label-$shop.xml" 2>/dev/null || true

if [ "$gate" -ne 0 ]; then
  echo "RED: the run is not complete. Do not trust its results. The end of out/maven.log:"
  tail -n 20 out/maven.log
  exit 1
fi
if [ "$tests" -ne 0 ]; then echo "RED: scenarios failed. Triage them before you run again"; exit 1; fi
echo "GREEN: the $label run passed on the $shop shop"
