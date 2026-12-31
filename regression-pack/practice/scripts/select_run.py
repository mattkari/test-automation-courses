#!/usr/bin/env python3
"""Choose the regression run for one change.

    python3 scripts/select_run.py tickets/current.json
    python3 scripts/select_run.py tickets/current.json --branch feature/SHOP-214-cart
    python3 scripts/select_run.py --whole "merge to main"

The rule: the areas on the ticket, plus the core. When the ticket does not say clearly what
changed, the whole pack runs, and the log says why.

It prints the choice and writes two files:
    out/selection.json   what was chosen and how many scenarios must run (for check_run.py)
    out/filter.txt       the tag expression for Cucumber (for run_regression.sh)
"""
import argparse
import csv
import difflib
import json
import re
import sys
from pathlib import Path

from read_pack import PRACTICE, read_pack

CORE = "@core"
QUARANTINE = "@quarantine"


def quoted(text):
    """Make text from a ticket safe to print.

    Anybody who can open a pull request can write a ticket. json.dumps turns a line break into \\n,
    so the text stays on one line and cannot start a line with "::", which GitHub Actions
    would read as a command.
    """
    return json.dumps(str(text)[:80], ensure_ascii=True)


def read_areas(path):
    """Read the area map. Return a dictionary: area name -> its row."""
    areas = {}
    with open(path, encoding="utf-8", newline="") as file:
        for row in csv.DictReader(file):
            if not re.fullmatch(r"@area-[a-z-]+", row["tag"]):
                raise ValueError(f"Bad tag in the area map: {row['tag']!r}")
            areas[row["area"]] = row
    return areas


def read_ticket(path):
    """Return the ticket and None, or an empty ticket and the reason why it cannot be used."""
    empty = {"key": "", "summary": "", "areas": []}
    try:
        ticket = json.loads(Path(path).read_text(encoding="utf-8"))
    except FileNotFoundError:
        return empty, "there is no ticket file"
    except ValueError:
        return empty, "the ticket file is not valid JSON"
    if not isinstance(ticket, dict) or not isinstance(ticket.get("areas"), list):
        return empty, "the ticket has no list of areas"
    return ticket, None


def belongs_to(key, branch):
    """True if the branch name contains the key. SHOP-21 is not part of SHOP-214."""
    return bool(key) and re.search(rf"(^|[^A-Za-z0-9]){re.escape(key)}([^0-9]|$)", branch) is not None


def count(pack, wanted_tags):
    """Count the scenarios that have at least one of the tags. Nobody is counted twice."""
    return sum(1 for scenario in active(pack) if scenario["tags"] & set(wanted_tags))


def active(pack):
    return [scenario for scenario in pack if QUARANTINE not in scenario["tags"]]


def whole_pack(reasons, pack):
    return {
        "mode": "whole",
        "reasons": reasons,
        "areas": [],
        "filter": f"not {QUARANTINE}",
        "expected": len(active(pack)),
    }


def choose(ticket_areas, area_map, pack):
    """Decide what to run. This is the heart of the script."""
    reasons = []  # every reason to run the whole pack
    chosen = []

    for name in ticket_areas:
        name = str(name).strip()
        if name not in area_map:
            reason = f"unknown area {quoted(name)}"
            similar = difflib.get_close_matches(name, area_map, n=1)
            if similar:
                reason += f". Did you mean {similar[0]}? Correct the ticket, I do not guess"
            reasons.append(reason)
        elif count(pack, [area_map[name]["tag"]]) == 0:
            reasons.append(f"the area {name} has no scenarios. NOBODY TESTS IT: check it by hand")
        elif name not in chosen:
            chosen.append(name)

    if not ticket_areas:
        reasons.append("the ticket names no area")
    if reasons:
        return whole_pack(reasons, pack)

    tags = [area_map[name]["tag"] for name in chosen]
    return {
        "mode": "selected",
        "reasons": ["the ticket names known areas"],
        "areas": [
            {"area": name, "tag": area_map[name]["tag"], "reason": "on the ticket",
             "scenarios": count(pack, [area_map[name]["tag"]])}
            for name in chosen
        ],
        "filter": f"({' or '.join(tags + [CORE])}) and not {QUARANTINE}",
        "expected": count(pack, tags + [CORE]),
    }


def report(selection, pack):
    """Return the lines for the log."""
    lines = []
    if selection["mode"] == "whole":
        lines.append("RUN: the whole pack")
        lines += [f"  reason: {reason}" for reason in selection["reasons"]]
    else:
        lines.append("RUN: the areas on the ticket, plus the core")
        for area in selection["areas"]:
            lines.append(f"  {area['area']:<12} {area['scenarios']:>3} scenarios   {area['reason']}")
        core = count(pack, [CORE])
        area_tags = {area["tag"] for area in selection["areas"]}
        already = sum(1 for s in active(pack) if CORE in s["tags"] and s["tags"] & area_tags)
        lines.append(f"  {'Core':<12} {core:>3} scenarios   in every run, {already} already counted above")
    quarantined = len(pack) - len(active(pack))
    if quarantined:
        lines.append(f"  NOT COVERED: {quarantined} scenarios in quarantine")
    lines.append(f"EXPECTED: {selection['expected']} of {len(active(pack))} scenarios")
    lines.append(f"FILTER: {selection['filter']}")
    return lines


def main():
    parser = argparse.ArgumentParser(description="Choose the regression run for one change.")
    parser.add_argument("ticket", nargs="?", help="the ticket file")
    parser.add_argument("--branch", default="", help="if given, the ticket key must be part of this name")
    parser.add_argument("--whole", metavar="REASON", help="run the whole pack, for example before a release")
    options = parser.parse_args()
    if not options.ticket and not options.whole:
        parser.error("give a ticket file, or --whole with a reason")

    pack = read_pack()
    if options.whole:
        selection = whole_pack([quoted(options.whole)], pack)
    else:
        ticket, problem = read_ticket(options.ticket)
        if problem is None and options.branch and not belongs_to(str(ticket.get("key", "")), options.branch):
            problem = f"ticket {quoted(ticket.get('key', ''))} does not belong to branch {quoted(options.branch)}"
        if problem:
            selection = whole_pack([problem], pack)
        else:
            print(f"TICKET: {quoted(ticket.get('key', ''))} {quoted(ticket.get('summary', ''))}")
            selection = choose(ticket["areas"], read_areas(PRACTICE / "areas.csv"), pack)

    print("\n".join(report(selection, pack)))
    out = PRACTICE / "out"
    out.mkdir(exist_ok=True)
    (out / "selection.json").write_text(json.dumps(selection, indent=2) + "\n", encoding="utf-8")
    (out / "filter.txt").write_text(selection["filter"] + "\n", encoding="utf-8")


if __name__ == "__main__":
    sys.exit(main())
