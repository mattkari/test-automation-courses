#!/bin/sh
# Fails when fewer scenarios ran than expected. A mistyped tag makes Cucumber skip
# everything, and Maven still reports BUILD SUCCESS.
# Usage, after mvn test:  sh ci/check-ran.sh 3
expected="$1"
report="target/surefire-reports/TEST-com.example.sanity.RunSanityTest.xml"
[ -f "$report" ] || { echo "GATE: no test report found"; exit 1; }

all=$(grep -c '<testcase ' "$report")
skipped=$(grep -c '<skipped' "$report")
flaky=$(grep -c -E '<flaky(Failure|Error)' "$report")
ran=$((all - skipped))

echo "GATE: $ran of $expected expected scenarios ran, $flaky passed only on a retry"
echo "GATE: not covered, because of quarantine:"
grep -r -A1 '@quarantine' src/test/resources/features | grep 'Scenario' || echo "  none"
[ "$ran" -ge "$expected" ] || { echo "GATE: too few scenarios ran"; exit 1; }
