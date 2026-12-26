#!/usr/bin/env python3
"""Do the mechanical part of the selection: risk score and run history.

    python3 shortlist.py                          uses journeys.csv, after you filled in the scores
    python3 shortlist.py model/journeys-scored.csv

It prints the scenarios that are left for you to judge. It cannot read a test, so it does not
check C1, C4, C5, C6, C7 or C9.
"""
import csv
import sys
from pathlib import Path

HERE = Path(__file__).parent
THRESHOLD = 15   # team choice
MAX_SECONDS = 120  # team choice: no single test may use a fifth of the ten minutes


def read(path):
    with open(path, encoding="utf-8", newline="") as file:
        return list(csv.DictReader(file))


scenarios = read(HERE / "scenarios.csv")
journeys = {j["journey"]: j for j in read(sys.argv[1] if len(sys.argv) > 1 else HERE / "journeys.csv")}
explained = {}
for entry in read(HERE / "triage-log.csv"):
    explained[entry["id"]] = explained.get(entry["id"], 0) + 1

unmapped = [s for s in scenarios if s["journey"] not in journeys]
unscored = [name for name, j in journeys.items() if not (j["likelihood"] and j["impact"])]
if unmapped:
    print("No journey yet (map these by hand, they are left out below):")
    for s in unmapped:
        print(f"  {s['id']}  {s['scenario']}")
if unscored:
    sys.exit(f"\nFill in likelihood and impact first. Missing for: {', '.join(unscored)}")

left, dropped = [], {"risk": 0, "history": 0, "time": 0}
for s in scenarios:
    if s in unmapped:
        continue
    j = journeys[s["journey"]]
    score, impact = int(j["likelihood"]) * int(j["impact"]), int(j["impact"])
    unexplained = s["history"].count("F") + int(s["retry_passes"]) - explained.get(s["id"], 0)
    if score < THRESHOLD and impact < 5:
        dropped["risk"] += 1
    elif unexplained > 0:
        dropped["history"] += 1
    elif int(s["run_time_s"]) > MAX_SECONDS:
        dropped["time"] += 1
    else:
        left.append((score, s))

left.sort(key=lambda pair: (-pair[0], pair[1]["journey"], pair[1]["id"]))
print(f"\nDropped: {dropped['risk']} by risk (C2), {dropped['history']} by history (C8), {dropped['time']} by time (C10)")
seconds = sum(int(s["run_time_s"]) for _, s in left)
print(f"Left for you to judge: {len(left)} scenarios, {seconds // 60} min {seconds % 60} s\n")
for score, s in left:
    note = "  <- below the threshold, discuss impact 5" if score < THRESHOLD else ""
    print(f"{score:>3}  {s['id']}  {s['run_time_s']:>4} s  {s['journey']:<24} {s['scenario']}{note}")
covered = {s["journey"] for _, s in left}
for name, j in journeys.items():
    if int(j["likelihood"]) * int(j["impact"]) >= THRESHOLD and name not in covered:
        print(f"\nGAP: {name} is high risk, but no stable test is left")
