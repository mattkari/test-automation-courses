#!/usr/bin/env python3
"""The gate. Did exactly the expected number of scenarios run?

    python3 scripts/check_run.py            after the tests, uses out/ and target/

Too few: a mistyped tag, or a crash. Maven can still say BUILD SUCCESS.
Too many: an old copy of a feature file in target/, or a filter that is too wide.
A failed scenario did run, so it counts here. Maven reports the failures themselves.
"""
import json
import os
import sys
import xml.etree.ElementTree as ElementTree

from read_pack import PRACTICE


def read_results(path):
    """Read a Surefire report. Return one dictionary per scenario that really ran."""
    results = []
    for case in ElementTree.parse(path).getroot().iter("testcase"):
        if case.find("skipped") is not None:
            continue  # the filter left it out
        problem = case.find("failure")
        if problem is None:
            problem = case.find("error")
        text = "" if problem is None else (problem.get("message") or problem.text or "failed")
        results.append({"name": case.get("name"), "failed": problem is not None, "message": text.strip()})
    return results


def judge(expected, ran):
    """Return an exit code and a sentence. 0 is good, 1 is bad."""
    if ran < expected:
        return 1, f"TOO FEW: {ran} ran, {expected} expected. {expected - ran} scenarios are missing"
    if ran > expected:
        return 1, f"TOO MANY: {ran} ran, {expected} expected. Run mvn clean, then check the filter"
    if expected == 0:
        return 1, "NOTHING was expected and nothing ran. That is not a pass"
    return 0, f"COMPLETE: {ran} of {expected} expected scenarios ran"


def main():
    selection = json.loads((PRACTICE / "out/selection.json").read_text(encoding="utf-8"))
    reports = sorted((PRACTICE / "target/surefire-reports").glob("TEST-*.xml"))
    results = [result for path in reports for result in read_results(path)]
    failed = [result for result in results if result["failed"]]

    code, sentence = judge(selection["expected"], len(results))
    lines = [f"GATE: {sentence}", f"RESULT: {len(results) - len(failed)} passed, {len(failed)} failed"]
    lines += [f"  failed: {result['name']}" for result in failed]
    print("\n".join(lines))

    # On GitHub, the same lines go to the summary page of the run.
    summary = os.environ.get("GITHUB_STEP_SUMMARY")
    if summary:
        with open(summary, "a", encoding="utf-8") as file:
            file.write("```text\n" + "\n".join(selection["reasons"] + lines) + "\n```\n")
    return code


if __name__ == "__main__":
    sys.exit(main())
