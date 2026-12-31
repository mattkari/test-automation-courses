#!/usr/bin/env python3
"""Propose scenarios that may leave the pack. It proposes. It never deletes anything.

    python3 scripts/propose_cuts.py         prints the proposals and writes out/cut-proposals.csv

It flags four things, all of them team choices:
    DUPLICATE    another scenario has the same requirement, and looks at least as strong
    WEAK CHECK   a pass does not prove a result (a person filled in inventory/checks.csv)
    UNEXPLAINED  failures or retries without a cause in the triage log
    SLOW         slow, and its journey has a low risk score

"Has never failed" is not a flag. Such a test may guard a rare, serious fault.
"""
import csv
import sys

from read_pack import PRACTICE

INVENTORY = PRACTICE / "inventory"
SLOW_SECONDS = 120  # team choice, the same limit as in the sanity course
LOW_RISK = 15       # team choice: a score below this is low risk
COLUMNS = ["id", "scenario", "flags", "evidence", "warning", "decision", "reason", "approved_by", "approved_on"]


def read(path):
    with open(path, encoding="utf-8", newline="") as file:
        return list(csv.DictReader(file))


def add_facts(scenarios, checks, journeys, triage):
    """Join the four files, so that each scenario has everything the rules need."""
    proves = {row["id"]: row["proves_result"] == "yes" for row in checks}
    risk = {row["journey"]: int(row["likelihood"]) * int(row["impact"]) for row in journeys}
    explained = {}
    for row in triage:
        explained[row["id"]] = explained.get(row["id"], 0) + 1

    facts = []
    for row in scenarios:
        bad_runs = row["history"].count("F") + int(row["retry_passes"])
        facts.append({
            "id": row["id"],
            "scenario": row["scenario"],
            "requirement": row["xray_requirement"],
            "seconds": int(row["run_time_s"]),
            "proves": proves[row["id"]],
            "unexplained": bad_runs - explained.get(row["id"], 0),
            "risk": risk.get(row["journey"]),  # None when nobody has mapped the journey
        })
    return facts


def strength(fact):
    """Used to choose which duplicate stays: first the check, then the history, then the time."""
    return (fact["proves"], -fact["unexplained"], -fact["seconds"])


def find_flags(fact, facts):
    """Return a list of (flag, evidence) for one scenario."""
    flags = []
    same = [other for other in facts if other["requirement"] and other["requirement"] == fact["requirement"]]
    if len(same) > 1:
        best = max(same, key=strength)
        if best["id"] != fact["id"]:
            flags.append(("DUPLICATE", f"{best['id']} covers {fact['requirement']} too"))
    if not fact["proves"]:
        flags.append(("WEAK CHECK", "a pass proves no result"))
    if fact["unexplained"] > 0:
        flags.append(("UNEXPLAINED", f"{fact['unexplained']} failures or retries without a cause"))
    if fact["seconds"] > SLOW_SECONDS and fact["risk"] is not None and fact["risk"] < LOW_RISK:
        flags.append(("SLOW", f"{fact['seconds']} s, risk score {fact['risk']}"))
    return flags


def propose(facts):
    """Return one row per flagged scenario. The last four columns are for a person."""
    flagged = {fact["id"]: find_flags(fact, facts) for fact in facts}
    proposals = []
    for fact in facts:
        flags = flagged[fact["id"]]
        if not flags:
            continue
        others = [f for f in facts if f["requirement"] == fact["requirement"] and not flagged[f["id"]]]
        warnings = []
        if fact["requirement"] and not others:
            warnings.append(f"no unflagged test is left for {fact['requirement']}")
        if fact["risk"] is None:
            warnings.append("no journey, so the risk is unknown")
        proposals.append({
            "id": fact["id"],
            "scenario": fact["scenario"],
            "flags": " + ".join(flag for flag, _ in flags),
            "evidence": "; ".join(evidence for _, evidence in flags),
            "warning": "; ".join(warnings),
            "decision": "", "reason": "", "approved_by": "", "approved_on": "",
        })
    return proposals


def main():
    facts = add_facts(read(INVENTORY / "scenarios.csv"), read(INVENTORY / "checks.csv"),
                      read(INVENTORY / "journeys.csv"), read(INVENTORY / "triage-log.csv"))
    proposals = propose(facts)
    for row in proposals:
        print(f"{row['id']}  {row['flags']:<24} {row['scenario']}")
        print(f"          {row['evidence']}")
        if row["warning"]:
            print(f"          CAREFUL: {row['warning']}")
    print(f"\n{len(proposals)} of {len(facts)} scenarios flagged. Nothing was deleted.")
    print("Each one needs a decision by a person: keep, fix or cut.")

    out = PRACTICE / "out"
    out.mkdir(exist_ok=True)
    with open(out / "cut-proposals.csv", "w", encoding="utf-8", newline="") as file:
        writer = csv.DictWriter(file, COLUMNS, lineterminator="\n")
        writer.writeheader()
        writer.writerows(proposals)


if __name__ == "__main__":
    sys.exit(main())
