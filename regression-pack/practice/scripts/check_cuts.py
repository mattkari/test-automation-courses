#!/usr/bin/env python3
"""Check the record of approved cuts. Every cut needs a name, a reason and a date.

    python3 scripts/check_cuts.py                       checks cuts/approved-cuts.csv
    python3 scripts/check_cuts.py cuts/my-cuts.csv

It checks the form of the record. It cannot know whether the decision is right.
"""
import csv
import datetime
import re
import sys

from read_pack import PRACTICE


def find_problems(cuts, known_ids, today):
    """Return a list of sentences. An empty list means that the record is complete."""
    problems = []
    seen = set()
    for cut in cuts:
        who = cut["id"] or "a row without an ID"
        if cut["id"] not in known_ids:
            problems.append(f"{who}: not in the inventory")
        if cut["id"] in seen:
            problems.append(f"{who}: recorded twice")
        seen.add(cut["id"])

        name = cut["approved_by"].strip()
        if not name or name.startswith("["):
            problems.append(f"{who}: no name of the person who approved it")

        reason = cut["reason"].strip()
        if not reason:
            problems.append(f"{who}: no reason")
        elif re.search(r"never (has )?failed|always (green|passes)", reason, re.IGNORECASE):
            problems.append(f"{who}: 'never failed' is not a reason. It may guard a rare, serious fault")

        try:
            if datetime.date.fromisoformat(cut["approved_on"].strip()) > today:
                problems.append(f"{who}: the date is in the future")
        except ValueError:
            problems.append(f"{who}: no date like 2027-01-20")
    return problems


def main():
    path = sys.argv[1] if len(sys.argv) > 1 else PRACTICE / "cuts/approved-cuts.csv"
    with open(path, encoding="utf-8", newline="") as file:
        cuts = list(csv.DictReader(file))
    with open(PRACTICE / "inventory/scenarios.csv", encoding="utf-8", newline="") as file:
        known_ids = {row["id"] for row in csv.DictReader(file)}
    problems = find_problems(cuts, known_ids, datetime.date.today())
    print("\n".join(problems) or f"{len(cuts)} approved cuts, each with a name, a reason and a date")
    return 1 if problems else 0


if __name__ == "__main__":
    sys.exit(main())
