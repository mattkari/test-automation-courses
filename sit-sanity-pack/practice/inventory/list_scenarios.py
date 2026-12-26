#!/usr/bin/env python3
"""List the scenarios of a Cucumber suite as CSV, from the JSON report of a dry-run.

    mvn test -Dcucumber.execution.dry-run=true "-Dcucumber.filter.tags=not @none" \
        -Dcucumber.plugin=json:target/inventory.json
    python3 inventory/list_scenarios.py target/inventory.json > my-inventory.csv

A Scenario Outline gives one row. The column "examples" shows how many tests it hides.
"""
import csv
import json
import sys

rows = {}
for feature in json.load(open(sys.argv[1], encoding="utf-8")):
    for item in feature["elements"]:
        if item["type"] != "scenario":
            continue  # backgrounds are listed separately
        key = (feature["uri"], item["id"].split(";;")[0])  # examples end in ;;2, ;;3 ...
        if key in rows:
            rows[key]["examples"] += 1
            continue
        rows[key] = {
            "file": feature["uri"].removeprefix("classpath:"),
            "feature": feature["name"],
            "scenario": item["name"],
            "tags": " ".join(tag["name"] for tag in item.get("tags", [])),
            "examples": 1,
        }

out = csv.DictWriter(sys.stdout, ["file", "feature", "scenario", "tags", "examples"], lineterminator="\n")
out.writeheader()
out.writerows(rows.values())
print(f"{len(rows)} scenarios, {sum(r['examples'] for r in rows.values())} tests", file=sys.stderr)
