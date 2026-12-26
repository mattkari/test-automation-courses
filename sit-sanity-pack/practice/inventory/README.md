# Practice inventory for lesson 6

A made-up regression suite of 60 Cucumber scenarios. Everything here is synthetic: features, results, requirement keys and incidents.

| File | Content |
| --- | --- |
| `scenarios.csv` | One row per scenario. `history` has 30 runs, oldest first: `P` pass, `F` fail. A pass on a retry counts as `P` and is added up in `retry_passes`. Four journeys are missing on purpose. |
| `triage-log.csv` | Explained failures and retries. What is not listed here is unexplained. |
| `journeys.csv` | Evidence per journey. You fill in likelihood and impact (1 to 5). |
| `selection-record-template.csv` | Copy it to `my-selection-record.csv` and fill it in. |
| `shortlist.py` | Drops low risk, unexplained failures and slow tests. Prints what is left to judge. |
| `list_scenarios.py` | Turns a Cucumber dry-run report into a CSV. Works on your own suite too. |
| `model/` | The model answer. Look only after you have tried. |

The scripts need Python 3.9 or newer and no packages.
