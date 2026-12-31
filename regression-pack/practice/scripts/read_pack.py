#!/usr/bin/env python3
"""Read the feature files and list every scenario with its tags.

    python3 scripts/read_pack.py            prints the pack, one line per scenario

The other scripts import read_pack() from here. This is a small reader, not a full Gherkin parser.
It knows Feature, Background, Scenario, Scenario Outline and Examples. It stops with an error
when it meets a Rule, because a wrong count is worse than no count.
"""
import sys
from pathlib import Path

PRACTICE = Path(__file__).resolve().parent.parent
FEATURES = PRACTICE / "src/test/resources/features"


def read_feature(text, file_name="test.feature"):
    """Return a list of scenarios. An outline gives one entry per example row, as in Cucumber."""
    scenarios = []
    feature_name = ""
    feature_tags = set()
    scenario_tags = set()
    scenario_name = ""
    waiting_tags = set()  # tags we have seen, but do not know yet what they belong to
    table = ""            # "header" or "rows" while we are inside an Examples table
    examples_tags = set()
    inside_text = False   # inside a block of text between three quotes

    for line in text.splitlines():
        line = line.strip()
        if line.startswith('"""') or line.startswith("```"):
            inside_text = not inside_text
            continue
        if inside_text or not line or line.startswith("#"):
            continue

        if line.startswith("@"):
            tags_only = line.split(" #")[0]  # a comment may follow the tags
            waiting_tags.update(tags_only.split())
            table = ""
        elif line.startswith("Feature:"):
            feature_name = line.removeprefix("Feature:").strip()
            feature_tags = waiting_tags
            waiting_tags = set()
        elif line.startswith("Rule:"):
            raise ValueError(f"{file_name}: this reader does not know Rule")
        elif line.startswith("Background:"):
            table = ""
        elif line.startswith(("Scenario Outline:", "Scenario Template:")):
            scenario_name = line.split(":", 1)[1].strip()
            scenario_tags = waiting_tags
            waiting_tags = set()
            table = ""
        elif line.startswith(("Scenario:", "Example:")):
            scenario_name = line.split(":", 1)[1].strip()
            # Tags on the Feature count for every scenario in it. Cucumber does the same.
            tags = feature_tags | waiting_tags
            scenarios.append(
                {"file": file_name, "feature": feature_name, "name": scenario_name, "tags": tags})
            waiting_tags = set()
            table = ""
        elif line.startswith(("Examples:", "Scenarios:")):
            examples_tags = waiting_tags
            waiting_tags = set()
            table = "header"
        elif line.startswith("|") and table == "header":
            table = "rows"  # the first row only holds the names of the columns
        elif line.startswith("|") and table == "rows":
            tags = feature_tags | scenario_tags | examples_tags
            scenarios.append(
                {"file": file_name, "feature": feature_name, "name": scenario_name, "tags": tags})
    return scenarios


def read_pack(folder=FEATURES):
    """Read all feature files below the folder, in a fixed order."""
    pack = []
    for path in sorted(Path(folder).rglob("*.feature")):
        pack.extend(read_feature(path.read_text(encoding="utf-8"), path.name))
    return pack


if __name__ == "__main__":
    all_scenarios = read_pack()
    for scenario in all_scenarios:
        print(f"{scenario['feature']:<14} {scenario['name']:<72} {' '.join(sorted(scenario['tags']))}")
    print(f"{len(all_scenarios)} scenarios", file=sys.stderr)
