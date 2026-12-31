#!/usr/bin/env python3
"""What did the selected run miss? Compare it with the whole pack on the same shop.

    python3 scripts/compare_runs.py out/reports/selected-with-bugs.xml out/reports/whole-with-bugs.xml
    ... add a triage file as the third argument to see the cause of each failure

Only a run of the whole pack can answer this question. That is why it runs after every merge.
"""
import csv
import sys

from check_run import read_results


def failures(results):
    return {result["name"] for result in results if result["failed"]}


def split(selected, whole):
    """Return four sorted lists of scenario names."""
    ran = {result["name"] for result in selected}
    return {
        "both": sorted(failures(selected) & failures(whole)),
        "missed": sorted(failures(whole) - ran),
        "changed": sorted((failures(whole) & ran) - failures(selected)),
        "only selected": sorted(failures(selected) - failures(whole)),
    }


TITLES = {
    "both": "Found by the selected run and by the whole pack",
    "missed": "MISSED: only the whole pack ran these, and they failed",
    "changed": "Passed in the selected run, failed in the whole pack. Flaky, or the shop changed",
    "only selected": "Failed only in the selected run. Flaky, or the shop changed",
}


def main():
    if len(sys.argv) < 3:
        sys.exit(__doc__)
    causes = {}
    if len(sys.argv) > 3:
        with open(sys.argv[3], encoding="utf-8", newline="") as file:
            causes = {row["scenario"]: row for row in csv.DictReader(file)}

    selected, whole = read_results(sys.argv[1]), read_results(sys.argv[2])
    print(f"Selected run: {len(selected)} scenarios. Whole pack: {len(whole)} scenarios.")
    for key, names in split(selected, whole).items():
        if not names:
            continue
        print(f"\n{TITLES[key]}: {len(names)}")
        for name in names:
            cause = causes.get(name)
            print(f"  {name}" + (f"\n      {cause['class']} {cause['defect']}".rstrip() if cause else ""))


if __name__ == "__main__":
    main()
